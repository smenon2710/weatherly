package com.example.weatherly.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Android clears an app's notifications when it is updated, so after a Play Store update the
 * ongoing status notification vanished until the next periodic check, up to 30 minutes later
 * (seen on the Pixel after the update to versionCode 19). `MY_PACKAGE_REPLACED` is delivered only
 * to the updated app and is allowed for manifest receivers.
 */
class PackageReplacedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            WeatherNotificationScheduler.restoreStatusIfMissing(context)
        }
    }
}
