package com.example.weatherly.ui

import android.app.Application
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherly.BuildConfig
import com.example.weatherly.data.prefs.PreferencesStore
import com.example.weatherly.data.repository.AiAvailability
import com.example.weatherly.data.repository.OnDeviceChat
import com.example.weatherly.data.repository.chooseAvailability
import com.example.weatherly.notifications.WeatherAlertWorker
import com.example.weatherly.notifications.WeatherNotificationChannels
import com.example.weatherly.notifications.WeatherNotificationScheduler
import com.example.weatherly.notifications.WeatherNotifier
import com.example.weatherly.widget.WeatherWidget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = PreferencesStore(app)

    private val _hasOwnOpenRouterKey = MutableStateFlow(prefs.hasOwnOpenRouterKey())
    val hasOwnOpenRouterKey: StateFlow<Boolean> = _hasOwnOpenRouterKey.asStateFlow()

    private val _openRouterModel =
        MutableStateFlow(prefs.getOpenRouterModel(BuildConfig.OPENROUTER_MODEL))
    val openRouterModel: StateFlow<String> = _openRouterModel.asStateFlow()

    fun saveOpenRouterKey(key: String) {
        prefs.setOpenRouterKey(key)
        _hasOwnOpenRouterKey.value = prefs.hasOwnOpenRouterKey()
        refreshAiAvailability()
    }

    fun removeOpenRouterKey() {
        prefs.setOpenRouterKey("")
        _hasOwnOpenRouterKey.value = prefs.hasOwnOpenRouterKey()
        refreshAiAvailability()
    }

    /** Which engine answers chat on this phone — the AI assistant row's summary. Same choice as
     * ChatViewModel makes (chooseAvailability). */
    private val onDevice = OnDeviceChat()
    private val _aiAvailability = MutableStateFlow(AiAvailability.CHECKING)
    val aiAvailability: StateFlow<AiAvailability> = _aiAvailability.asStateFlow()

    private fun refreshAiAvailability() {
        viewModelScope.launch {
            _aiAvailability.value = chooseAvailability(onDevice.status(), prefs.hasOwnOpenRouterKey())
        }
    }

    init {
        refreshAiAvailability()
    }

    override fun onCleared() {
        onDevice.close()
    }

    fun saveOpenRouterModel(model: String) {
        prefs.setOpenRouterModel(model)
        _openRouterModel.value = prefs.getOpenRouterModel(BuildConfig.OPENROUTER_MODEL)
    }

    private val _widgetTransparent = MutableStateFlow(prefs.getWidgetTransparent())
    val widgetTransparent: StateFlow<Boolean> = _widgetTransparent.asStateFlow()

    fun setWidgetTransparent(transparent: Boolean) {
        prefs.setWidgetTransparent(transparent)
        _widgetTransparent.value = transparent
        // Refresh immediately so the change is visible without waiting for the next
        // system-scheduled widget update.
        viewModelScope.launch { WeatherWidget().updateAll(getApplication()) }
    }

    private val _hapticsEnabled = MutableStateFlow(prefs.getHapticFeedbackEnabled())
    val hapticsEnabled: StateFlow<Boolean> = _hapticsEnabled.asStateFlow()

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.setHapticFeedbackEnabled(enabled)
        _hapticsEnabled.value = enabled
    }

    /**
     * Master toggle for WeatherAlertWorker's background severe-alert/alert-resolved
     * notifications (see NOTIFICATIONS_ROADMAP.md). Called as soon as the toggle is tapped, not
     * gated on any permission result — SettingsScreen starts the permission steps separately —
     * so this just persists the choice and starts/stops the periodic WorkManager job to match.
     */
    private val _alertNotificationsEnabled = MutableStateFlow(prefs.getAlertNotificationsEnabled())
    val alertNotificationsEnabled: StateFlow<Boolean> = _alertNotificationsEnabled.asStateFlow()

    fun setAlertNotificationsEnabled(enabled: Boolean) {
        prefs.setAlertNotificationsEnabled(enabled)
        _alertNotificationsEnabled.value = enabled
        if (enabled) {
            WeatherNotificationChannels.ensureCreated(getApplication())
        } else {
            // Forget what the background worker last saw. Nothing updates that list while the
            // feature is off, so re-enabling days later would otherwise diff against it and
            // announce every long-gone alert as "ended". Starting empty means the first check
            // after re-enabling reports whatever is active then as new, which is the honest read.
            prefs.setBackgroundTrackedAlerts(emptyList())
        }
        syncScheduler()
    }

    /**
     * Ongoing "current conditions" status notification (see NOTIFICATIONS_ROADMAP.md) — a
     * separate opt-in from [alertNotificationsEnabled] even though both are driven by the same
     * background job (see [syncScheduler]), since a user might want one without the other.
     */
    private val _persistentWeatherEnabled = MutableStateFlow(prefs.getPersistentWeatherEnabled())
    val persistentWeatherEnabled: StateFlow<Boolean> = _persistentWeatherEnabled.asStateFlow()

    fun setPersistentWeatherEnabled(enabled: Boolean) {
        prefs.setPersistentWeatherEnabled(enabled)
        _persistentWeatherEnabled.value = enabled
        val context = getApplication<Application>()
        if (enabled) {
            WeatherNotificationChannels.ensureCreated(context)
        } else {
            // Ongoing (setOngoing(true)) means the user can't swipe it away themselves — turning
            // the toggle off is the only way it actually disappears.
            WeatherNotifier.cancelWeatherStatus(context)
        }
        syncScheduler()
    }

    /** Background location has just been granted: if a notification feature is on, reschedule so
     * a check runs now (see [WeatherNotificationScheduler.schedule] — REPLACE re-enqueues, which
     * runs immediately) rather than waiting out the rest of the current 30-minute period. */
    fun onBackgroundLocationGranted() = syncScheduler()

    /** [WeatherAlertWorker] serves both notification features off one periodic job — only cancel
     * it once neither feature needs it, and (re)schedule whenever at least one does. */
    private fun syncScheduler() {
        val context = getApplication<Application>()
        if (_alertNotificationsEnabled.value || _persistentWeatherEnabled.value) {
            WeatherNotificationScheduler.schedule(context)
        } else {
            WeatherNotificationScheduler.cancel(context)
        }
    }
}
