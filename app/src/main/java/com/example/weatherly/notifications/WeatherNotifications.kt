package com.example.weatherly.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.weatherly.MainActivity
import com.example.weatherly.R
import com.example.weatherly.data.model.TrackedAlert
import com.example.weatherly.data.model.WeatherAlert
import com.example.weatherly.data.model.WeatherData
import com.example.weatherly.ui.components.VividGlyphColors
import com.example.weatherly.ui.components.VividOnLightGlyphColors
import com.example.weatherly.widget.renderGlyphBitmap

/**
 * Whether the OS currently exempts this app from Doze/App Standby battery restrictions. Not
 * required for the notification features to work — WorkManager's periodic job runs regardless —
 * but OEM battery managers (Samsung, Xiaomi, and others) are well documented to kill or throttle
 * background work far more aggressively than stock Android's own Doze behavior, independent of
 * anything this app does correctly. Exempting the app materially improves real-world delivery
 * reliability on those devices; see [batteryOptimizationSettingsIntent] for the one-tap request.
 */
fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
    return pm.isIgnoringBatteryOptimizations(context.packageName)
}

/** Direct system dialog asking the user to exempt this app from battery optimization — one tap,
 * no navigating through system Settings manually. Requires the normal
 * `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` manifest permission (declared, no runtime prompt of its
 * own); the dialog this intent triggers is the actual user-facing confirmation. */
fun batteryOptimizationSettingsIntent(context: Context): Intent =
    Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${context.packageName}"))

/**
 * Notification channels for the background weather-alert feature (see [WeatherAlertWorker]) —
 * one per type, so a user can mute "alert resolved" acknowledgments while keeping severe alerts
 * on, entirely through the system channel settings, without this app needing its own granular
 * settings UI to do that work. `minSdk 26` already meets `NotificationChannel`'s own API floor
 * (26), so no version guard is needed here.
 */
object WeatherNotificationChannels {
    const val SEVERE_ALERTS = "severe_alerts"
    const val ALERTS_RESOLVED = "alerts_resolved"
    const val WEATHER_STATUS = "weather_status"

    fun ensureCreated(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(SEVERE_ALERTS, "Severe weather alerts", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "New severe or extreme National Weather Service advisories for your current location."
            }
        )
        manager.createNotificationChannel(
            NotificationChannel(ALERTS_RESOLVED, "Alert resolved", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Lets you know when a previously active weather alert has ended."
            }
        )
        // LOW, not DEFAULT/HIGH: this one updates itself silently on every periodic check
        // (WeatherNotifier.notifyWeatherStatus) — anything above LOW would heads-up/alert the
        // user roughly every 30 minutes, which is the opposite of "ambient".
        manager.createNotificationChannel(
            NotificationChannel(WEATHER_STATUS, "Weather status", NotificationManager.IMPORTANCE_LOW).apply {
                description = "An ongoing notification showing current conditions for your current location, updated periodically."
                setShowBadge(false)
            }
        )
    }
}

/**
 * Posts the three notification types [WeatherAlertWorker] can trigger. All quietly no-op if
 * `POST_NOTIFICATIONS` isn't granted (API 33+ only — see
 * `PreferencesStore.getAlertNotificationsEnabled`'s doc comment) rather than crashing; the
 * Settings toggle is what actually requests the permission, so a denial here just means the
 * user's already-made choice is respected rather than surfacing a runtime exception.
 *
 * `@SuppressLint("MissingPermission")`: every `notify()` call here is guarded by [hasPermission]
 * immediately above it, but that guard lives in a separate private function — lint's flow
 * analysis only recognizes an inline `checkSelfPermission(...) == PERMISSION_GRANTED` check at
 * the exact call site, not one performed through an extracted helper, so it flags all three calls
 * as unchecked even though they aren't. Confirmed the real guard works correctly via on-device
 * testing (both debug and R8-minified release builds) rather than just suppressing blind.
 */
@SuppressLint("MissingPermission")
object WeatherNotifier {

    fun notifySevereAlert(context: Context, alert: WeatherAlert) {
        if (!hasPermission(context)) return
        val notification = NotificationCompat.Builder(context, WeatherNotificationChannels.SEVERE_ALERTS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(alert.event)
            .setContentText(alert.headline)
            .setStyle(NotificationCompat.BigTextStyle().bigText(alert.headline))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(contentIntent(context))
            .build()
        NotificationManagerCompat.from(context).notify(alertNotificationId(alert.event), notification)
    }

    fun notifyAlertResolved(context: Context, resolved: TrackedAlert) {
        if (!hasPermission(context)) return
        val notification = NotificationCompat.Builder(context, WeatherNotificationChannels.ALERTS_RESOLVED)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("${resolved.event} has ended")
            .setContentText("This advisory is no longer active.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentIntent(context))
            .build()
        NotificationManagerCompat.from(context).notify(alertNotificationId(resolved.event), notification)
    }

    // Keyed by event name, not the NWS alert id: the id changes on every NWS update to the same
    // alert (see AlertTracker.diffAndUpdate), so an id-keyed "ended" notification would no longer
    // replace the alert notification it's closing out once that alert had been updated.
    private fun alertNotificationId(event: String): Int = event.hashCode()

    // Fixed, arbitrary id — every call re-posts to this same id so the notification updates in
    // place each periodic check instead of stacking a new one every ~30 minutes.
    private const val WEATHER_STATUS_NOTIFICATION_ID = 778821

    /** Posts (or updates) the ongoing "current conditions" notification. `setOngoing(true)`
     * makes it non-swipeable — a deliberate choice (see NOTIFICATIONS_ROADMAP.md) over a normal
     * dismissible notification that would just silently reappear at the next check anyway;
     * turning the Settings toggle off is what actually removes it, via [cancelWeatherStatus].
     * `setOnlyAlertOnce(true)` is a second belt-and-suspenders guard (alongside the LOW-importance
     * channel) against any sound/vibration/heads-up on the periodic updates. */
    fun notifyWeatherStatus(context: Context, data: WeatherData) {
        if (!hasPermission(context)) return
        // N1: the most useful line collapsed, the rest when expanded — see StatusNotificationText.
        val text = StatusNotificationText.build(data)
        val builder = NotificationCompat.Builder(context, WeatherNotificationChannels.WEATHER_STATUS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(text.title)
            .setContentText(text.collapsed)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text.lines.joinToString("\n")))
            // The condition's own glyph (rain, snow, moon…) beside the text, drawn by the same
            // code as the app and widget icons. Android doesn't let an app colour a normal
            // notification's background, so this is how the condition shows at a glance.
            .setLargeIcon(conditionIcon(context, data.currentIcon, data.isDay))
        // The header's time is when the forecast was fetched ("Updated 3:40 PM" in effect), not
        // when the notification was last re-posted.
        if (data.fetchedAt > 0L) builder.setWhen(data.fetchedAt).setShowWhen(true)
        val notification = builder
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setAutoCancel(false)
            .setContentIntent(contentIntent(context))
            .build()
        NotificationManagerCompat.from(context).notify(WEATHER_STATUS_NOTIFICATION_ID, notification)
    }

    /** Removes the ongoing weather-status notification — called when the Settings toggle turns
     * it off, since [notifyWeatherStatus]'s `setOngoing(true)` means the user can't swipe it away
     * themselves. */
    fun cancelWeatherStatus(context: Context) {
        NotificationManagerCompat.from(context).cancel(WEATHER_STATUS_NOTIFICATION_ID)
    }

    /** Whether the ongoing status notification is on screen now. */
    fun isWeatherStatusShowing(context: Context): Boolean =
        context.getSystemService(android.app.NotificationManager::class.java)
            ?.activeNotifications?.any { it.id == WEATHER_STATUS_NOTIFICATION_ID } == true

    /** The status notification's large icon, in colours for the shade's current theme: the
     * widget's near-white cloud vanishes on a light shade. Drawn when posted, so a theme switch
     * shows from the next update (within 30 minutes). `internal` so the debug
     * NotificationQaActivity checks exactly what the notification shows. */
    internal fun conditionIcon(
        context: Context,
        code: Int,
        isDay: Boolean,
        darkShade: Boolean = isDarkTheme(context),
    ) = renderGlyphBitmap(
        code, isDay,
        context.resources.getDimensionPixelSize(android.R.dimen.notification_large_icon_width),
        if (darkShade) VividGlyphColors else VividOnLightGlyphColors,
    )

    private fun isDarkTheme(context: Context): Boolean =
        context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
            Configuration.UI_MODE_NIGHT_YES

    private fun hasPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }

    private fun contentIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
