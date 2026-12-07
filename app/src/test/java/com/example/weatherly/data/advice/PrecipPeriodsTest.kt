package com.example.weatherly.data.advice

import com.example.weatherly.data.model.DayEntry
import com.example.weatherly.data.model.HourEntry
import com.example.weatherly.data.model.WeatherData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** C1c: rain questions about a part of the day get an answer worked out from the hours. */
class PrecipPeriodsTest {

    private fun h(label: String, pop: Int) = HourEntry(label, 50, 61, isDay = false, precipChance = pop)

    // 12:30 AM on a night that's wet until early morning and dry from noon (the real
    // Franklin Township forecast on 2026-12-07).
    private val afterMidnight = listOf(
        h("Now", 99), h("1 AM", 88), h("2 AM", 100), h("5 AM", 38), h("6 AM", 30), h("9 AM", 16),
        h("12 PM", 0), h("4 PM", 0), h("5 PM", 0), h("11 PM", 0)
    )
    // 8 PM: rain this evening, a dry night, a showery morning.
    private val evening = listOf(
        h("Now", 10), h("9 PM", 60), h("11 PM", 20), h("12 AM", 5), h("3 AM", 0), h("6 AM", 40), h("8 AM", 35)
    )

    private fun weather(hours: List<HourEntry>, snow: List<Double> = emptyList()) = WeatherData(
        locationName = "Test City",
        currentTempC = 50, highTodayC = 55, lowTodayC = 40,
        realFeelC = 48, condition = "Slight rain", currentIcon = 61,
        isDay = false, humidity = 90,
        windKmh = 10, windGustKmh = 20, windDir = "W", windUnit = "mph",
        pressureHpa = 1005, cloudCoverPct = 100,
        precipMm = 0.0, precipUnit = "in",
        uvIndex = 0, uvLabel = "Low",
        visibility = 9, visibilityUnit = "mi",
        aqi = null, aqiLabel = null,
        sunrise = "7:07 AM", sunset = "4:31 PM",
        headline = null, comparedToYesterday = null,
        tips = emptyList(), weekMinC = 33, weekMaxC = 64,
        hourly = hours,
        hourlyUv = emptyList(), hourlyWind = emptyList(), hourlyFeels = emptyList(),
        hourlyHumidity = emptyList(), hourlyVisibility = emptyList(),
        hourlyPressure = emptyList(), hourlyPrecipProb = emptyList(),
        hourlyAqi = emptyList(),
        daily = listOf(DayEntry("Today", "Today", 55, 40, 61, null, null, null, null, 100, null, null)),
        hourlySnowfall = snow
    )

    @Test fun `after midnight, this evening is the coming evening and dry`() {
        assertEquals(
            "This evening (5 PM–11 PM) looks dry — no rain expected.",
            PrecipPeriods.answer("Will it rain this evening?", weather(afterMidnight))
        )
        assertEquals(
            "This evening (5 PM–11 PM) looks dry — no rain expected.",
            PrecipPeriods.answer("Do I need an umbrella for dinner out this evening?", weather(afterMidnight))
        )
    }

    @Test fun `after midnight, tonight is the rest of the night`() {
        assertEquals(
            "The rest of the night (now–5 AM), rain is likely — up to 100% around 2 AM. Take an umbrella.",
            PrecipPeriods.answer("will it rain tonight", weather(afterMidnight))
        )
    }

    @Test fun `in the evening, tonight covers the evening and overnight`() {
        assertEquals(
            "This evening and overnight (now–3 AM), rain is likely — up to 60% around 9 PM. Take an umbrella.",
            PrecipPeriods.answer("Umbrella tonight?", weather(evening))
        )
        assertEquals(
            "Tomorrow morning (6 AM–8 AM), rain is possible — up to 40% around 6 AM. A small umbrella wouldn't hurt.",
            PrecipPeriods.answer("Will it rain tomorrow morning?", weather(evening))
        )
    }

    @Test fun `snow is called snow`() {
        val snow = List(evening.size) { if (it == 1) 1.2 else 0.0 }
        assertEquals(
            "This evening (now–11 PM), snow is likely — up to 60% around 9 PM. Plan for slick roads and paths.",
            PrecipPeriods.answer("Will it snow this evening?", weather(evening, snow))
        )
    }

    @Test fun `left to the AI when unclear or not about rain in one part of the day`() {
        val w = weather(afterMidnight)
        assertNull(PrecipPeriods.answer("Will it rain tomorrow morning?", w)) // which morning?
        assertNull(PrecipPeriods.answer("Will it rain this morning or this evening?", w))
        assertNull(PrecipPeriods.answer("How cold will it be this evening?", w))
        assertNull(PrecipPeriods.answer("Will it rain on Saturday evening?", w))
        assertNull(PrecipPeriods.answer("Will it rain?", w))
        assertNull(PrecipPeriods.answer("Will it rain this afternoon?", weather(evening))) // already past
    }

    @Test fun `parts of the day and their peaks`() {
        val p = PrecipPeriods.of(evening)
        assertEquals(listOf("this evening", "overnight", "tomorrow morning"), p.map { it.name })
        assertEquals(listOf(60, 5, 40), p.map { it.peak })
    }

    @Test fun `asked parts of the day`() {
        fun h(label: String) = HourEntry(label, 50, 3, false, 0)
        val evening = PrecipPeriods.of(listOf(h("Now"), h("11 PM"), h("12 AM"), h("6 AM"), h("1 PM")))
        // 0 this evening, 1 overnight, 2 tomorrow morning, 3 tomorrow afternoon
        org.junit.Assert.assertEquals(listOf(0, 1), PrecipPeriods.askedParts("windy tonight?", evening))
        org.junit.Assert.assertEquals(listOf(1), PrecipPeriods.askedParts("How cold overnight?", evening))
        org.junit.Assert.assertEquals(listOf(3), PrecipPeriods.askedParts("tomorrow afternoon drive?", evening))
        org.junit.Assert.assertEquals(emptyList<Int>(), PrecipPeriods.askedParts("this morning?", evening)) // already over
        val night = PrecipPeriods.of(listOf(h("Now"), h("2 AM"), h("7 AM")))
        org.junit.Assert.assertEquals(listOf(0), PrecipPeriods.askedParts("cold tonight?", night))
        org.junit.Assert.assertEquals(emptyList<Int>(), PrecipPeriods.askedParts("tomorrow morning?", night))
    }
}
