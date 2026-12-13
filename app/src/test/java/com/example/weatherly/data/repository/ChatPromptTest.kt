package com.example.weatherly.data.repository

import com.example.weatherly.data.model.AlertSeverity
import com.example.weatherly.data.model.DayEntry
import com.example.weatherly.data.model.HourEntry
import com.example.weatherly.data.model.RespiratoryActivity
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
            "driest Tuesday, Dec 8 (0% precip); best for outdoor plans (lowest precip, then lightest wind) Tuesday, Dec 8" in p)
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

    private val datedWeek = listOf(
        day("Today", "Today", low = 37, high = 66, pop = 5),
        day("Tue", "Tuesday, Dec 8", low = 33, high = 46, pop = 0),
        day("Wed", "Wednesday, Dec 9", low = 37, high = 49, pop = 0),
        day("Thu", "Thursday, Dec 10", low = 41, high = 49, pop = 28, wind = 9, gust = 13)
    ).mapIndexed { i, d -> d.copy(date = "2026-12-%02d".format(7 + i)) }

    @Test fun `a question naming a date ends the prompt with that day's line`() {
        val p = ChatRepository().systemPrompt(weather(daily = datedWeek), UnitSystem.IMPERIAL, "will the weather be good on Dec 10")
        assertTrue(p, p.endsWith(
            "THE QUESTION IS ABOUT Thursday, Dec 10 (3 days from today, not today) — answer from this line and call the day \"Thursday, Dec 10\":\n" +
                "- Thursday, Dec 10: high 49°F, low 41°F, Overcast, 28% precip, wind up to 9 mph, gusts up to 13 mph"
        ))
    }

    @Test fun `a date past the forecast is called out instead`() {
        val p = ChatRepository().systemPrompt(weather(daily = datedWeek), UnitSystem.IMPERIAL, "and Dec 20?")
        assertTrue(p, p.endsWith("The question also names dec 20, which this forecast doesn't cover (it runs from Today to " +
            "Thursday, Dec 10). Say there's no forecast for that day yet; never answer it with another day's numbers."))
    }

    @Test fun `no day named, no extra note`() {
        val p = ChatRepository().systemPrompt(weather(daily = datedWeek), UnitSystem.IMPERIAL, "Can I dry laundry outside?")
        assertFalse(p, "THE QUESTION IS ABOUT" in p)
    }

    @Test fun `temperature and wind are summarised by part of the day`() {
        val hours = listOf(
            HourEntry("Now", 52, 3, false, 30, feelsLikeC = 48, windSpeed = 10, windGust = 20),
            HourEntry("11 PM", 50, 3, false, 81, feelsLikeC = 45, windSpeed = 14, windGust = 31),
            HourEntry("12 AM", 33, 3, false, 100, feelsLikeC = 27, windSpeed = 12, windGust = 25),
            HourEntry("1 AM", 31, 3, false, 100, feelsLikeC = 24, windSpeed = 9, windGust = 18)
        )
        assertEquals(
            listOf(
                "this evening (now–11 PM): chilly, 50–52°F, feels as low as 45°F, wind up to 14 mph, gusts up to 31 mph",
                "overnight (12 AM–1 AM): freezing, 31–33°F, feels as low as 24°F, wind up to 12 mph, gusts up to 25 mph"
            ),
            tempWindByPartOfDay(hours, UnitSystem.IMPERIAL)
        )
        val p = prompt()
        assertTrue(p, "TEMPERATURE AND WIND BY PART OF DAY (\"tonight\" = this evening plus overnight): this evening" in p)
        assertTrue(p, "never take them from another day's line" in p)
    }

    @Test fun `celsius readings get the same words`() {
        val hours = listOf(HourEntry("Now", 30, 1, true, 0, feelsLikeC = 33), HourEntry("1 PM", 31, 1, true, 0, feelsLikeC = 34))
        assertTrue(tempWindByPartOfDay(hours, UnitSystem.METRIC).single().contains(": hot, 30–31°C"))
    }

    @Test fun `best outdoor day breaks a rain tie on wind`() {
        val days = listOf(
            day("Today", "Today", low = 37, high = 66, pop = 0, wind = 23, gust = 43),
            day("Tue", "Tuesday, Dec 8", low = 33, high = 46, pop = 0, wind = 10, gust = 18),
            day("Wed", "Wednesday, Dec 9", low = 37, high = 49, pop = 0, wind = 11, gust = 20)
        )
        assertTrue(prompt(weather(daily = days)).contains("best for outdoor plans (lowest precip, then lightest wind) Tomorrow (Tuesday, Dec 8)"))
    }

    @Test fun `the chat covers the rest of tomorrow, not just the next 24 hours`() {
        // Window from 11 AM today to 10 AM tomorrow; tomorrow's own breakdown carries the afternoon.
        val window = listOf(HourEntry("Now", 60, 3, true, 0), HourEntry("11 PM", 40, 3, false, 0),
            HourEntry("12 AM", 38, 3, false, 0), HourEntry("10 AM", 41, 3, true, 0))
        val tomorrow = listOf(HourEntry("12 AM", 38, 3, false, 0), HourEntry("10 AM", 41, 3, true, 0),
            HourEntry("2 PM", 46, 3, true, 60, windSpeed = 10, windGust = 18, snowfall = 0.0))
        val w = weather().copy(
            hourly = window,
            daily = listOf(week[0], week[1].copy(dayHourly = tomorrow))
        )
        val hours = com.example.weatherly.data.advice.PrecipPeriods.chatHours(w)
        assertEquals(listOf("Now", "11 PM", "12 AM", "10 AM", "2 PM"), hours.map { it.hourLabel })
        val p = prompt(w)
        assertTrue(p, "tomorrow afternoon (2 PM): likely (peak 60% at 2 PM)" in p)
        assertTrue(p, "tomorrow afternoon (2 PM): chilly, 46°F, wind up to 10 mph, gusts up to 18 mph" in p)
    }

    private val evening = weather().copy(
        hourly = listOf(
            HourEntry("Now", 43, 3, false, 0, feelsLikeC = 30, windSpeed = 15, windGust = 30),
            HourEntry("11 PM", 38, 3, false, 0, feelsLikeC = 31, windSpeed = 12, windGust = 25),
            HourEntry("12 AM", 37, 3, false, 0, feelsLikeC = 28, windSpeed = 7, windGust = 13),
            HourEntry("5 AM", 34, 3, false, 0, feelsLikeC = 27, windSpeed = 6, windGust = 12)
        ),
        daily = week.take(1)
    )

    @Test fun `a question naming a part of the day ends the prompt with that part`() {
        val p = ChatRepository().systemPrompt(evening, UnitSystem.IMPERIAL, "How cold will it get overnight?")
        assertTrue(p, p.endsWith("THE QUESTION IS ABOUT THIS PART OF THE DAY — answer from it, not from any other part:\n" +
            "- overnight (12 AM–5 AM): freezing, 34–37°F, feels as low as 27°F, wind up to 7 mph, gusts up to 13 mph; precip dry (0%)"))
    }

    @Test fun `tonight means this evening and overnight`() {
        val p = ChatRepository().systemPrompt(evening, UnitSystem.IMPERIAL, "How windy will it be tonight?")
        assertTrue(p, "THESE PARTS OF THE DAY" in p)
        assertTrue(p, "- this evening (now–11 PM): freezing" in p && "- overnight (12 AM–5 AM): freezing" in p)
    }

    @Test
    fun daylightTrendMatchesTheDaylightSheet() {
        val days = listOf(
            day("Today", "Today", 40, 54, 0).copy(sunrise = "7:07 AM", sunset = "4:31 PM"),
            day("Mon", "Monday, Dec 7", 36, 64, 0).copy(sunrise = "7:08 AM", sunset = "4:31 PM"),
            day("Sun", "Sunday, Dec 13", 36, 50, 0).copy(sunrise = "7:12 AM", sunset = "4:31 PM")
        )
        val prompt = ChatRepository().systemPrompt(weather(days), UnitSystem.IMPERIAL)
        assertTrue(prompt, prompt.contains(
            "DAYLIGHT: today sunrise 7:07 AM, sunset 4:31 PM (9h 24m of daylight). " +
                com.example.weatherly.util.daylightTrend(days)
        ))
        assertTrue(prompt.contains("Days are getting shorter"))
        assertTrue(prompt.contains("Sunday, Dec 13: high 50°F, low 36°F"))
        assertTrue(prompt.contains("sunrise 7:12 AM, sunset 4:31 PM (9h 19m of daylight)"))
        assertTrue(prompt.contains("never work the trend out yourself"))
    }

    // ── versionCode 20 data: the chat gets the same facts as the new cards (H1, V2, V3, V5, V6) ──

    @Test fun `illness activity gives CDC's level, state and week, framed as statewide and past`() {
        val p = prompt(weather().copy(respiratory = RespiratoryActivity("New Jersey", "Moderate", "2026-12-05")))
        assertTrue(p, "ILLNESS ACTIVITY (CDC, week ending Dec 5): Moderate in New Jersey." in p)
        assertTrue(p, "not a forecast, and not anyone's personal risk" in p)
    }

    @Test fun `without CDC data the prompt says so, leaving nothing to invent`() {
        val p = prompt()
        assertTrue(p, "ILLNESS ACTIVITY: no CDC data for this place" in p)
        assertTrue(p, "POLLEN AND ALLERGIES: this app has no pollen or allergy data." in p)
    }

    @Test fun `air moisture matches the Humidity sheet and mentions flu only when very dry`() {
        // 34 °F at 50% → about 2.0 g/kg, very dry.
        val dry = ChatRepository().healthAndAirLines(weather().copy(currentTempC = 34, humidity = 50, pressureHpa = 1013))
            .first { it.startsWith("AIR MOISTURE") }
        assertTrue(dry, dry.startsWith("AIR MOISTURE (the Humidity sheet): 2.0 g of water per kg of air — very dry."))
        assertTrue(dry, "flu" in dry && "doesn't make anyone ill" in dry)
        // 52 °F at 90% → about 7.5 g/kg, moderate: no flu sentence.
        val moist = ChatRepository().healthAndAirLines(weather()).first { it.startsWith("AIR MOISTURE") }
        assertTrue(moist, moist.endsWith("— moderate."))
    }

    @Test fun `pressure trend and UV peak are the cards' own sentences`() {
        val w = weather().copy(
            hourlyPressure = listOf(1012, 1010, 1009, 1008),
            hourlyUv = listOf(0, 0, 2, 4),
            hourly = listOf(hour("Now", 52, 0), hour("12 AM", 50, 0), hour("11 AM", 54, 0), hour("12 PM", 55, 0)),
        )
        val p = prompt(w)
        assertTrue(p, "PRESSURE TREND: Pressure is falling quickly — down 4 hPa over the next 3 hours." in p)
        assertTrue(p, "UV PEAK (next 4 hours): Peak 4 around 12 PM tomorrow." in p)
    }

    @Test fun `the rules keep health answers to the data`() {
        val p = prompt()
        assertTrue(p, "Never estimate anyone's chance of getting\n            ill".replace("\n            ", "\n") in p ||
            "Never estimate anyone's chance of getting" in p)
        assertTrue(p, "the app has no pollen data" in p)
        assertTrue(p, "Don't claim pressure changes cause" in p)
        assertTrue(p, "don't\nextend it to colds, RSV or COVID-19" in p || "extend it to colds, RSV or COVID-19" in p)
    }

    @Test fun `poor visibility reaches the chat with its cause`() {
        val p = prompt(weather().copy(visibility = 0, visibilityUnit = "mi", visibilityMeters = 400.0, currentIcon = 45))
        assertTrue(p, "visibility down to 0.2 mi (fog)" in p)
    }
}
