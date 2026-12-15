package com.example.weatherly.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PoorVisibilityTest {

    @Test fun `no card at 5 km and above, or without a reading`() {
        assertNull(PoorVisibility.of(24_000.0, 0, 40))
        assertNull(PoorVisibility.of(5_000.0, 3, null))
        assertNull(PoorVisibility.of(null, 45, null))
    }

    @Test fun `cause comes from the weather code, then smoke, then distance`() {
        assertEquals("Fog", PoorVisibility.of(400.0, 45, null)!!.cause)
        assertEquals("Mist", PoorVisibility.of(2_500.0, 45, null)!!.cause)
        assertEquals("Snow", PoorVisibility.of(800.0, 75, null)!!.cause)
        assertEquals("Rain", PoorVisibility.of(3_000.0, 65, null)!!.cause)
        assertEquals("Haze", PoorVisibility.of(4_000.0, 1, 160)!!.cause)
        assertEquals("Fog", PoorVisibility.of(600.0, 3, null)!!.cause)
        assertEquals("Mist or haze", PoorVisibility.of(3_000.0, 3, 40)!!.cause)
    }

    @Test fun `distance keeps fog readable instead of 0 km`() {
        assertEquals("400 m", PoorVisibility.distanceText(410.0, miles = false))
        assertEquals("1.5 km", PoorVisibility.distanceText(1_500.0, miles = false))
        assertEquals("4 km", PoorVisibility.distanceText(3_800.0, miles = false))
        assertEquals("0.3 mi", PoorVisibility.distanceText(480.0, miles = true))
        assertEquals("3 mi", PoorVisibility.distanceText(4_800.0, miles = true))
    }

    @Test fun `fog sentence warns drivers`() {
        val i = PoorVisibility.of(300.0, 45, null)!!
        val s = PoorVisibility.sentence(i, 300.0, miles = false)
        assertTrue(s, s.startsWith("Visibility is down to about 300 m in fog."))
        assertTrue(s, "headlights" in s)
    }

    @Test fun `zero visibility reads as under the smallest step, not zero`() {
        assertEquals("under 0.1 mi", PoorVisibility.distanceText(0.0, miles = true))
        assertEquals("under 50 m", PoorVisibility.distanceText(0.0, miles = false))
        assertEquals("0.1 mi", PoorVisibility.distanceText(160.0, miles = true))
    }
}
