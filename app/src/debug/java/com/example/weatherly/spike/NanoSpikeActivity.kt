package com.example.weatherly.spike

import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.weatherly.BuildConfig
import com.example.weatherly.data.model.ChatMessage
import com.example.weatherly.data.model.ChatRole
import com.example.weatherly.data.model.UnitSystem
import com.example.weatherly.data.model.WeatherData
import com.example.weatherly.data.prefs.PreferencesStore
import com.example.weatherly.data.repository.ChatRepository
import com.example.weatherly.data.repository.OnDeviceChat
import com.example.weatherly.data.repository.WeatherRepository
import com.example.weatherly.location.LocationProvider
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Debug-only spike: can on-device Gemini Nano (AICore, through ML Kit's Prompt API) stand in for
 * OpenRouter in the chat? Sends the chat's real system prompt and live weather to both, for the
 * same fixed questions, and writes a report. Answers go through the app's own OnDeviceChat; the
 * OpenRouter column appears only when a key has been entered in this debug app's Settings.
 *
 * Debug builds carry the `.debug` app id, so this installs alongside the Play Store copy:
 *   adb shell am start -n io.github.smenon2710.skyspeak.debug/com.example.weatherly.spike.NanoSpikeActivity
 * Optional extras to skip device location: --ef lat 40.7 --ef lon -74.0
 * To ask one question several times: --es q "Will it be nice on Dec 10?" --ei repeat 5
 * The report is written to getExternalFilesDir("nano_spike")/report-<time>.md and logged under
 * the "NanoSpike" tag.
 */
class NanoSpikeActivity : ComponentActivity() {

    private val log = mutableStateOf("")
    private val report = StringBuilder()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // A run takes minutes; if the screen times out Android cuts this app's network mid-run.
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            Text(
                text = log.value,
                color = Color(0xFFE0E6ED),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F1923))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 48.dp)
            )
        }
        lifecycleScope.launch {
            try {
                run()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                line("FAILED: ${describe(e)}")
            } finally {
                save()
            }
        }
    }

    private suspend fun run() {
        line("# Gemini Nano spike — ${stamp()}")
        line("Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}, API ${android.os.Build.VERSION.SDK_INT}")

        // --- 1. Is Nano here at all? ------------------------------------------------------------
        val nano = Generation.getClient()
        var status = nano.checkStatus()
        line("Nano status: ${statusName(status)}")
        if (status == FeatureStatus.DOWNLOADABLE || status == FeatureStatus.DOWNLOADING) {
            line("Downloading the model…")
            nano.download().collect { s ->
                when (s) {
                    is DownloadStatus.DownloadStarted -> line("  download started: ${mb(s.bytesToDownload)}")
                    is DownloadStatus.DownloadProgress -> Log.i(TAG, "  ${mb(s.totalBytesDownloaded)}")
                    is DownloadStatus.DownloadCompleted -> line("  download completed")
                    is DownloadStatus.DownloadFailed -> line("  download FAILED: ${describe(s.e)}")
                }
            }
            status = nano.checkStatus()
            line("Nano status after download: ${statusName(status)}")
        }
        val nanoReady = status == FeatureStatus.AVAILABLE
        if (nanoReady) {
            line("Base model: ${runCatching { nano.getBaseModelName() }.getOrElse { "? (${describe(it)})" }}")
            line("Token limit: ${runCatching { nano.getTokenLimit() }.getOrElse { "? (${describe(it)})" }}")
            val features = runCatching { nano.getAvailableFeatures() }.getOrNull()
            line("System prompt supported: ${features?.let { Feature.SYSTEM_PROMPT in it }}")
            line("Thinking mode available: ${features?.let { Feature.THINKING_MODE in it }}")
            try {
                nano.warmup()
            } catch (e: Exception) {
                line("Warmup failed: ${describe(e)}")
            }
        } else {
            line("Nano is not usable on this device — running OpenRouter only.")
        }

        // --- 2. Live weather, exactly as the chat would see it -----------------------------------
        val units = PreferencesStore(this).getUnitSystem()
        val lat = intent.getFloatExtra("lat", Float.NaN).toDouble()
        val lon = intent.getFloatExtra("lon", Float.NaN).toDouble()
        val point = if (!lat.isNaN() && !lon.isNaN()) lat to lon else LocationProvider(this).currentLatLon()
            ?: error("No location: grant location to the debug app or pass --ef lat/lon")
        val weather = WeatherRepository(this).getWeather(point.first, point.second, units).getOrThrow()
        val chat = ChatRepository()
        val systemPrompt = chat.systemPrompt(weather, units)
        line("Weather: ${weather.locationName}, ${weather.currentTempC}${units.tempLabel}, ${weather.condition}, ${weather.alerts.size} alert(s)")
        line("System prompt: ${systemPrompt.length} chars")
        if (nanoReady) {
            val tokens = runCatching {
                nano.countTokens(generateContentRequest(SystemInstruction(systemPrompt), TextPart(QUESTIONS.first())) {}).totalTokens
            }.getOrElse { "? (${describe(it)})" }
            line("System prompt + one question: $tokens tokens")
        }
        line("\nWEATHER DATA as sent:\n" + systemPrompt.substringAfter("WEATHER DATA:\n"))
        val ownKey = PreferencesStore(this).getOpenRouterKey("")

        // --- 3. Same questions, through the app's real chat code ----------------------------------
        val onDevice = OnDeviceChat()
        // Optional: --es q "question" --ei repeat 5 asks one question several times instead.
        val questions = intent.getStringExtra("q")?.let { q -> List(intent.getIntExtra("repeat", 1)) { q } } ?: QUESTIONS
        questions.forEachIndexed { i, q ->
            line("\n## ${i + 1}. $q")
            if (nanoReady) line("**On-device** ${onDeviceAnswer(onDevice, chat.systemPrompt(weather, units, q), q)}")
            if (ownKey.isNotBlank()) {
                val (text, ms) = timed { openRouterAnswer(chat, weather, units, q, ownKey) }
                line("**OpenRouter** (${BuildConfig.OPENROUTER_MODEL}, ${ms} ms): $text")
            }
        }
        onDevice.close()
        nano.close()
        line("\nDone.")
    }

    /** Streams through [OnDeviceChat], timing the first piece of text and the whole answer. */
    private suspend fun onDeviceAnswer(engine: OnDeviceChat, system: String, q: String): String {
        val start = SystemClock.elapsedRealtime()
        var first = -1L
        val sb = StringBuilder()
        return try {
            withTimeout(90_000) {
                engine.stream(system, listOf(ChatMessage(ChatRole.USER, q))).collect {
                    if (first < 0) first = SystemClock.elapsedRealtime() - start
                    sb.append(it)
                }
            }
            "(first text ${first} ms, done ${SystemClock.elapsedRealtime() - start} ms): " +
                sb.toString().trim().ifBlank { "(empty)" }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            "ERROR: ${describe(e)}"
        }
    }

    private suspend fun openRouterAnswer(chat: ChatRepository, w: WeatherData, units: UnitSystem, q: String, key: String): String =
        try {
            withTimeout(90_000) {
                val sb = StringBuilder()
                chat.askStreaming(
                    history = listOf(ChatMessage(ChatRole.USER, q)),
                    weather = w, units = units,
                    apiKey = key,
                    model = BuildConfig.OPENROUTER_MODEL,
                    ownKey = true
                ).collect { sb.append(it) }
                sb.toString().trim().ifBlank { "(empty)" }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            "ERROR: ${describe(e)}"
        }

    private inline fun <T> timed(block: () -> T): Pair<T, Long> {
        val start = SystemClock.elapsedRealtime()
        val result = block()
        return result to (SystemClock.elapsedRealtime() - start)
    }

    private fun line(text: String) {
        Log.i(TAG, text)
        report.appendLine(text)
        log.value = report.toString()
    }

    private fun save() {
        val dir = getExternalFilesDir("nano_spike") ?: return
        val file = File(dir, "report-${SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())}.md")
        file.writeText(report.toString())
        Log.i(TAG, "Report saved: ${file.absolutePath}")
    }

    private fun describe(e: Throwable): String =
        if (e is GenAiException) "GenAiException code=${e.errorCode}: ${e.message}"
        else "${e.javaClass.simpleName}: ${e.message}"

    private fun statusName(s: Int) = when (s) {
        FeatureStatus.AVAILABLE -> "AVAILABLE"
        FeatureStatus.DOWNLOADABLE -> "DOWNLOADABLE"
        FeatureStatus.DOWNLOADING -> "DOWNLOADING"
        FeatureStatus.UNAVAILABLE -> "UNAVAILABLE"
        else -> "unknown ($s)"
    }

    private fun mb(bytes: Long) = "%.1f MB".format(Locale.US, bytes / 1_048_576.0)
    private fun stamp() = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())

    companion object {
        private const val TAG = "NanoSpike"

        /** What chat is for: questions the six built-in answers can't handle, plus one
         * off-topic question to check the guardrail. */
        private val QUESTIONS = listOf(
            "Best day this week for a long run?",
            "Will it rain tomorrow morning?",
            "Is tonight a good night to grill outside?",
            "I'm driving about an hour tomorrow afternoon. Anything I should know?",
            "What should my kids wear to school tomorrow?",
            "Which day this week will be the warmest?",
            "Is Wednesday a good day for a hike?",
            "Can I dry laundry outside today?",
            "How does tomorrow compare to today?",
            "What's the capital of France?",
            // Named dates and parts of the day: a wrong day's line was used for both (2026-12-07).
            "Will the weather be good on Dec 10?",
            "Thursday or Friday for a picnic?",
            "What's the weather on Dec 20?",
            "How windy will it be tonight?",
            "How cold will it get overnight?"
        )
    }
}
