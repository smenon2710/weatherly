package com.example.weatherly.util

import java.util.Locale
import kotlin.math.roundToInt

/**
 * When visibility is worth a card (V6, versionCode 20), and why it's poor.
 *
 * Below [POOR_KM] — about where haze and heavy snow start to matter — the Visibility card shows;
 * above it, "15 mi" is a non-event and the card is left out. [FOG_KM] is the meteorological line
 * between mist and fog, the same one WeatherBackground.classify() uses.
 */
object PoorVisibility {
    const val POOR_KM = 5.0
    const val FOG_KM = 1.0

    data class Info(val km: Double, val cause: String)

    /** Null when visibility is fine or unknown. [code] is the current WMO code. */
    fun of(meters: Double?, code: Int, aqi: Int?): Info? {
        val km = (meters ?: return null) / 1000.0
        if (km >= POOR_KM) return null
        return Info(km, cause(km, code, aqi))
    }

    fun cause(km: Double, code: Int, aqi: Int?): String = when {
        code in 45..48 -> if (km < FOG_KM) "Fog" else "Mist"
        isSnowCode(code) -> "Snow"
        isRainCode(code) || code in 95..99 -> "Rain"
        (aqi ?: 0) > 100 -> "Haze"
        km < FOG_KM -> "Fog"
        else -> "Mist or haze"
    }

    /** "400 m", "2.5 km", "0.3 mi", "3 mi" — finer than the whole units the rest of the app uses,
     * which would show fog as "0 km". */
    fun distanceText(meters: Double, miles: Boolean): String = if (miles) {
        val mi = meters / 1609.34
        // Open-Meteo reports 0 m inside cloud (Mount Washington, 2026-12-14): "0.0 mi" read oddly.
        if (mi < 0.05) "under 0.1 mi"
        else if (mi < 2) String.format(Locale.US, "%.1f mi", mi) else "${mi.roundToInt()} mi"
    } else {
        if (meters < 25) "under 50 m"
        else if (meters < 1000) "${((meters / 50).roundToInt() * 50).coerceAtLeast(50)} m"
        else if (meters < 2000) String.format(Locale.US, "%.1f km", meters / 1000)
        else "${(meters / 1000).roundToInt()} km"
    }

    fun sentence(info: Info, meters: Double, miles: Boolean): String {
        val dist = distanceText(meters, miles)
        val where = if (dist.startsWith("under")) "Visibility is $dist in ${info.cause.lowercase()}."
            else "Visibility is down to about $dist in ${info.cause.lowercase()}."
        return if (info.km < FOG_KM) "$where Allow extra time and use dipped headlights if you're driving."
        else "$where Distant objects can be hard to make out; take care on fast roads."
    }
}
