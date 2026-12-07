package com.example.weatherly.data.repository

import com.example.weatherly.data.model.AlertSeverity
import com.example.weatherly.data.model.DayEntry
import com.example.weatherly.data.model.HourEntry
import com.example.weatherly.data.model.UnitSystem
import com.example.weatherly.data.model.WeatherAlert
import com.example.weatherly.data.model.WeatherData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The chat's system prompt and WEATHER DATA block. Each check here comes from a wrong answer
 * on-device Gemini Nano gave before the block was made explicit (spike on a Pixel 9 Pro,
 * 2026-12-06): today picked as the warmest day over a warmer tomorrow, tonight's rain chance read
 * as "tomorrow afternoon", today's humidity applied to Wednesday, and a Wind Advisory called a
 * "Winter Weather Advisory" because the prompt's own example named one.
 */
class ChatPromptTest {

    private fun day(label: String, full: String, low: Int, high: Int, pop: Int, wind: Int? = null, gust: Int? = null) =
        DayEntry(
            dayLabel = label, fullDateLabel = full, highC = high, lowC = low, icon = 3,
            phrase = "Overcast", sunrise = null, sunset = null, uvMax = null, precipProbMax = pop,
            windMaxKmh = wind, precipSumMm = null, windGustMaxKmh = gust
        )

    private fun hour(label: String, temp: Int, pop: Int) = HourEntry(label, temp, 3, isDay = false, precipChance = pop)

    private val week = listOf(
        day("Today", "Today", low = 40, high = 54, pop = 81, wind = 15, gust = 37),
        day("Mon", "Monday, Dec 7", low = 36, high = 64, pop = 100, wind = 23, gust = 45),
        day("Tue", "Tuesday, Dec 8", low = 33, high = 44, pop = 0),
        day("Wed", "Wednesday, Dec 9", low = 38, high = 50, pop = 5)
    )

    private val windAdvisory = WeatherAlert(
        id = "a1", event = "Wind Advisory", severity = AlertSeverity.MODERATE,
        headline = "Wind Advisory until 5 PM Monday", description = "", instruction = null,
        areaDesc = null, senderName = null, effectiveLabel = "Tomorrow, 9:00 AM",
        expiresLabel = "Tomorrow, 5:00 PM", urgency = null, certainty = null
    )

    private fun weather(daily: List<DayEntry> = week, alerts: List<WeatherAlert> = emptyList()) = WeatherData(
        locationName = "Test City",
        currentTempC = 52, highTodayC = 54, lowTodayC = 40,
        realFeelC = 46, condition = "Slight rain", currentIcon = 61,
        isDay = false, humidity = 90,
        windKmh = 15, windGustKmh = 35, windDir = "SE", windUnit = "mph",
        pressureHpa = 1005, cloudCoverPct = 100,
        precipMm = 0.0, precipUnit = "in",
        uvIndex = 0, uvLabel = "Low",
        visibility = 9, visibilityUnit = "mi",
        aqi = null, aqiLabel = null,
        sunrise = "7:07 AM", sunset = "4:31 PM",
        headline = null, comparedToYesterday = null,
        tips = emptyList(), weekMinC = 33, weekMaxC = 64,
        hourly = listOf(hour("Now", 52, 30), hour("11 PM", 53, 81), hour("12 AM", 54, 100), hour("1 AM", 56, 100)),
        hourlyUv = emptyList(), hourlyWind = emptyList(), hourlyFeels = emptyList(),
        hourlyHumidity = emptyList(), hourlyVisibility = emptyList(),
        hourlyPressure = emptyList(), hourlyPrecipProb = emptyList(),
        hourlyAqi = emptyList(),
        daily = daily, alerts = alerts,
        hourlyPrecipAmount = emptyList(), hourlySnowfall = emptyList()
    )

    private fun prompt(w: WeatherData = weather()) = ChatRepository().systemPrompt(w, UnitSystem.IMPERIAL)

    @Test fun `week at a glance names the warmest, coldest, wettest and driest day`() {
        val p = prompt()
        assertTrue(p, "WEEK AT A GLANCE: warmest Tomorrow (Monday, Dec 7) (high 64°F); " +
            "coldest Tuesday, Dec 8 (low 33°F); wettest Tomorrow (Monday, Dec 7) (100% precip); " +
            "driest Tuesday, Dec 8 (0% precip)" in p)
    }

    @Test fun `days are named in full, never a bare weekday abbreviation`() {
        val p = prompt()
        assertTrue(p, "- Today: high 54°F, low 40°F, Overcast, 81% precip, wind up to 15 mph, gusts up to 37 mph" in p)
        assertTrue(p, "- Tomorrow (Monday, Dec 7): high 64°F" in p)
        assertTrue(p, "- Wednesday, Dec 9: high 50°F, low 38°F" in p)
        assertFalse(p, "- Mon " in p)
    }

    @Test fun `hours after midnight are marked as tomorrow`() {
        val p = prompt()
        assertTrue(p, "Next hours: today Now 52°F 30% precip; today 11 PM 53°F 81% precip; " +
            "tomorrow 12 AM 54°F 100% precip; tomorrow 1 AM 56°F 100% precip" in p)
    }

    @Test fun `current readings are labelled as right now`() {
        val p = prompt()
        assertTrue(p, "Right now: 52°F, Slight rain, feels like 46°F (night)" in p)
        assertTrue(p, "Right now: humidity 90%" in p)
    }

    @Test fun `an advisory shows when it starts as well as when it ends`() {
        val p = prompt(weather(alerts = listOf(windAdvisory)))
        assertTrue(p, "- Wind Advisory (MODERATE): Wind Advisory until 5 PM Monday — from Tomorrow, 9:00 AM until Tomorrow, 5:00 PM" in p)
    }

    @Test fun `the rules don't name an advisory type the model could copy`() {
        val p = prompt()
        assertFalse(p, "Winter Weather Advisory" in p.substringBefore("WEATHER DATA:"))
        assertTrue(p, "using its exact" in p)
    }

    @Test fun `no week summary with only one day of data`() {
        assertFalse(prompt(weather(daily = week.take(1))).substringAfter("WEATHER DATA:").contains("WEEK AT A GLANCE"))
    }

    @Test fun `precipitation is grouped by part of the day with each part's peak`() {
        val hours = listOf(
            hour("Now", 52, 30), hour("10 PM", 53, 60), hour("11 PM", 53, 81),
            hour("12 AM", 54, 100), hour("5 AM", 54, 40), hour("6 AM", 55, 20), hour("7 AM", 56, 0)
        )
        assertEquals(
            listOf(
                "this evening (now–11 PM): likely (peak 81% at 11 PM)",
                "overnight (12 AM–5 AM): likely (peak 100% at 12 AM)",
                "tomorrow morning (6 AM–7 AM): possible (peak 20% at 6 AM)"
            ),
            precipByPartOfDay(hours)
        )
    }

    @Test fun `the prompt carries the part-of-day line and the rule to use it`() {
        val p = prompt()
        assertTrue(p, "PRECIP BY PART OF DAY (use these words; the chance is the highest hour in each part): " +
            "this evening (now–11 PM): likely (peak 81% at 11 PM); overnight (12 AM–1 AM): likely (peak 100% at 12 AM)" in p)
        assertTrue(p, "never" in p && "the current hour's figure" in p && "A part marked dry has no rain or snow expected." in p)
    }

    @Test fun `a dry part of the day says 0 percent`() {
        assertEquals(listOf("this afternoon (now–2 PM): dry (0%)"), precipByPartOfDay(listOf(hour("Now", 50, 0), hour("2 PM", 51, 0))))
    }

    @Test fun `after midnight the day ahead is marked later today`() {
        val hours = listOf(hour("Now", 54, 100), hour("1 AM", 54, 90), hour("6 AM", 50, 30), hour("12 PM", 48, 10))
        assertEquals(
            listOf(
                "the rest of the night (now–1 AM): likely (peak 100% at now)",
                "this morning (later today) (6 AM): possible (peak 30% at 6 AM)",
                "this afternoon (later today) (12 PM): unlikely (peak 10% at 12 PM)"
            ),
            precipByPartOfDay(hours)
        )
    }
}
