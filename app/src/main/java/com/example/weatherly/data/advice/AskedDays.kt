package com.example.weatherly.data.advice

import java.time.DateTimeException
import java.time.LocalDate

/**
 * Which forecast days a chat question names — "Dec 10", "December 10th", "the 10th", "12/10",
 * "Thursday", "tomorrow", "day after tomorrow". Asked "will the weather be good on Dec 10",
 * Gemini Nano answered with tomorrow's line about one time in five (Pixel 9 Pro, 2026-12-07)
 * although the Dec 10 line was in the prompt, so the chat now points the model at the right line
 * instead of leaving it to find it.
 */
object AskedDays {

    data class Result(
        /** Indexes into the forecast's days, in the order the question names them. */
        val days: List<Int>,
        /** Dates the question names that the forecast doesn't cover, as the user wrote them. */
        val outside: List<String>
    )

    private val MONTHS = mapOf(
        "jan" to 1, "january" to 1, "feb" to 2, "february" to 2, "mar" to 3, "march" to 3,
        "apr" to 4, "april" to 4, "may" to 5, "jun" to 6, "june" to 6, "jul" to 7, "july" to 7,
        "aug" to 8, "august" to 8, "sep" to 9, "sept" to 9, "september" to 9, "oct" to 10,
        "october" to 10, "nov" to 11, "november" to 11, "dec" to 12, "december" to 12
    )
    private val MONTH = MONTHS.keys.sortedByDescending { it.length }.joinToString("|")
    private const val ORD = "(?:st|nd|rd|th)?"
    private val MONTH_DAY = Regex("""\b($MONTH)\.?\s+(\d{1,2})$ORD\b""")
    private val DAY_MONTH = Regex("""\b(\d{1,2})$ORD\s+(?:of\s+)?($MONTH)\b""")
    // Not a fraction: "1/2 inch", "3/4 in", "1 1/2" are amounts, not January 2 or March 4.
    private val NUMERIC = Regex("""(?<![\d/]\s?)\b(\d{1,2})/(\d{1,2})\b(?!\s*(?:inch|in\b|"|cm|mm|ft|mile|mi\b|of\b))""")
    private val THE_NTH = Regex("""\bthe\s+(\d{1,2})(?:st|nd|rd|th)\b""")
    private val WEEKDAYS = listOf("monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday")
    private val WEEKDAY = Regex("""\b(${WEEKDAYS.joinToString("|")})\b""")

    /** [dates] are the forecast's days in order, the first being today at the viewed place. */
    fun find(text: String, dates: List<LocalDate>): Result {
        if (dates.isEmpty()) return Result(emptyList(), emptyList())
        val t = text.lowercase()
        val today = dates.first()
        val hits = mutableListOf<Pair<Int, Any>>() // position in text, then a date or an outside label

        fun dated(pos: Int, month: Int, day: Int, written: String) {
            val date = try {
                LocalDate.of(today.year, month, day)
            } catch (_: DateTimeException) {
                return
            }
            // "Jan 3" asked in late December means next year's.
            val resolved = if (date.isBefore(today.minusMonths(6))) date.plusYears(1) else date
            hits += pos to (if (resolved in dates) resolved else written)
        }

        MONTH_DAY.findAll(t).forEach { m ->
            dated(m.range.first, MONTHS.getValue(m.groupValues[1]), m.groupValues[2].toInt(), m.value)
        }
        DAY_MONTH.findAll(t).forEach { m ->
            if (hits.none { it.first in m.range }) {
                dated(m.range.first, MONTHS.getValue(m.groupValues[2]), m.groupValues[1].toInt(), m.value)
            }
        }
        NUMERIC.findAll(t).forEach { m ->
            val (a, b) = m.groupValues[1].toInt() to m.groupValues[2].toInt()
            if (a in 1..12 && b in 1..31) dated(m.range.first, a, b, m.value) // US month/day
        }
        THE_NTH.findAll(t).forEach { m ->
            val n = m.groupValues[1].toInt()
            if (n in 1..31) hits += m.range.first to (dates.firstOrNull { it.dayOfMonth == n } ?: m.value)
        }
        WEEKDAY.findAll(t).forEach { m ->
            val dow = WEEKDAYS.indexOf(m.groupValues[1]) + 1
            dates.firstOrNull { it.dayOfWeek.value == dow }?.let { hits += m.range.first to it }
        }
        Regex("""\bday after tomorrow\b""").find(t)?.let { m ->
            dates.getOrNull(2)?.let { hits += m.range.first to it }
        }
        Regex("""\btomorrow\b""").findAll(t)
            .filterNot { m -> t.substring(0, m.range.first).trimEnd().endsWith("day after") }
            .forEach { m -> dates.getOrNull(1)?.let { hits += m.range.first to it } }

        val ordered = hits.sortedBy { it.first }.map { it.second }
        return Result(
            days = ordered.filterIsInstance<LocalDate>().distinct().map { dates.indexOf(it) },
            outside = ordered.filterIsInstance<String>().distinct()
        )
    }
}
