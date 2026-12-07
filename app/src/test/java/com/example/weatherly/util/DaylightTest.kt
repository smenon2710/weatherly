package com.example.weatherly.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import com.example.weatherly.data.model.DayEntry

class DaylightTest {
    private val rise = 7f + 7 / 60f   // 7:07 AM
    private val set = 16f + 31 / 60f  // 4:31 PM

    @Test fun daytimeCountsDownToSunset() {
        val d = daylight(nowH = 12f, riseH = rise, setH = set)
        assertTrue(d.isDay)
        assertEquals(4 * 60 + 31, d.minutesToNext)
        assertEquals(9 * 60 + 24, d.dayLengthMinutes)
    }

    @Test fun beforeDawnCountsDownToTodaysSunrise() {
        val d = daylight(nowH = 5f, riseH = rise, setH = set, tomorrowRiseH = 8f)
        assertFalse(d.isDay)
        assertEquals(2 * 60 + 7, d.minutesToNext)
    }

    @Test fun eveningCountsDownToTomorrowsSunrise() {
        val d = daylight(nowH = 22f, riseH = rise, setH = set, tomorrowRiseH = 7f + 8 / 60f)
        assertFalse(d.isDay)
        assertEquals(9 * 60 + 8, d.minutesToNext)
    }

    @Test fun durationWording() {
        assertEquals("4h 12m", durationText(252))
        assertEquals("9h", durationText(540))
        assertEquals("35m", durationText(35))
    }

    private fun day(full: String, rise: String, set: String) = DayEntry(
        dayLabel = full.take(3), fullDateLabel = full, highC = 50, lowC = 40, icon = 3,
        phrase = null, sunrise = rise, sunset = set, uvMax = null, precipProbMax = 0,
        windMaxKmh = null, precipSumMm = null
    )

    @Test fun earlyDecemberDaysGetShorter() {
        val week = listOf(
            day("Today", "7:07 AM", "4:31 PM"), day("Tuesday, Dec 8", "7:08 AM", "4:31 PM"),
            day("Wednesday, Dec 9", "7:09 AM", "4:31 PM"), day("Sunday, Dec 13", "7:12 AM", "4:31 PM")
        )
        assertEquals(
            "Days are getting shorter: 9h 24m of daylight today, 9h 19m by Sunday, Dec 13.",
            daylightTrend(week)
        )
    }

    @Test fun solsticeInTheMiddleOfTheWeek() {
        val week = listOf(
            day("Today", "7:16 AM", "4:33 PM"), day("Monday, Dec 21", "7:18 AM", "4:33 PM"),
            day("Thursday, Dec 24", "7:19 AM", "4:36 PM")
        )
        assertEquals(
            "Days are at their shortest around tomorrow (9h 15m of daylight) and get longer after that.",
            daylightTrend(week)
        )
    }

    @Test fun springDaysGetLonger() {
        val week = listOf(day("Today", "7:00 AM", "7:00 PM"), day("Saturday, Mar 20", "6:50 AM", "7:05 PM"))
        assertTrue(daylightTrend(week)!!.startsWith("Days are getting longer"))
    }

    @Test fun noSunriseNoTrend() {
        val week = listOf(day("Today", "--", "--"), day("Tomorrow", "--", "--"))
        assertEquals(null, daylightTrend(week))
    }

    @Test fun clockHourReadsBothFormats() {
        assertEquals(16.5f, clockHour("4:30 PM")!!, 0.001f)
        assertEquals(0.25f, clockHour("12:15 AM")!!, 0.001f)
        assertEquals(18.5f, clockHour("18:30")!!, 0.001f)
    }
}
