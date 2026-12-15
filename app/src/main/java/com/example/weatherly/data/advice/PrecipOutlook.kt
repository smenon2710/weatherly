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
        /** One bar per hour, 0..1 of [scaleTop]: the expected amount on a real scale (or the
         * chance out of 100%, when no amount is forecast). The card and the sheet both draw it. */
        val bars: List<Float>,
        /** Whether each hour's bar is snow (drawn in the snow colour). */
        val snowHours: List<Boolean>,
        /** True when [bars] show the chance, because no measurable amount is forecast. */
        val barsAreChance: Boolean,
        /** Hour labels ("Now", "3 PM", …), one per bar. */
        val labels: List<String> = emptyList(),
        /** Each hour's chance of any precipitation, %, one per bar. */
        val chances: List<Int> = emptyList(),
        /** Unit of [scaleTop] and [bandLines]: "mm" or "in" (rain, or rain and snow as melted
         * water), "cm" or "in" (snow only); "%" when [barsAreChance]. */
        val scaleUnit: String = "%",
        /** The chart's top value in [scaleUnit]: a round number at or above the wettest hour,
         * never below light rain's upper limit, so a drizzle draws short bars. */
        val scaleTop: Double = 100.0,
        /** Where light rain ends and heavy rain starts, in [scaleUnit] per hour (AMS Glossary),
         * kept only when below the top of the scale. Empty unless it's rain only — the bands are for rain. */
        val bandLines: List<Double> = emptyList(),
        /** Snow hours are drawn as melted water, on the rain scale (a mix of rain and snow). */
        val snowAsWater: Boolean = false,
        /** The wettest hour, e.g. "3.1 mm/h"; null for a mix or when no amount is forecast. */
        val peakRate: String? = null,
        /** The wettest hour's amount in [scaleUnit]; null when [peakRate] is. */
        val peakAmount: Double? = null,
        /** The scale is snowfall (snow only), not rain or melted water. */
        val scaleIsSnow: Boolean = false
    )

    /**
     * Rain-rate limits from the AMS Glossary of Meteorology, "Rain": light up to 0.25 cm (0.10 in)
     * an hour, moderate up to 0.76 cm (0.30 in), heavy above that.
     * https://glossary.ametsoc.org/wiki/Rain
     */
    fun rainBands(unit: String): List<Double> = if (unit == "in") listOf(0.10, 0.30) else listOf(2.5, 7.6)

    /** "light", "moderate" or "heavy" for an hourly rain amount in [unit] (AMS limits). */
    fun rainIntensity(amount: Double, unit: String): String {
        val (light, heavy) = rainBands(unit)
        return when {
            amount <= light -> "light"
            amount <= heavy -> "moderate"
            else -> "heavy"
        }
    }

    /** "2.5", "10", "0.1" — a scale value without trailing zeros. */
    fun scaleNumber(v: Double): String =
        java.math.BigDecimal(v).setScale(2, java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()

    /** What the chart's bars, dashed lines and percentages mean, in words. */
    fun chartCaption(o: Outlook): String = buildString {
        if (o.barsAreChance) {
            append("Too little is forecast to measure, so the bars show the chance of rain or snow each hour. ")
            append("The dashed line is ${LIKELY}%, where it becomes likely.")
            return@buildString
        }
        val u = o.scaleUnit
        when {
            o.snowAsWater -> append(
                "Rain and snow on one scale: snow hours are shown as the water they melt to " +
                    (if (u == "in") "(7 in of snow is about 1 in of water)." else "(7 cm of snow is about 10 mm of water).")
            )
            o.scaleIsSnow -> o.peakRate?.let { append("Heaviest hour: $it of snow.") }
            else -> {
                if (o.peakRate != null && o.peakAmount != null) {
                    append("Wettest hour: ${o.peakRate}, ${rainIntensity(o.peakAmount, u)} rain.")
                }
                val (light, heavy) = rainBands(u)
                append(
                    if (o.bandLines.isEmpty()) " Light rain is up to ${scaleNumber(light)} $u an hour."
                    else if (o.bandLines.size == 1) " The dashed line is where moderate rain starts (${scaleNumber(light)} $u an hour)."
                    else " The dashed lines are where moderate (${scaleNumber(light)} $u) and heavy (${scaleNumber(heavy)} $u) rain start, per hour."
                )
            }
        }
        append(" Percentages are the chance of rain or snow in that hour.")
    }.trim()

    /**
     * Which hours' chances the chart prints under its bars: every third hour, plus the hour the
     * chance peaks and the wettest hour, so the figures the text quotes are on the chart. A
     * regular hour within 2 of one of those is dropped, so labels don't crowd.
     */
    fun chanceLabelHours(o: Outlook): List<Int> {
        val n = minOf(o.bars.size, o.chances.size)
        if (n == 0) return emptyList()
        val key = listOfNotNull(
            (0 until n).maxByOrNull { o.chances[it] },
            if (o.barsAreChance) null else (0 until n).maxByOrNull { o.bars[it] }
        ).distinct()
        val regular = (0 until n step 3).filter { i -> key.none { kotlin.math.abs(it - i) <= 2 } }
        // Two key hours right next to each other: keep the peak chance only.
        val keys = if (key.size == 2 && kotlin.math.abs(key[0] - key[1]) <= 2) key.take(1) else key
        return (regular + keys).sorted()
    }

    /** Open-Meteo's snowfall is 7 times the depth of the water it melts to ("7 cm snow = 10 mm
     * water"); depths in the same length unit, so cm → mm is ×10/7 and in → in is ÷7. */
    internal fun snowToWater(snow: Double, snowUnit: String): Double =
        if (snowUnit == "cm") snow * 10.0 / 7.0 else snow / 7.0

    /** A round chart top at or above [max], never below [min]. */
    internal fun niceTop(max: Double, min: Double, unit: String): Double {
        val steps = when (unit) {
            "in" -> listOf(0.1, 0.2, 0.3, 0.5, 1.0, 1.5, 2.0, 3.0, 4.0, 6.0)
            "cm" -> listOf(1.0, 2.0, 3.0, 5.0, 10.0, 15.0, 20.0, 30.0)
            else -> listOf(1.0, 2.5, 5.0, 10.0, 15.0, 20.0, 30.0, 50.0, 75.0, 100.0)
        }
        val target = maxOf(max, min)
        return steps.firstOrNull { it >= target - 1e-9 } ?: target
    }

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

        // Each kind relative to its own heaviest hour — only to find the heaviest hour, since rain
        // and snow are in different units. The chart's real scale is worked out below.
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

        // The chart's real scale. Rain only: the rain unit with the AMS bands. Snow only: the snow
        // unit, no bands (snowfall has no standard amount scale; NWS grades snow by visibility).
        // Both: the rain unit, snow hours as melted water — one scale, never two.
        val rainOnly = maxRain > 0 && maxSnow == 0.0
        val snowOnly = maxSnow > 0 && maxRain == 0.0
        val scaleUnit = when {
            !hasAmounts -> "%"
            snowOnly -> w.snowUnit
            else -> w.precipUnit
        }
        val amounts = List(n) { i ->
            when {
                snowOnly -> snow[i]
                else -> rain[i] + (if (snow[i] > 0) snowToWater(snow[i], w.snowUnit) else 0.0)
            }
        }
        val scaleTop = when {
            !hasAmounts -> 100.0
            snowOnly -> niceTop(amounts.max(), if (scaleUnit == "in") 0.5 else 1.0, scaleUnit)
            else -> niceTop(amounts.max(), rainBands(scaleUnit).first(), scaleUnit)
        }
        val bandLines = if (rainOnly) rainBands(scaleUnit).filter { it < scaleTop - 1e-9 } else emptyList()
        val peakRate = if (hasAmounts && (rainOnly || snowOnly)) {
            ForecastBriefing.amount(amounts.max(), scaleUnit)?.let { "$it/h" }
        } else null
        val peakAmount = if (peakRate != null) amounts.max() else null

        return Outlook(
            kind = kind,
            isSnow = isSnow,
            headline = headline,
            value = value,
            description = description,
            bars = if (hasAmounts) amounts.map { (it / scaleTop).toFloat().coerceIn(0f, 1f) }
                   else chances.map { it / 100f },
            snowHours = List(n) { snow[it] > 0.0 || (!hasAmounts && ForecastBriefing.isSnow(hours[it].icon)) },
            barsAreChance = !hasAmounts,
            labels = hours.map { it.hourLabel },
            chances = chances,
            scaleUnit = scaleUnit,
            scaleTop = scaleTop,
            bandLines = bandLines,
            snowAsWater = hasAmounts && !rainOnly && !snowOnly,
            peakRate = peakRate,
            peakAmount = peakAmount,
            scaleIsSnow = snowOnly
        )
    }
}
