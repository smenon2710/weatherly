package com.example.weatherly.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PressureTrendTest {

    @Test fun `bands follow the Met Office 3-hour tendency, with slowly read as steady`() {
        assertEquals(PressureTrend.STEADY, PressureTrend.of(0))
        assertEquals(PressureTrend.STEADY, PressureTrend.of(1))   // "slowly": whole hPa can't tell it from steady
        assertEquals(PressureTrend.STEADY, PressureTrend.of(-1))
        assertEquals(PressureTrend.RISING, PressureTrend.of(2))   // 1.6–3.5
        assertEquals(PressureTrend.RISING, PressureTrend.of(3))
        assertEquals(PressureTrend.RISING_QUICKLY, PressureTrend.of(4)) // 3.6 and up
        assertEquals(PressureTrend.FALLING, PressureTrend.of(-3))
        assertEquals(PressureTrend.FALLING_QUICKLY, PressureTrend.of(-7))
    }

    @Test fun `measured from now to three hours ahead, not the whole day`() {
        // Falls 3 hPa in the first three hours, then rises a lot later: still "Falling" now.
        assertEquals(PressureTrend.FALLING, PressureTrend.of(listOf(1015, 1014, 1013, 1012, 1020, 1030)))
        assertNull(PressureTrend.of(listOf(1015, 1014, 1013)))
    }

    @Test fun `only falling trends count as falling, for the day insight`() {
        assertTrue(PressureTrend.FALLING.isFalling)
        assertTrue(PressureTrend.FALLING_QUICKLY.isFalling)
        assertEquals(false, PressureTrend.STEADY.isFalling)
        assertEquals(false, PressureTrend.RISING.isFalling)
    }

    @Test fun `sentence gives the direction and the change, hedged`() {
        val s = PressureTrend.sentence(listOf(1010, 1011, 1012, 1013))!!
        assertTrue(s, s.startsWith("Pressure is rising — up 3 hPa over the next 3 hours."))
        assertTrue(s, "often" in s)
        val f = PressureTrend.sentence(listOf(1010, 1008, 1006, 1004))!!
        assertTrue(f, f.startsWith("Pressure is falling quickly — down 6 hPa"))
        // Never compares the reading with a sea-level average: surface pressure depends on altitude.
        assertTrue(f, "1013" !in f)
    }
}
