package com.example.weatherly.data.advice

import com.example.weatherly.data.model.HourEntry
import com.example.weatherly.data.model.WeatherData

/**
 * The next hours split into parts of the day — night 12 AM–5 AM, morning 6–11, afternoon
 * 12 PM–4 PM, evening 5 PM–11 PM — each with its highest precipitation chance (C1c). Used for the
 * chat's PRECIP BY PART OF DAY line and for the built-in answer to "will it rain this evening?":
 * asked about a part of the day, Gemini Nano quoted the current hour's chance, or today's overall
 * 100%, for an evening forecast at 0%.
 */
object PrecipPeriods {

    data class Period(
        /** 0 = today (the day "Now" falls in), 1 = the next calendar day, … */
        val day: Int,
        /** 0 night, 1 morning, 2 afternoon, 3 evening. */
        val part: Int,
        val name: String,
        /** "now–11 PM", "6 AM–11 AM", or one label. */
        val span: String,
        /** Highest hourly chance, null when no hour has one. */
        val peak: Int?,
        val peakLabel: String,
        /** Indexes into the hour list. */
        val hourIndexes: List<Int>
    )

    /**
     * The hours the chat describes: the 24-hour window from "Now", then the rest of tomorrow from
     * tomorrow's own hourly breakdown, so "tomorrow afternoon" is covered at any time of day. At
     * 11 AM the window ends at 10 AM tomorrow, and asked about tomorrow afternoon Gemini Nano
     * quoted this evening's gusts (2026-12-07). Window hours from an older cache get their wind and
     * snowfall from the window's own lists.
     */
    fun chatHours(w: WeatherData): List<HourEntry> {
        val window = w.hourly.mapIndexed { i, h ->
            h.copy(
                windSpeed = h.windSpeed ?: w.hourlyWind.getOrNull(i),
                windGust = h.windGust ?: w.hourlyWindGust.getOrNull(i),
                snowfall = h.snowfall ?: w.hourlySnowfall.getOrNull(i)
            )
        }
        val tomorrow = w.daily.getOrNull(1)?.dayHourly.orEmpty()
        if (window.isEmpty() || tomorrow.isEmpty()) return window
        // Hours of tomorrow already in the window: everything from its "12 AM" on.
        val midnight = window.indexOfFirst { it.hourLabel == "12 AM" }
        val alreadyIn = if (midnight < 0) 0 else window.size - midnight
        return window + tomorrow.drop(alreadyIn)
    }

    private fun clock(label: String): Int? {
        val m = Regex("""^(\d{1,2}) (AM|PM)$""").matchEntire(label) ?: return null
        val h = m.groupValues[1].toInt() % 12
        return if (m.groupValues[2] == "PM") h + 12 else h
    }

    /** Hour labels are `WeatherRepository.formatHour()`'s Locale.US "11 PM", with "Now" first;
     * hours whose clock time can't be read are skipped. */
    fun of(hours: List<HourEntry>): List<Period> {
        val clocks = hours.mapIndexed { i, h ->
            clock(h.hourLabel) ?: if (i == 0) hours.getOrNull(1)?.let { clock(it.hourLabel) }?.let { (it + 23) % 24 } else null
        }
        data class Slot(val i: Int, val day: Int, val part: Int, val label: String)
        var day = 0
        val slots = hours.indices.mapNotNull { i ->
            val c = clocks[i] ?: return@mapNotNull null
            if (i > 0 && c == 0) day++
            val part = when (c) { in 0..5 -> 0; in 6..11 -> 1; in 12..16 -> 2; else -> 3 }
            Slot(i, day, part, if (i == 0 && hours[0].hourLabel == "Now") "now" else hours[i].hourLabel)
        }
        // After midnight the day ahead is marked "(later today)": people may still call it
        // "tomorrow", and the chat rules tell the model to say which day it means.
        val afterMidnight = slots.firstOrNull()?.let { it.day == 0 && it.part == 0 } == true
        return slots.groupBy { it.day to it.part }.map { (key, group) ->
            val (d, part) = key
            val name = when {
                d == 0 && part == 0 -> "the rest of the night"
                d == 0 && afterMidnight ->
                    listOf("", "this morning (later today)", "this afternoon (later today)", "this evening (later today)")[part]
                d == 0 -> listOf("", "this morning", "this afternoon", "this evening")[part]
                d == 1 && part == 0 -> "overnight"
                d == 1 -> listOf("", "tomorrow morning", "tomorrow afternoon", "tomorrow evening")[part]
                else -> listOf("the following night", "the following morning", "the following afternoon", "the following evening")[part]
            }
            val top = group.maxBy { hours[it.i].precipChance ?: -1 }
            Period(
                day = d, part = part, name = name,
                span = if (group.size == 1) group.first().label else "${group.first().label}–${group.last().label}",
                peak = hours[top.i].precipChance, peakLabel = top.label,
                hourIndexes = group.map { it.i }
            )
        }
    }

    private val PRECIP_WORDS = Regex("""\b(rain|raining|rainy|umbrella|wet|shower|showers|drizzle|snow|snowing|precip|precipitation|storm|storms)\b""")
    private val PART_WORDS = Regex("""\b(tonight|overnight|morning|afternoon|evening)\b""")

    /**
     * Which of [periods] (from [of]) a question names: "tonight" is this evening plus overnight
     * (the rest of the night after midnight), "overnight" the coming night, "tomorrow afternoon"
     * the next day's afternoon. Empty when none, when a named part is already over, or for
     * "tomorrow morning" asked after midnight (which morning is meant is unclear).
     */
    fun askedParts(text: String, periods: List<Period>): List<Int> {
        val t = text.lowercase()
        val tomorrow = Regex("""\btomorrow\b""").containsMatchIn(t)
        val afterMidnight = periods.firstOrNull()?.let { it.day == 0 && it.part == 0 } == true
        fun at(day: Int, part: Int) = periods.indexOfFirst { it.day == day && it.part == part }.takeIf { it >= 0 }
        return PART_WORDS.findAll(t).flatMap { m ->
            when (m.value) {
                "tonight" -> if (afterMidnight) listOf(at(0, 0)) else listOf(at(0, 3), at(1, 0))
                "overnight" -> listOf(if (afterMidnight) at(0, 0) else at(1, 0))
                else -> {
                    val part = when (m.value) { "morning" -> 1; "afternoon" -> 2; else -> 3 }
                    when {
                        !tomorrow -> listOf(at(0, part))
                        afterMidnight -> emptyList()
                        else -> listOf(at(1, part))
                    }
                }
            }
        }.filterNotNull().distinct().toList()
    }

    /**
     * A built-in answer to a short rain/umbrella/snow question about one part of the day — "will
     * it rain this evening?", "umbrella for tonight?" — or null to leave it to the AI: longer or
     * mixed questions, other days, and "tomorrow morning" asked after midnight (which morning is
     * meant is unclear).
     */
    fun answer(text: String, w: WeatherData): String? {
        val t = text.lowercase()
        if (t.trim().split(Regex("\\s+")).size > 14) return null
        if (!PRECIP_WORDS.containsMatchIn(t)) return null
        val parts = PART_WORDS.findAll(t).map { it.value }.toSet()
        if (parts.size != 1) return null
        if (Regex("""\b(week|weekend|(mon|tues|wednes|thurs|fri|satur|sun)day)\b""").containsMatchIn(t)) return null
        val tomorrow = "tomorrow" in t
        val hours = chatHours(w)
        val periods = of(hours)
        if (periods.isEmpty()) return null
        val afterMidnight = periods.first().let { it.day == 0 && it.part == 0 }
        val picked: List<Period> = when (val p = parts.single()) {
            "tonight", "overnight" -> when {
                tomorrow -> return null
                afterMidnight -> periods.filter { it.day == 0 && it.part == 0 }
                else -> periods.filter { (it.day == 0 && it.part == 3) || (it.day == 1 && it.part == 0) }
            }
            else -> {
                val part = when (p) { "morning" -> 1; "afternoon" -> 2; else -> 3 }
                if (tomorrow && afterMidnight) return null
                periods.filter { it.day == (if (tomorrow) 1 else 0) && it.part == part }
            }
        }
        if (picked.isEmpty() || picked.all { it.peak == null }) return null
        val idx = picked.flatMap { it.hourIndexes }
        val top = picked.maxBy { it.peak ?: -1 }
        val peak = top.peak ?: 0
        val snow = idx.any { (hours[it].snowfall ?: 0.0) > 0.0 }
        val kind = if (snow) "snow" else "rain"
        // "(later today)" helps the model; in a reply it would sit next to the time span.
        val name = picked.first().name.removeSuffix(" (later today)").replaceFirstChar { it.uppercase() } +
            (if (picked.size > 1) " and overnight" else "")
        val span = "${picked.first().span.substringBefore('–')}–${picked.last().span.substringAfterLast('–')}"
        return when {
            peak == 0 -> "$name ($span) looks dry — no $kind expected."
            peak < 20 -> "$name ($span) looks mostly dry: the chance of $kind stays low, at most $peak% around ${top.peakLabel}."
            peak < 50 -> "$name ($span), $kind is possible — up to $peak% around ${top.peakLabel}. " +
                (if (snow) "Worth dressing for it." else "A small umbrella wouldn't hurt.")
            else -> "$name ($span), $kind is likely — up to $peak% around ${top.peakLabel}. " +
                (if (snow) "Plan for slick roads and paths." else "Take an umbrella.")
        }
    }
}
