package com.example.weatherly.util

import kotlin.math.roundToInt

/**
 * Where "now" sits in the day, for the daylight dial (versionCode 19): whether the sun is up, how
 * long until it next sets or rises, and how long today's daylight lasts. Hours are the viewed
 * place's local clock as fractions (7.5 = 7:30 AM). [tomorrowRiseH] is used only after sunset;
 * without it, today's sunrise stands in (they differ by a minute or two).
 */
data class Daylight(val isDay: Boolean, val minutesToNext: Int, val dayLengthMinutes: Int)

fun daylight(nowH: Float, riseH: Float, setH: Float, tomorrowRiseH: Float? = null): Daylight {
    val isDay = nowH >= riseH && nowH < setH
    val hoursToNext = when {
        isDay -> setH - nowH
        nowH < riseH -> riseH - nowH
        else -> (tomorrowRiseH ?: riseH) + 24f - nowH
    }
    return Daylight(
        isDay = isDay,
        minutesToNext = (hoursToNext * 60f).roundToInt().coerceAtLeast(0),
        dayLengthMinutes = ((setH - riseH) * 60f).roundToInt().coerceAtLeast(0)
    )
}

/** "4h 12m", "9h", "35m". */
fun durationText(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h == 0 -> "${m}m"
        m == 0 -> "${h}h"
        else -> "${h}h ${m}m"
    }
}

/** Hour of the day from "7:07 AM" or "18:30" (7.1167, 18.5); null for "--" or anything else. */
fun clockHour(time: String?): Float? {
    if (time == null || time == "--") return null
    val clean = time.trim().uppercase()
    val isPM = clean.endsWith("PM")
    val isAM = clean.endsWith("AM")
    val parts = clean.removeSuffix("PM").removeSuffix("AM").trim().split(":")
    val h = parts.getOrNull(0)?.trim()?.toFloatOrNull() ?: return null
    val m = parts.getOrNull(1)?.trim()?.toFloatOrNull() ?: 0f
    var hour = h + m / 60f
    if (isPM && h < 12f) hour += 12f
    if (isAM && h == 12f) hour -= 12f
    return hour
}

/** Minutes from sunrise to sunset, or null when either is missing (polar day or night). */
fun dayLengthMinutes(d: com.example.weatherly.data.model.DayEntry): Int? {
    val rise = clockHour(d.sunrise) ?: return null
    val set = clockHour(d.sunset) ?: return null
    return if (set > rise) ((set - rise) * 60f).roundToInt() else null
}

/**
 * Whether days are getting longer or shorter over the forecast, in one sentence. Shared by the
 * Daylight sheet and the chat so the two can never disagree: asked "are days getting longer or
 * shorter?" in early December, Gemini Nano said longer while the sheet said shorter — the chat had
 * only today's sunrise and sunset to go on (2026-12-07). Compares the first and last forecast
 * days rather than today and tomorrow, whose one-minute difference rounds away; near a solstice,
 * where the week's shortest (or longest) day falls in the middle, it says so.
 */
fun daylightTrend(days: List<com.example.weatherly.data.model.DayEntry>): String? {
    val known = days.mapIndexedNotNull { i, d -> dayLengthMinutes(d)?.let { i to it } }
    if (known.size < 2) return null
    fun name(i: Int) = when (i) {
        0 -> "today"
        1 -> "tomorrow"
        else -> days[i].fullDateLabel
    }
    val (firstI, first) = known.first()
    val (lastI, last) = known.last()
    val (minI, min) = known.minBy { it.second }
    val (maxI, max) = known.maxBy { it.second }
    return when {
        minI != firstI && minI != lastI && min < first && min < last ->
            "Days are at their shortest around ${name(minI)} (${durationText(min)} of daylight) and get longer after that."
        maxI != firstI && maxI != lastI && max > first && max > last ->
            "Days are at their longest around ${name(maxI)} (${durationText(max)} of daylight) and get shorter after that."
        last < first ->
            "Days are getting shorter: ${durationText(first)} of daylight ${name(firstI)}, ${durationText(last)} by ${name(lastI)}."
        last > first ->
            "Days are getting longer: ${durationText(first)} of daylight ${name(firstI)}, ${durationText(last)} by ${name(lastI)}."
        else -> "Daylight stays about the same all week, about ${durationText(first)}."
    }
}
