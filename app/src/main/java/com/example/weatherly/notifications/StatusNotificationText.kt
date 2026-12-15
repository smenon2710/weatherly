package com.example.weatherly.notifications

import com.example.weatherly.data.advice.PrecipOutlook
import com.example.weatherly.data.model.WeatherData
import com.example.weatherly.util.windAdvisory
import com.example.weatherly.util.windToKmh

/**
 * What the ongoing weather-status notification says (N1, versionCode 20).
 *
 * Collapsed: the temperature and condition, then the single most useful line — an active alert,
 * else rain or snow on the way, else feels-like with today's high and low. Expanded: feels-like
 * and high/low first, then only the lines that apply now (alert, rain or snow, wind, UV, air
 * quality).
 *
 * Rain/snow, wind and UV look only [HOURS_AHEAD] hours ahead, like Pixel Weather's and Apple
 * Weather's "next hour or two" view: a notification that sits in the shade all day is about what's
 * happening soon. Before (2026-12-13) rain/snow looked 24 hours ahead ("Rain from about 9 AM
 * tomorrow" at 7 PM) and wind used the day's peak gust, even after those gusts had passed — the
 * notification read as crowded. The app's own cards still show the longer view. Alerts are shown
 * whenever NWS has them active: they are official and already in effect. Each line comes from the code the app's own cards use — [PrecipOutlook] for rain and
 * snow, [windAdvisory] for wind, the UV and AQI bands — so the notification can't disagree with
 * the screen for the same fetch. AccuWeather's and The Weather Channel's ongoing notifications
 * (checked 2026-12-12) show little beyond the temperature, so there was no richer layout to match.
 */
object StatusNotificationText {

    data class Text(val title: String, val collapsed: String, val lines: List<String>)

    /** How far ahead rain/snow, wind and UV look: now plus this many hours. */
    const val HOURS_AHEAD = 3

    /** Gusts at or above this (km/h) in the next [HOURS_AHEAD] hours get a line — "Windy" on the Wind tile. */
    const val WINDY_GUST_KMH = 40f
    /** UV at or above this ("High") in the next [HOURS_AHEAD] hours gets a line. */
    const val HIGH_UV = 6
    /** AQI above this (unhealthy for sensitive groups) gets a line. */
    const val POOR_AQI = 100

    fun build(d: WeatherData): Text {
        val title = "${d.currentTempC}° · ${d.condition}"
        val basics = listOfNotNull(
            d.realFeelC?.let { "Feels like $it°" },
            "H:${d.highTodayC}° L:${d.lowTodayC}°",
        ).joinToString(" · ")

        val alert = d.alerts.firstOrNull()?.let { a ->
            val until = a.expiresLabel?.let { " until $it" } ?: ""
            val more = if (d.alerts.size > 1) " (+${d.alerts.size - 1} more)" else ""
            "${a.event}$until$more"
        }
        val precip = PrecipOutlook.of(d, HOURS_AHEAD)?.headline

        // Gusts now and over the next few hours (all in the user's wind unit, whatever the names say).
        val gusts = listOfNotNull(d.windGustKmh) + d.hourlyWindGust.take(HOURS_AHEAD + 1)
        val wind = gusts.maxOrNull()?.let { gust ->
            val kmh = windToKmh(gust.toFloat(), d.windUnit)
            // "Very windy", not windAdvisory()'s top word "Strong gusts": that read "Strong gusts:
            // gusts up to 46 mph" (seen on the Pixel, 2026-12-14).
            val word = if (kmh >= 60f) "Very windy" else windAdvisory(kmh)
            if (kmh >= WINDY_GUST_KMH) "$word: gusts up to $gust ${d.windUnit}" else null
        }

        val uv = d.hourlyUv.take(HOURS_AHEAD + 1).withIndex().maxByOrNull { it.value }
            ?.takeIf { it.value >= HIGH_UV }
            ?.let { (i, v) ->
                val band = when { v >= 11 -> "extreme"; v >= 8 -> "very high"; else -> "high" }
                val at = if (i == 0) "now" else d.hourLabels.getOrNull(i)?.let { "around $it" } ?: ""
                "UV $band ($v) $at".trim()
            }

        val aqi = d.aqi?.takeIf { it > POOR_AQI }?.let { "Air quality $it · ${d.aqiLabel ?: "unhealthy"}" }

        val lines = listOfNotNull(basics, alert, precip, wind, uv, aqi)
        return Text(title, alert ?: precip ?: basics, lines)
    }
}
