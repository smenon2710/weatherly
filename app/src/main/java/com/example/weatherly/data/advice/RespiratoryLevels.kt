package com.example.weatherly.data.advice

import com.example.weatherly.data.model.CdcAriRow
import com.example.weatherly.data.model.RespiratoryActivity
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Pure helpers for CDC's state respiratory-illness levels (H1 phase 2). No network here: the
 * repository fetches every state's rows once, and these pick the user's state from them, so the
 * request to CDC never says where the user is.
 */
object RespiratoryLevels {

    /** CDC's labels, calmest first. Anything else ("Data Unavailable") is treated as no reading. */
    val LEVELS = listOf("Very Low", "Low", "Moderate", "High", "Very High")

    /** Postal code (as NWS gives it) → the name CDC's feed uses in `geography`. */
    private val STATE_NAMES = mapOf(
        "AL" to "Alabama", "AK" to "Alaska", "AZ" to "Arizona", "AR" to "Arkansas",
        "CA" to "California", "CO" to "Colorado", "CT" to "Connecticut", "DE" to "Delaware",
        "DC" to "District of Columbia", "FL" to "Florida", "GA" to "Georgia", "HI" to "Hawaii",
        "ID" to "Idaho", "IL" to "Illinois", "IN" to "Indiana", "IA" to "Iowa", "KS" to "Kansas",
        "KY" to "Kentucky", "LA" to "Louisiana", "ME" to "Maine", "MD" to "Maryland",
        "MA" to "Massachusetts", "MI" to "Michigan", "MN" to "Minnesota", "MS" to "Mississippi",
        "MO" to "Missouri", "MT" to "Montana", "NE" to "Nebraska", "NV" to "Nevada",
        "NH" to "New Hampshire", "NJ" to "New Jersey", "NM" to "New Mexico", "NY" to "New York",
        "NC" to "North Carolina", "ND" to "North Dakota", "OH" to "Ohio", "OK" to "Oklahoma",
        "OR" to "Oregon", "PA" to "Pennsylvania", "RI" to "Rhode Island", "SC" to "South Carolina",
        "SD" to "South Dakota", "TN" to "Tennessee", "TX" to "Texas", "UT" to "Utah",
        "VT" to "Vermont", "VA" to "Virginia", "WA" to "Washington", "WV" to "West Virginia",
        "WI" to "Wisconsin", "WY" to "Wyoming", "PR" to "Puerto Rico", "GU" to "Guam",
        "VI" to "Virgin Islands", "AS" to "American Samoa", "MP" to "Northern Mariana Islands"
    )

    fun stateName(postalCode: String?): String? = postalCode?.uppercase(Locale.US)?.let { STATE_NAMES[it] }

    /**
     * The newest week's level for [state], or null if that week has no usable reading for it.
     * Rows from older weeks are ignored even if the newest week lacks the state, so the app never
     * shows a stale week as if it were current.
     */
    fun pick(rows: List<CdcAriRow>, state: String): RespiratoryActivity? {
        val newest = rows.mapNotNull { it.weekEnd?.take(10) }.maxOrNull() ?: return null
        val row = rows.firstOrNull { it.weekEnd?.take(10) == newest && it.geography == state } ?: return null
        val level = row.label?.trim()?.takeIf { it in LEVELS } ?: return null
        return RespiratoryActivity(state = state, level = level, weekEnding = newest)
    }

    /** Position of [level] on CDC's five-step scale, 0 (Very Low) to 4 (Very High); -1 if unknown. */
    fun step(level: String): Int = LEVELS.indexOf(level)

    /**
     * The caption under the Humidity sheet's level meter: "CDC · week ending Dec 5 ·
     * emergency-department visits for colds, flu, RSV and COVID-19".
     */
    fun caption(a: RespiratoryActivity): String {
        val week = runCatching {
            LocalDate.parse(a.weekEnding).format(DateTimeFormatter.ofPattern("MMM d", Locale.US))
        }.getOrDefault(a.weekEnding)
        return "CDC · week ending $week · emergency-department visits for colds, flu, RSV and COVID-19"
    }
}
