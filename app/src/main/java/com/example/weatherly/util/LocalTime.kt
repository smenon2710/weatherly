package com.example.weatherly.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Live-updating "8:42 PM"-style clock for an IANA zone id (e.g. "America/New_York"), as returned
 * by Open-Meteo's forecast (`timezone`, via the existing `timezone=auto` request) and geocoding
 * (`timezone` per result) responses — no separate timezone lookup or API call needed.
 *
 * Recomputes from [ZonedDateTime.now] on every tick rather than caching a fixed UTC offset once,
 * so a session left open across a DST transition still reads correctly. Returns null for a null
 * or unrecognized zone id (defensive against unexpected upstream data, same as this app's other
 * `runCatching` guards around external API fields) so callers can simply omit the row/label
 * rather than render a broken clock.
 */
@Composable
fun rememberLocalTimeText(timezone: String?): String? {
    if (timezone == null) return null
    var text by remember(timezone) { mutableStateOf(formatLocalTime(timezone)) }
    LaunchedEffect(timezone) {
        while (true) {
            delay(30_000)
            text = formatLocalTime(timezone)
        }
    }
    return text
}

private fun formatLocalTime(timezone: String): String? = runCatching {
    // Locale.getDefault() read fresh on every call, not cached in a top-level val — a cached
    // formatter would freeze in whatever locale was active the first time this ran, so a live
    // in-session locale change (no process restart) would silently stop reflecting it. Matches
    // WeatherRepository.formatNwsTime()'s existing pattern for the same reason.
    val formatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
    ZonedDateTime.now(ZoneId.of(timezone)).format(formatter)
}.getOrNull()

/**
 * The hour of day (with minutes as a fraction, e.g. 18.5 for 6:30 PM) at a place, from its IANA
 * zone id ([com.example.weatherly.data.model.WeatherData.timezone]). Falls back to the phone's own
 * zone when the id is null or unknown — e.g. a forecast cached before the field existed.
 *
 * For anything that compares "now" with the viewed place's sunrise/sunset or time of day: the
 * phone's clock is wrong for a city in another zone (R6) — 9 AM in New Jersey is 3 PM in Paris.
 */
fun placeHourOfDay(timezone: String?, now: Instant = Instant.now()): Float {
    val zone = timezone?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.systemDefault()
    val t = now.atZone(zone)
    return t.hour + t.minute / 60f
}

/** "just now", "12m ago" or "3h ago" for a time [fromMs] before [nowMs]. */
fun ageText(fromMs: Long, nowMs: Long): String {
    val minutes = ((nowMs - fromMs) / 60_000L).coerceAtLeast(0)
    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "${minutes}m ago"
        else -> "${minutes / 60}h ago"
    }
}
