package com.example.weatherly.data.advice

import com.example.weatherly.data.model.HourEntry
import com.example.weatherly.data.model.WeatherData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PrecipOutlookTest {

    /** Hours "Now", 1 PM … with the given chances, codes, rain and snow amounts. */
    private fun weather(
        chances: List<Int>,
        rain: List<Double> = chances.map { 0.0 },
        snow: List<Double> = chances.map { 0.0 },
        codes: List<Int> = chances.map { 3 },
        labels: List<String>? = null,
        currentCode: Int = 3,
        currentRain: Double? = 0.0,
        currentSnow: Double? = 0.0,
        precipUnit: String = "mm",
        snowUnit: String = "cm"
    ): WeatherData {
        val names = labels ?: chances.indices.map { if (it == 0) "Now" else "${it} PM" }
        val hourly = chances.indices.map { HourEntry(names[it], 5, codes[it], isDay = true, precipChance = chances[it]) }
        return WeatherData(
            locationName = "Test", currentTempC = 5, highTodayC = 8, lowTodayC = 2, realFeelC = 3,
            condition = "Overcast", currentIcon = currentCode, isDay = true, humidity = 80,
            windKmh = 10, windGustKmh = 15, windDir = "N", windUnit = "km/h", pressureHpa = 1010,
            cloudCoverPct = 100, precipMm = 0.0, precipUnit = precipUnit,
            currentRainMm = currentRain, currentSnowfall = currentSnow, snowUnit = snowUnit,
            uvIndex = 0, uvLabel = "Low", visibility = 10, visibilityUnit = "km", aqi = null, aqiLabel = null,
            sunrise = "7:00 AM", sunset = "4:30 PM", headline = null, comparedToYesterday = null,
            tips = emptyList(), weekMinC = 0, weekMaxC = 10, hourly = hourly,
            hourlyUv = emptyList(), hourlyWind = emptyList(), hourlyFeels = emptyList(),
            hourlyHumidity = emptyList(), hourlyVisibility = emptyList(), hourlyPressure = emptyList(),
            hourlyPrecipProb = chances, hourlyAqi = emptyList(), daily = emptyList(),
            hourlyPrecipAmount = rain, hourlySnowfall = snow
        )
    }

    @Test fun `no card on a dry day or when no hour reaches 40 percent`() {
        assertNull(PrecipOutlook.of(weather(listOf(0, 0, 5, 10))))
        assertNull(PrecipOutlook.of(weather(listOf(10, 20, 39, 30))))
    }

    @Test fun `rain later says when it starts, when it's heaviest and how much`() {
        val o = PrecipOutlook.of(weather(
            chances = listOf(10, 20, 45, 70, 80, 50),
            rain = listOf(0.0, 0.0, 0.3, 1.2, 2.5, 0.2)
        ))!!
        assertEquals("rain", o.kind)
        assertEquals("Rain from about 2 PM, heaviest around 4 PM.", o.headline)
        assertEquals("4.2 mm", o.value)
        assertTrue(o.description, "About 4.2 mm of rain is expected over the next 6 hours." in o.description)
        assertTrue(o.description, "peaks at 80% around 4 PM" in o.description)
        assertEquals(1f, o.bars[4])
        assertEquals(false, o.barsAreChance)
    }

    @Test fun `snow is decided by the snowfall amounts, in the snow unit`() {
        val o = PrecipOutlook.of(weather(
            chances = listOf(30, 60, 70),
            snow = listOf(0.0, 0.7, 1.4),
            codes = listOf(3, 71, 73)
        ))!!
        assertEquals("snow", o.kind)
        assertTrue(o.isSnow)
        assertEquals("2.1 cm", o.value)
        assertEquals(listOf(false, true, true), o.snowHours)
    }

    @Test fun `hours after midnight are named as tomorrow`() {
        val o = PrecipOutlook.of(weather(
            chances = listOf(5, 10, 20, 60, 70),
            rain = listOf(0.0, 0.0, 0.0, 0.5, 1.0),
            labels = listOf("Now", "11 PM", "12 AM", "1 AM", "2 AM")
        ))!!
        assertEquals("Rain from about 1 AM tomorrow, heaviest around 2 AM tomorrow.", o.headline)
    }

    @Test fun `raining now says when it eases, even below 40 percent ahead`() {
        val o = PrecipOutlook.of(weather(
            chances = listOf(35, 30, 20, 10),
            rain = listOf(0.4, 0.2, 0.0, 0.0),
            codes = listOf(61, 61, 3, 3),
            currentCode = 61, currentRain = 0.5
        ))!!
        assertEquals("Raining now, easing around 2 PM.", o.headline)
    }

    @Test fun `a likely chance with nothing measurable shows light and draws the chance`() {
        val o = PrecipOutlook.of(weather(chances = listOf(10, 50, 40)))!!
        assertEquals("Light", o.value)
        assertTrue(o.barsAreChance)
        assertTrue(o.description, "Little is expected to build up." in o.description)
    }

    // ── The chart's real scale (one-chart precipitation sheet) ──────────────────

    @Test fun `bars are on a real scale, so a drizzle stays short`() {
        val o = PrecipOutlook.of(weather(
            chances = listOf(50, 60, 60),
            rain = listOf(0.1, 0.3, 0.2)
        ))!!
        assertEquals("mm", o.scaleUnit)
        // Never below light rain's limit, so 0.3 mm doesn't fill the chart.
        assertEquals(2.5, o.scaleTop, 1e-9)
        assertEquals(0.3f / 2.5f, o.bars[1], 1e-6f)
        assertEquals(emptyList<Double>(), o.bandLines)
        assertEquals("0.3 mm/h", o.peakRate)
    }

    @Test fun `heavier rain rounds the scale up and shows the AMS lines inside it`() {
        val o = PrecipOutlook.of(weather(
            chances = listOf(60, 80, 90),
            rain = listOf(1.0, 6.0, 3.0)
        ))!!
        assertEquals(10.0, o.scaleTop, 1e-9)
        assertEquals(listOf(2.5, 7.6), o.bandLines)
        assertEquals(0.6f, o.bars[1], 1e-6f)
        assertEquals(listOf(60, 80, 90), o.chances)
        assertEquals(listOf("Now", "1 PM", "2 PM"), o.labels)
    }

    @Test fun `inches use the AMS inch limits`() {
        val o = PrecipOutlook.of(weather(
            chances = listOf(60, 80),
            rain = listOf(0.05, 0.25),
            precipUnit = "in", snowUnit = "in"
        ))!!
        assertEquals("in", o.scaleUnit)
        assertEquals(0.3, o.scaleTop, 1e-9)
        assertEquals(listOf(0.1), o.bandLines)
        assertEquals("moderate", PrecipOutlook.rainIntensity(0.25, "in"))
    }

    @Test fun `rain intensity follows the AMS limits`() {
        assertEquals("light", PrecipOutlook.rainIntensity(2.5, "mm"))
        assertEquals("moderate", PrecipOutlook.rainIntensity(2.6, "mm"))
        assertEquals("moderate", PrecipOutlook.rainIntensity(7.6, "mm"))
        assertEquals("heavy", PrecipOutlook.rainIntensity(7.7, "mm"))
    }

    @Test fun `snow alone is on a snow scale with no rain bands`() {
        val o = PrecipOutlook.of(weather(
            chances = listOf(60, 70),
            snow = listOf(0.4, 1.4),
            codes = listOf(71, 73)
        ))!!
        assertEquals("cm", o.scaleUnit)
        assertEquals(2.0, o.scaleTop, 1e-9)
        assertEquals(emptyList<Double>(), o.bandLines)
        assertEquals("1.4 cm/h", o.peakRate)
        assertEquals(false, o.snowAsWater)
    }

    @Test fun `rain and snow share one scale, snow as melted water`() {
        val o = PrecipOutlook.of(weather(
            chances = listOf(60, 70),
            rain = listOf(1.0, 0.0),
            snow = listOf(0.0, 7.0)
        ))!!
        assertEquals("mm", o.scaleUnit)
        assertTrue(o.snowAsWater)
        // 7 cm of snow = 10 mm of water (Open-Meteo).
        assertEquals(10.0, o.scaleTop, 1e-9)
        assertEquals(1f, o.bars[1], 1e-6f)
        assertNull(o.peakRate)
        assertEquals(emptyList<Double>(), o.bandLines)
    }

    @Test fun `nothing measurable draws the chance out of 100 percent`() {
        val o = PrecipOutlook.of(weather(chances = listOf(10, 50, 40)))!!
        assertEquals("%", o.scaleUnit)
        assertEquals(100.0, o.scaleTop, 1e-9)
        assertEquals(0.5f, o.bars[1], 1e-6f)
        assertNull(o.peakRate)
    }

    @Test fun `the caption explains the scale in words`() {
        val drizzle = PrecipOutlook.of(weather(chances = listOf(50, 60), rain = listOf(0.1, 0.3)))!!
        assertEquals(
            "Wettest hour: 0.3 mm/h, light rain. Light rain is up to 2.5 mm an hour. " +
                "Percentages are the chance of rain or snow in that hour.",
            PrecipOutlook.chartCaption(drizzle)
        )
        val heavy = PrecipOutlook.of(weather(chances = listOf(60, 90), rain = listOf(1.0, 7.6)))!!
        val text = PrecipOutlook.chartCaption(heavy)
        assertTrue(text, "Wettest hour: 7.6 mm/h, moderate rain." in text)
        assertTrue(text, "moderate (2.5 mm) and heavy (7.6 mm) rain start" in text)

        val chance = PrecipOutlook.of(weather(chances = listOf(10, 50)))!!
        assertTrue(PrecipOutlook.chartCaption(chance).startsWith("Too little is forecast to measure"))

        val snow = PrecipOutlook.of(weather(chances = listOf(60, 70), snow = listOf(0.4, 1.4), codes = listOf(71, 73)))!!
        assertTrue(PrecipOutlook.chartCaption(snow).startsWith("Heaviest hour: 1.4 cm/h of snow."))
    }

    @Test fun `the chance row includes the peak chance and the wettest hour`() {
        // 24 hours; wettest hour 13, peak chance at hour 20.
        val chances = List(24) { if (it == 20) 70 else 30 }.toMutableList().also { it[0] = 59 }
        val rain = List(24) { if (it == 13) 3.2 else 0.0 }
        val o = PrecipOutlook.of(weather(chances = chances, rain = rain))!!
        val hours = PrecipOutlook.chanceLabelHours(o)
        assertTrue(hours.toString(), 13 in hours && 20 in hours && 0 in hours)
        // Regular hours next to them (12, 15, 18, 21) are dropped.
        assertTrue(hours.toString(), listOf(12, 15, 18, 21).none { it in hours })
        assertEquals(listOf(0, 3, 6, 9, 13, 20), hours)
    }
}
