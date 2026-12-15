package com.example.weatherly.notifications

import com.example.weatherly.data.model.AlertSeverity
import com.example.weatherly.data.model.DayEntry
import com.example.weatherly.data.model.HourEntry
import com.example.weatherly.data.model.WeatherAlert
import com.example.weatherly.data.model.WeatherData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StatusNotificationTextTest {

    private fun weather(
        chances: List<Int> = List(6) { 0 },
        rain: List<Double> = chances.map { 0.0 },
        uv: List<Int> = List(6) { 0 },
        aqi: Int? = 40,
        gusts: List<Int> = List(6) { 15 },
        gustMax: Int? = 15,
        windUnit: String = "km/h",
        alerts: List<WeatherAlert> = emptyList(),
    ): WeatherData {
        val labels = chances.indices.map { if (it == 0) "Now" else "${it} PM" }
        return WeatherData(
            locationName = "Current location", currentTempC = 3, highTodayC = 10, lowTodayC = 2, realFeelC = -2,
            condition = "Clear sky", currentIcon = 0, isDay = false, humidity = 50,
            windKmh = 10, windGustKmh = gusts.first(), windDir = "SW", windUnit = windUnit, pressureHpa = 1020,
            cloudCoverPct = 0, precipMm = 0.0, precipUnit = "mm", currentRainMm = 0.0, currentSnowfall = 0.0,
            uvIndex = uv.first(), uvLabel = "Low", visibility = 20, visibilityUnit = "km",
            aqi = aqi, aqiLabel = if ((aqi ?: 0) > 150) "Unhealthy" else "Unhealthy (sensitive)",
            sunrise = "7:00 AM", sunset = "4:30 PM", headline = null, comparedToYesterday = null,
            tips = emptyList(), weekMinC = 0, weekMaxC = 12,
            hourly = chances.indices.map { HourEntry(labels[it], 3, 0, isDay = false, precipChance = chances[it]) },
            hourlyUv = uv, hourlyWind = emptyList(), hourlyFeels = emptyList(), hourlyHumidity = emptyList(),
            hourlyVisibility = emptyList(), hourlyPressure = emptyList(), hourlyPrecipProb = chances,
            hourlyAqi = emptyList(),
            daily = listOf(DayEntry(dayLabel = "Today", fullDateLabel = "Saturday, Dec 12", highC = 10, lowC = 2,
                icon = 0, phrase = "Clear", sunrise = null, sunset = null, uvMax = null, precipProbMax = null,
                windMaxKmh = null, precipSumMm = null, windGustMaxKmh = gustMax)),
            hourlyPrecipAmount = rain, hourlySnowfall = chances.map { 0.0 },
            hourlyWindGust = gusts,
            alerts = alerts,
        )
    }

    @Test fun `quiet day shows feels-like and high-low, nothing else`() {
        val t = StatusNotificationText.build(weather())
        assertEquals("3° · Clear sky", t.title)
        assertEquals("Feels like -2° · H:10° L:2°", t.collapsed)
        assertEquals(listOf("Feels like -2° · H:10° L:2°"), t.lines)
    }

    @Test fun `rain on the way leads collapsed, worded like the app's card`() {
        val t = StatusNotificationText.build(weather(
            chances = listOf(10, 20, 60, 80, 50, 20), rain = listOf(0.0, 0.0, 0.5, 1.5, 0.2, 0.0)))
        assertEquals("Rain from about 2 PM, heaviest around 3 PM.", t.collapsed)
        assertEquals("Feels like -2° · H:10° L:2°", t.lines.first())
    }

    @Test fun `an alert outranks rain`() {
        val alert = WeatherAlert(id = "a", event = "Wind Advisory", severity = AlertSeverity.MODERATE,
            headline = "", description = "", instruction = null, areaDesc = null, senderName = null,
            effectiveLabel = null, expiresLabel = "Tomorrow, 6:00 PM", urgency = null, certainty = null)
        val t = StatusNotificationText.build(weather(chances = listOf(10, 60, 70, 10, 0, 0), alerts = listOf(alert)))
        assertEquals("Wind Advisory until Tomorrow, 6:00 PM", t.collapsed)
        assertEquals(3, t.lines.size)
    }

    @Test fun `wind, UV and air quality only when notable, wind in the user's unit`() {
        val t = StatusNotificationText.build(weather(
            gusts = listOf(12, 18, 30, 20, 10, 10), windUnit = "mph", uv = listOf(2, 5, 7, 6, 3, 1), aqi = 151))
        assertTrue(t.lines.toString(), "Windy: gusts up to 30 mph" in t.lines)
        assertTrue(t.lines.toString(), "UV high (7) around 2 PM" in t.lines)
        assertTrue(t.lines.toString(), "Air quality 151 · Unhealthy" in t.lines)
        val calm = StatusNotificationText.build(weather(
            gusts = List(6) { 20 }, windUnit = "mph", uv = listOf(5, 5, 5, 5, 5, 5), aqi = 100))
        assertEquals(1, calm.lines.size)
    }

    @Test fun `nothing more than 3 hours ahead`() {
        // Rain, a strong gust and high UV all 4-5 hours out; today's peak gust (earlier) was strong too.
        val t = StatusNotificationText.build(weather(
            chances = listOf(0, 10, 10, 20, 80, 90), rain = listOf(0.0, 0.0, 0.0, 0.0, 2.0, 3.0),
            gusts = listOf(10, 10, 10, 10, 60, 60), gustMax = 70, uv = listOf(1, 2, 3, 4, 8, 9)))
        assertEquals("Feels like -2° · H:10° L:2°", t.collapsed)
        assertEquals(listOf("Feels like -2° · H:10° L:2°"), t.lines)
    }

    @Test fun `rain within 3 hours is shown`() {
        val t = StatusNotificationText.build(weather(
            chances = listOf(0, 10, 50, 70, 10, 0), rain = listOf(0.0, 0.0, 0.4, 1.0, 0.0, 0.0)))
        assertEquals("Rain from about 2 PM, heaviest around 3 PM.", t.collapsed)
    }

    @Test fun `very strong gusts don't repeat the word gusts`() {
        val t = StatusNotificationText.build(weather(gusts = listOf(20, 46, 30, 20, 10, 10), windUnit = "mph"))
        assertTrue(t.lines.toString(), "Very windy: gusts up to 46 mph" in t.lines)
    }
}
