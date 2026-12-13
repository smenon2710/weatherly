package com.example.weatherly.util

/**
 * Which way air pressure is heading over the next three hours (V3, versionCode 20). Most people
 * can't read "1021 hPa"; what matters is the direction, which is what a barometer's tendency
 * shows.
 *
 * Bands are the UK Met Office marine glossary's, for the change over three hours: "slowly"
 * 0.1–1.5 hPa, plain "rising/falling" 1.6–3.5, "quickly" 3.6–6.0, "very rapidly" over 6.0. Two
 * simplifications: the app's hourly pressures are whole hPa, so "slowly" can't be told apart
 * from steady and both read [STEADY]; and "very rapidly" is folded into the quick bands.
 *
 * One rule for the Pressure card, its sheet and the day insights' "Pressure is falling" line
 * ([isFalling]), so they can never disagree. The readings are surface pressure, which depends on
 * altitude, so the app never compares the number itself with sea-level averages like 1013 hPa.
 */
enum class PressureTrend(val word: String, val advisory: String, val direction: Int) {
    RISING_QUICKLY("Rising quickly", "Often clearing", 1),
    RISING("Rising", "Often settling", 1),
    STEADY("Steady", "Little change", 0),
    FALLING("Falling", "Often unsettled", -1),
    FALLING_QUICKLY("Falling quickly", "Unsettled soon", -1);

    val isFalling: Boolean get() = direction < 0

    companion object {
        /** Hours ahead the tendency is measured over, as in a barometer reading. */
        const val HOURS = 3

        /** From the change in hPa over [HOURS] hours. */
        fun of(change: Int): PressureTrend = when {
            change >= 4 -> RISING_QUICKLY
            change >= 2 -> RISING
            change <= -4 -> FALLING_QUICKLY
            change <= -2 -> FALLING
            else -> STEADY
        }

        /** From hourly pressures starting now; null with fewer than [HOURS] + 1 readings. */
        fun of(hourlyHpa: List<Int>): PressureTrend? =
            if (hourlyHpa.size > HOURS) of(change(hourlyHpa)) else null

        /** hPa change from now to [HOURS] hours ahead (call only when there are enough readings). */
        fun change(hourlyHpa: List<Int>): Int = hourlyHpa[HOURS] - hourlyHpa[0]

        /**
         * The Pressure sheet's opening: the direction, the 3-hour change, and what it usually
         * means for the weather — "usually"/"often", never a promise.
         */
        fun sentence(hourlyHpa: List<Int>): String? {
            val trend = of(hourlyHpa) ?: return null
            val d = change(hourlyHpa)
            val amount = "${kotlin.math.abs(d)} hPa over the next $HOURS hours"
            return when (trend) {
                STEADY -> "Pressure is steady, changing little over the next $HOURS hours. Steady pressure usually means the weather stays much as it is."
                RISING -> "Pressure is rising — up $amount. Rising pressure often brings drier, more settled weather."
                RISING_QUICKLY -> "Pressure is rising quickly — up $amount. A rise this fast often follows a passing storm, with clearing skies but gusty wind."
                FALLING -> "Pressure is falling — down $amount. Falling pressure often comes before cloud, rain or wind."
                FALLING_QUICKLY -> "Pressure is falling quickly — down $amount. A fall this fast often means wind and rain are on the way."
            }
        }
    }
}
