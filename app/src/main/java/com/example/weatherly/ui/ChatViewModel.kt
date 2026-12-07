package com.example.weatherly.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherly.BuildConfig
import com.example.weatherly.data.advice.AdviceIntent
import com.example.weatherly.data.advice.PrecipPeriods
import com.example.weatherly.data.advice.WeatherAdvisor
import com.example.weatherly.data.model.AnswerSource
import com.example.weatherly.data.model.ChatMessage
import com.example.weatherly.data.model.ChatRole
import com.example.weatherly.data.model.UnitSystem
import com.example.weatherly.data.model.WeatherData
import com.example.weatherly.data.prefs.PreferencesStore
import com.example.weatherly.data.repository.AiAvailability
import com.example.weatherly.data.repository.ChatRepository
import com.example.weatherly.data.repository.OnDeviceChat
import com.example.weatherly.data.repository.chooseAvailability
import com.example.weatherly.data.repository.isRateLimitCode
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.GenAiException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Chat answers come from, in order:
 * 1. the built-in quick answers ([WeatherAdvisor]) when the question matches one;
 * 2. Gemini Nano on the phone itself ([OnDeviceChat]) where the phone has it;
 * 3. OpenRouter, only with the user's own key from Settings;
 * 4. otherwise a short note that AI answers aren't available on this phone.
 * There is no built-in OpenRouter key: the app doesn't depend on any paid AI service.
 */
class ChatViewModel(app: Application) : AndroidViewModel(app) {

    companion object {
        private const val NO_AI_MESSAGE =
            "AI answers aren't available on this phone — they need on-device AI (on newer " +
                "phones) or your own OpenRouter key in Settings. I can still help with umbrella, " +
                "jacket, driving, hiking, walking, or what to wear, typed or from the suggestions below."
        private const val PREPARING_MESSAGE =
            "On-device AI is still being set up on this phone — try again in a few minutes. " +
                "Meanwhile I can help with umbrella, jacket, driving, hiking, walking, or what to wear."
        private const val OFF_TOPIC_MESSAGE =
            "I'm SkySpeak's weather assistant, so I can't help with that — but ask me anything " +
                "about the forecast, or try umbrella, jacket, driving, hiking, walking, or what " +
                "to wear below."
        private const val ON_DEVICE_BUSY_MESSAGE =
            "On-device AI is busy right now — try again in a minute. The quick questions below still work."
        private const val ON_DEVICE_FAILED_MESSAGE =
            "On-device AI couldn't answer that just now. Try again, or use the quick questions below."
    }

    private val repository = ChatRepository()
    private val onDevice = OnDeviceChat()
    private val prefs = PreferencesStore(app)

    /** The user's own key from Settings; empty when none. Never a built-in key. */
    private val ownKey: String get() = prefs.getOpenRouterKey("")
    private val model: String get() = prefs.getEffectiveOpenRouterModel(BuildConfig.OPENROUTER_MODEL)

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _sending = MutableStateFlow(false)
    val sending: StateFlow<Boolean> = _sending.asStateFlow()

    /** Text being streamed into the current assistant bubble. Empty when idle. */
    private val _streamingText = MutableStateFlow("")
    val streamingText: StateFlow<String> = _streamingText.asStateFlow()

    private val _availability = MutableStateFlow(AiAvailability.CHECKING)
    val availability: StateFlow<AiAvailability> = _availability.asStateFlow()

    private var activeStreamJob: Job? = null

    init {
        viewModelScope.launch { refreshAvailability(startDownload = true) }
    }

    /** Re-checked on every send too, since the user may add or remove a key in Settings and the
     * system may finish fetching Nano while the chat is open. */
    private suspend fun refreshAvailability(startDownload: Boolean = false): AiAvailability {
        val status = onDevice.status()
        val result = chooseAvailability(status, hasOwnKey = ownKey.isNotBlank())
        _availability.value = result
        if (startDownload && status == FeatureStatus.DOWNLOADABLE) {
            viewModelScope.launch { if (onDevice.download()) refreshAvailability() }
        }
        return result
    }

    fun send(text: String, weather: WeatherData?, units: UnitSystem) {
        val prompt = text.trim()
        if (prompt.isEmpty() || _sending.value) return

        // Built-in answers first. "Will it rain this evening?" is worked out from the hourly data:
        // Gemini Nano kept quoting the wrong hours for it (C1c).
        if (weather != null) {
            PrecipPeriods.answer(prompt, weather)?.let {
                addLocalExchange(prompt, it)
                return
            }
        }
        // Built-in answers first: a typed question that means the same as a quick-suggestion
        // chip gets the chip's instant answer. See WeatherAdvisor.matchIntent.
        val intent = WeatherAdvisor.matchIntent(prompt)
        if (intent != null) {
            sendLocal(intent, prompt, weather, units)
            return
        }
        if (WeatherAdvisor.isObviouslyOffTopic(prompt)) {
            addLocalExchange(prompt, OFF_TOPIC_MESSAGE)
            return
        }

        _messages.value = _messages.value + ChatMessage(ChatRole.USER, prompt)
        _sending.value = true
        _streamingText.value = ""

        activeStreamJob = viewModelScope.launch {
            try {
                val history = _messages.value
                val system = repository.systemPrompt(weather, units, prompt)
                when (refreshAvailability()) {
                    AiAvailability.ON_DEVICE -> {
                        val failure = runCatching { stream(onDevice.stream(system, history)) }
                            .exceptionOrNull()
                            ?.also { if (it is CancellationException) throw it }
                        when {
                            failure == null -> finish(AnswerSource.ON_DEVICE)
                            // Nano failed before saying anything: use the user's own key if there
                            // is one, otherwise say so.
                            _streamingText.value.isEmpty() && ownKey.isNotBlank() -> {
                                stream(openRouter(history, weather, units))
                                finish(AnswerSource.OPENROUTER)
                            }
                            _streamingText.value.isNotEmpty() -> finish(AnswerSource.ON_DEVICE)
                            isRateLimited(failure) -> addError(ON_DEVICE_BUSY_MESSAGE)
                            else -> addError(ON_DEVICE_FAILED_MESSAGE)
                        }
                    }
                    AiAvailability.OWN_KEY -> {
                        stream(openRouter(history, weather, units))
                        finish(AnswerSource.OPENROUTER)
                    }
                    AiAvailability.PREPARING -> addReply(PREPARING_MESSAGE)
                    AiAvailability.NONE, AiAvailability.CHECKING -> addReply(NO_AI_MESSAGE)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                addError(e.message ?: "Something went wrong.")
            } finally {
                _streamingText.value = ""
                _sending.value = false
            }
        }
    }

    private fun isRateLimited(e: Throwable): Boolean = e is GenAiException && isRateLimitCode(e.errorCode)

    private fun openRouter(history: List<ChatMessage>, weather: WeatherData?, units: UnitSystem) =
        repository.askStreaming(
            history = history, weather = weather, units = units,
            apiKey = ownKey, model = model, ownKey = true
        )

    private suspend fun stream(chunks: Flow<String>) {
        chunks.collect { _streamingText.value += it }
    }

    private fun finish(source: AnswerSource) {
        val full = _streamingText.value.trim()
        if (full.isNotEmpty()) {
            _messages.value = _messages.value + ChatMessage(ChatRole.ASSISTANT, full, source = source)
        }
    }

    private fun addReply(text: String) {
        _messages.value = _messages.value + ChatMessage(ChatRole.ASSISTANT, text)
    }

    private fun addError(text: String) {
        _messages.value = _messages.value + ChatMessage(ChatRole.ASSISTANT, text, isError = true)
    }

    /**
     * Answers [question] via [WeatherAdvisor] instead of the LLM — shared by the quick-suggestion
     * chips (which already know their [AdviceIntent]) and [send]'s local-first routing (which
     * infers it from typed text).
     */
    fun sendLocal(intent: AdviceIntent, question: String, weather: WeatherData?, units: UnitSystem) {
        val reply = weather?.let { WeatherAdvisor.advise(intent, it, units) }
            ?: "Open the weather screen first so I can read your local conditions, then ask again."
        addLocalExchange(question, reply)
    }

    /** Streams a locally computed answer word-by-word so it feels like LLM output. Ignored while
     * another answer is still streaming — the same guard [send] has; without it a chip tap
     * mid-answer started a second stream writing into the same `_streamingText`, mixing the two. */
    fun addLocalExchange(question: String, answer: String) {
        if (_sending.value) return
        _messages.value = _messages.value + ChatMessage(ChatRole.USER, question)
        _sending.value = true
        _streamingText.value = ""

        activeStreamJob = viewModelScope.launch {
            try {
                stream(repository.simulateStreaming(answer))
                val full = _streamingText.value
                if (full.isNotBlank()) {
                    _messages.value = _messages.value + ChatMessage(ChatRole.ASSISTANT, full)
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                _streamingText.value = ""
                _sending.value = false
            }
        }
    }

    fun clear() {
        activeStreamJob?.cancel()
        activeStreamJob = null
        _messages.value = emptyList()
        _streamingText.value = ""
        _sending.value = false
    }

    override fun onCleared() {
        onDevice.close()
    }
}
