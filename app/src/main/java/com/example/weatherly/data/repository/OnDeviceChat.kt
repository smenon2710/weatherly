package com.example.weatherly.data.repository

import com.example.weatherly.data.model.ChatMessage
import com.example.weatherly.data.model.ChatRole
import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.GenAiException
import com.google.mlkit.genai.prompt.Feature
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.GenerativeModel
import com.google.mlkit.genai.prompt.SystemInstruction
import com.google.mlkit.genai.prompt.TextPart
import com.google.mlkit.genai.prompt.generateContentRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow

/** Where an AI answer can come from on this phone, best first. */
enum class AiAvailability {
    /** Not known yet (the on-device check hasn't finished). */
    CHECKING,
    /** Gemini Nano is on the phone: AI answers are free, offline and stay on the device. */
    ON_DEVICE,
    /** The phone supports Gemini Nano and the system is fetching it. */
    PREPARING,
    /** No on-device AI, but the user entered their own OpenRouter key in Settings. */
    OWN_KEY,
    /** Neither: only the built-in quick answers work. */
    NONE
}

/** Which engine answers, from the on-device status ([FeatureStatus]) and whether the user has
 * entered their own OpenRouter key. On-device wins whenever it's ready. */
internal fun chooseAvailability(nanoStatus: Int, hasOwnKey: Boolean): AiAvailability = when {
    nanoStatus == FeatureStatus.AVAILABLE -> AiAvailability.ON_DEVICE
    hasOwnKey -> AiAvailability.OWN_KEY
    nanoStatus == FeatureStatus.DOWNLOADABLE || nanoStatus == FeatureStatus.DOWNLOADING -> AiAvailability.PREPARING
    else -> AiAvailability.NONE
}

/** AICore limits how often one app may use Gemini Nano. Seen on a Pixel 9 Pro after about 30
 * requests in a few minutes (2026-12-06), so ordinary chatting shouldn't reach it. */
internal fun isRateLimitCode(errorCode: Int): Boolean =
    errorCode == GenAiException.ErrorCode.BUSY ||
        errorCode == GenAiException.ErrorCode.PER_APP_BATTERY_USE_QUOTA_EXCEEDED

/**
 * Chat answers from the phone's own Gemini Nano, through Android's AICore system service and ML
 * Kit's Prompt API. Gemini Nano ships with AICore on supported phones from several makers
 * (Pixel 9 and later, recent Samsung Galaxy flagships and foldables, and others), so this needs
 * no per-manufacturer code: [status] says whether this particular phone has it.
 *
 * Measured on a Pixel 9 Pro (2026-12-06, `nano-v3`): 8,192-token limit, system instructions
 * supported, and the full chat prompt with one question comes to under 1,000 tokens.
 */
class OnDeviceChat {

    private val model: GenerativeModel by lazy { Generation.getClient() }

    /** A [FeatureStatus] value; UNAVAILABLE on any failure, including phones without AICore. */
    suspend fun status(): Int =
        try {
            model.checkStatus()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FeatureStatus.UNAVAILABLE
        }

    /** Asks the system to fetch Nano when the phone supports it but doesn't have it yet. The
     * model is shared by every app on the phone through AICore, so this is a one-time system
     * download, not something this app stores. Returns true once it's ready. */
    suspend fun download(): Boolean {
        var ok = false
        try {
            model.download().collect { s ->
                if (s is DownloadStatus.DownloadCompleted) ok = true
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return false
        }
        return ok || status() == FeatureStatus.AVAILABLE
    }

    /**
     * Streams an answer to the last user message in [history]. Earlier turns are folded into the
     * prompt as plain text, since each request is single-turn. Throws if the model fails; the
     * caller decides whether to fall back.
     */
    fun stream(systemPrompt: String, history: List<ChatMessage>): Flow<String> = flow {
        val userText = conversationText(history) ?: throw IllegalStateException("Nothing to answer.")
        val request = if (supportsSystemPrompt()) {
            generateContentRequest(SystemInstruction(systemPrompt), TextPart(userText)) {
                temperature = TEMPERATURE
                maxOutputTokens = MAX_OUTPUT_TOKENS
            }
        } else {
            generateContentRequest(TextPart("$systemPrompt\n\n$userText")) {
                temperature = TEMPERATURE
                maxOutputTokens = MAX_OUTPUT_TOKENS
            }
        }

        // Each streamed response may carry either the new piece or everything so far; handle
        // both so text is never repeated or lost.
        var sent = ""
        model.generateContentStream(request).collect { response ->
            val (piece, total) = nextPiece(sent, response.candidates.firstOrNull()?.text.orEmpty())
            sent = total
            if (piece.isNotEmpty()) emit(piece)
        }
    }

    private var systemPromptSupported: Boolean? = null

    private suspend fun supportsSystemPrompt(): Boolean =
        systemPromptSupported
            ?: runCatching { Feature.SYSTEM_PROMPT in model.getAvailableFeatures() }.getOrDefault(false)
                .also { systemPromptSupported = it }

    fun close() {
        try {
            model.close()
        } catch (_: Exception) {
            // Already closed or never created; nothing to release.
        }
    }

    internal companion object {
        /**
         * The user turn sent to Nano: the latest question, preceded by up to [MAX_EARLIER_TURNS]
         * earlier messages as plain text (each request is single-turn). Error bubbles are left
         * out. Null when there's no user question.
         */
        fun conversationText(history: List<ChatMessage>): String? {
            val turns = history.filterNot { it.isError }
            val last = turns.lastOrNull()?.takeIf { it.role == ChatRole.USER } ?: return null
            val earlier = turns.dropLast(1).takeLast(MAX_EARLIER_TURNS)
            return buildString {
                if (earlier.isNotEmpty()) {
                    appendLine("EARLIER IN THIS CONVERSATION:")
                    earlier.forEach { appendLine((if (it.role == ChatRole.USER) "User: " else "You: ") + it.text) }
                    appendLine()
                }
                append("USER QUESTION: ").append(last.text)
            }
        }

        /**
         * Each streamed response may carry either just the new piece or everything so far.
         * Given what has been [sent] and the latest response [text], returns the piece to show
         * and the new total, so text is never repeated or lost either way.
         */
        fun nextPiece(sent: String, text: String): Pair<String, String> = when {
            text.isEmpty() -> "" to sent
            text.startsWith(sent) -> text.substring(sent.length) to text
            else -> text to sent + text
        }

        /** Low: the answers should restate the forecast, not be creative with it. */
        const val TEMPERATURE = 0.2f
        /** Answers are 1–3 sentences; this is a ceiling, not a target. */
        const val MAX_OUTPUT_TOKENS = 256
        const val MAX_EARLIER_TURNS = 6
    }
}
