package com.example.weatherly.data.advice

import com.example.weatherly.data.model.WeatherData

/**
 * Whether rain or snow is coming in the next 24 hours, and when (V2, versionCode 20). Backs the
 * Precipitation card, which now appears only when something is falling or likely: on a dry day
 * the old card was "0 mm · In last hour" over a flat line, on most days of the year.
 *
 * "Likely" is a 40% hourly chance, the same threshold as the 7-day list's rain badge. Rain or
 * snow is decided from the real per-hour amounts (rain+showers vs snowfall), never from the
 * probability, which doesn't say which (see CLAUDE.md's Key invariants). Rain amounts are in
 * [WeatherData.precipUnit], snow in [WeatherData.snowUnit] — never added together.
 */
object PrecipOutlook {

    /** An hourly chance at or above this makes precipitation "likely" (the 7-day badge's 40%). */
    const val LIKELY = 40

    data class Outlook(
        /** "rain", "snow" or "rain and snow". */
        val kind: String,
        /** Snow is the main kind (picks the card's icon and colour). */
        val isSnow: Boolean,
        /** The card's sentence, e.g. "Rain from about 3 PM, heaviest around 6 PM." */
        val headline: String,
        /** The card's figure, e.g. "4.2 mm" or "1.5 cm"; "Light" when it rounds to nothing. */
        val value: String,
        /** The sheet's text: the headline, the expected total and the peak chance. */
        val description: String,
        /** One bar per hour, 0..1: expected amount (or chance, when no amount is forecast). */
        val bars: List<Float>,
        /** Whether each hour's bar is snow (drawn in the snow colour). */
        val snowHours: List<Boolean>,
        /** True when [bars] show the chance, because no measurable amount is forecast. */
        val barsAreChance: Boolean
    )

    /**
     * [hoursAhead] limits the look to now plus that many hours (the status notification uses 3);
     * null looks at the whole hourly window, as the card and the chat do.
     */
    fun of(w: WeatherData, hoursAhead: Int? = null): Outlook? {
        val hours = hoursAhead?.let { w.hourly.take(it + 1) } ?: w.hourly
        val n = hours.size
        if (n == 0) return null
        val chances = hours.map { it.precipChance ?: 0 }
        val rain = List(n) { w.hourlyPrecipAmount.getOrNull(it) ?: 0.0 }
        val snow = List(n) { w.hourlySnowfall.getOrNull(it) ?: 0.0 }

        val snowingNow = (w.currentSnowfall ?: 0.0) > 0 || ForecastBriefing.isSnow(w.currentIcon)
        val fallingNow = snowingNow || (w.currentRainMm ?: 0.0) > 0 || ForecastBriefing.isPrecip(w.currentIcon)
        val firstLikely = chances.indexOfFirst { it >= LIKELY }.takeIf { it >= 0 }
        if (!fallingNow && firstLikely == null) return null

        val rainTotal = rain.sum()
        val snowTotal = snow.sum()
        val rainText = ForecastBriefing.amount(rainTotal, w.precipUnit)
        val snowText = ForecastBriefing.amount(snowTotal, w.snowUnit)
        val peakChance = chances.indices.maxBy { chances[it] }
        val kind = when {
            rainText != null && snowText != null -> "rain and snow"
            snowText != null -> "snow"
            rainText != null -> "rain"
            snowingNow || ForecastBriefing.isSnow(hours[peakChance].icon) -> "snow"
            else -> "rain"
        }
        // A mix shows as rain (its figure and colour); the sheet's text gives both amounts.
        val isSnow = kind == "snow"

        // Each kind scaled to its own heaviest hour, since rain and snow are in different units.
        val maxRain = rain.max()
        val maxSnow = snow.max()
        val score = List(n) { i ->
            maxOf(if (maxRain > 0) rain[i] / maxRain else 0.0, if (maxSnow > 0) snow[i] / maxSnow else 0.0)
        }
        val hasAmounts = maxRain > 0 || maxSnow > 0
        val heaviest = if (hasAmounts) score.indices.maxBy { score[it] } else peakChance

        // Hours past midnight are tomorrow's; say so, since "from 3 AM" alone is ambiguous.
        val midnight = hours.indexOfFirst { it.hourLabel == "12 AM" }.takeIf { it > 0 }
        fun at(i: Int): String {
            val label = hours[i].hourLabel
            return when {
                label == "Now" -> "now"
                label == "12 AM" -> "midnight"
                midnight != null && i > midnight -> "$label tomorrow"
                else -> label
            }
        }

        val noun = kind.replaceFirstChar { it.uppercase() }
        val headline = if (fallingNow) {
            val verb = when (kind) { "snow" -> "Snowing now"; "rain" -> "Raining now"; else -> "Rain and snow now" }
            val stop = (1 until n).firstOrNull { chances[it] < 30 && !ForecastBriefing.isPrecip(hours[it].icon) }
            when {
                stop != null -> "$verb, easing around ${at(stop)}."
                hoursAhead != null -> "$verb, for at least the next $hoursAhead hours."
                else -> "$verb, and for most of the next $n hours."
            }
        } else {
            val start = firstLikely!!
            val from = if (at(start) == "now") "$noun likely now" else "$noun from about ${at(start)}"
            if (heaviest > start) "$from, heaviest around ${at(heaviest)}." else "$from."
        }

        val value = when (kind) {
            "snow" -> snowText ?: "Light"
            "rain" -> rainText ?: "Light"
            else -> rainText ?: "Light"
        }
        val total = listOfNotNull(rainText?.let { "$it of rain" }, snowText?.let { "$it of snow" })
        val description = buildString {
            append(headline)
            append(
                if (total.isNotEmpty()) " About ${total.joinToString(" and ")} is expected over the next $n hours."
                else " Little is expected to build up."
            )
            append(" The chance peaks at ${chances[peakChance]}% ${if (at(peakChance) == "now") "right now" else "around ${at(peakChance)}"}.")
        }

        return Outlook(
            kind = kind,
            isSnow = isSnow,
            headline = headline,
            value = value,
            description = description,
            bars = if (hasAmounts) score.map { it.toFloat() } else chances.map { it / 100f },
            snowHours = List(n) { snow[it] > 0.0 || (!hasAmounts && ForecastBriefing.isSnow(hours[it].icon)) },
            barsAreChance = !hasAmounts
        )
    }
}
