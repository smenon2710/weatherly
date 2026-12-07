package com.example.weatherly.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

/** R6: the sun arc, sky tint and golden hour use the viewed place's clock, not the phone's. */
class PlaceHourOfDayTest {

    // 2026-12-06 14:30 UTC
    private val now = Instant.parse("2026-12-06T14:30:00Z")

    @Test fun `uses the place's own time zone`() {
        assertEquals(9.5f, placeHourOfDay("America/New_York", now), 0.001f)
        assertEquals(15.5f, placeHourOfDay("Europe/Paris", now), 0.001f)
        assertEquals(20.0f, placeHourOfDay("Asia/Kolkata", now), 0.001f)
    }

    @Test fun `follows daylight saving time`() {
        // New York is UTC-4 in July, UTC-5 in December.
        assertEquals(10.5f, placeHourOfDay("America/New_York", Instant.parse("2026-07-06T14:30:00Z")), 0.001f)
    }

    @Test fun `falls back to the phone's zone when the zone is missing or unknown`() {
        val phone = now.atZone(ZoneId.systemDefault()).let { it.hour + it.minute / 60f }
        assertEquals(phone, placeHourOfDay(null, now), 0.001f)
        assertEquals(phone, placeHourOfDay("Not/AZone", now), 0.001f)
    }
}
