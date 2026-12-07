package com.example.weatherly.data.prefs

import android.content.Context
import com.example.weatherly.data.model.WeatherData
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

/**
 * Persists the last successful forecast so the app and widget can show something instantly,
 * offline included. Two slots (A2):
 * - [Slot.APP]: whatever place the app last showed, browsed city or not — the app's cold start.
 * - [Slot.DEVICE]: the device's own current location only — read and written by the widget, and
 *   also written by the app whenever it shows the current location. The widget never reads
 *   [Slot.APP], so it can't present a browsed city as "where you are".
 *
 * The saved time is when the forecast was fetched ([WeatherData.fetchedAt]), not when it was
 * saved: a result served from the repository's 30-minute memory cache would otherwise be stored as
 * brand new.
 */
class ForecastCache(context: Context, slot: Slot = Slot.APP) {

    enum class Slot(internal val prefsName: String) {
        APP("forecast_cache"),
        DEVICE("forecast_cache_device")
    }

    private val prefs = context.getSharedPreferences(slot.prefsName, Context.MODE_PRIVATE)

    fun save(data: WeatherData) {
        prefs.edit()
            .putString(KEY_DATA, encode(data))
            .putLong(KEY_TS, savedTime(data, System.currentTimeMillis()))
            .apply()
    }

    /** Returns the cached data + when it was fetched, or null if nothing is cached. */
    fun load(): Pair<WeatherData, Long>? {
        val json = prefs.getString(KEY_DATA, null) ?: return null
        val ts = prefs.getLong(KEY_TS, 0L)
        return decode(json)?.let { it to ts }
    }

    internal companion object {
        private const val KEY_DATA = "data"
        private const val KEY_TS = "ts"

        private val adapter: JsonAdapter<WeatherData> by lazy {
            Moshi.Builder().add(KotlinJsonAdapterFactory()).build().adapter(WeatherData::class.java)
        }

        fun encode(data: WeatherData): String = adapter.toJson(data)

        /** Null for unreadable JSON. Fields missing from JSON written by an older version take
         * their constructor defaults — which is why every newer [WeatherData] field has one. */
        fun decode(json: String): WeatherData? = runCatching { adapter.fromJson(json) }.getOrNull()

        /** The fetch time when known; forecasts from before `fetchedAt` existed use [now]. */
        fun savedTime(data: WeatherData, now: Long): Long = data.fetchedAt.takeIf { it > 0 } ?: now
    }
}
