package com.example.weatherly.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AirMoistureTest {

    @Test fun `specific humidity matches psychrometric tables`() {
        assertEquals(7.2, specificHumidity(20.0, 50.0), 0.1)     // saturated 14.7 g/kg at 20 °C
        assertEquals(3.8, specificHumidity(0.0, 100.0), 0.1)     // saturated at 0 °C
        assertEquals(21.1, specificHumidity(30.0, 80.0), 0.2)    // saturated 26.5 g/kg at 30 °C
        // Thinner air at altitude holds more grams per kg for the same vapour (Denver ≈ 840 hPa).
        assertTrue(specificHumidity(10.0, 50.0, 840.0) > specificHumidity(10.0, 50.0, 1013.25))
    }

    @Test fun `6 g per kg is about a 6-7 degree C dew point at sea level`() {
        // Dew point 6.5 °C → vapour pressure 9.7 hPa → q ≈ 6.0 g/kg (Barreca & Shimshack's line).
        assertEquals(6.0, specificHumidity(6.5, 100.0), 0.15)
    }

    @Test fun `bands and wording`() {
        assertEquals("Very dry", moistureBand(5.99))
        assertEquals("Moderate", moistureBand(6.0))
        assertEquals("Moderate", moistureBand(11.99))
        assertEquals("Humid", moistureBand(12.0))
        // A freezing day at 60% is very dry; a summer day at 60% is humid.
        assertEquals("Very dry", moistureBand(specificHumidity(0.0, 60.0)))
        assertEquals("Humid", moistureBand(specificHumidity(25.0, 70.0)))
        val dry = moistureNote(2.2)
        assertTrue(dry, "flu" in dry && "for weeks" in dry && "doesn't make anyone ill" in dry)
        assertFalse(dry, "cold and flu" in dry)
        assertFalse(moistureNote(9.0).contains("flu"))
        assertEquals("2.2 g/kg", moistureValue(2.24))
    }
}
