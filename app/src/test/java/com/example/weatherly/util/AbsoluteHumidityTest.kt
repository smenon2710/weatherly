package com.example.weatherly.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AbsoluteHumidityTest {

    // Reference values from standard psychrometric tables (saturation vapour density × RH).
    @Test fun `matches reference values`() {
        assertEquals(8.65, absoluteHumidity(20.0, 50.0), 0.05)   // 17.3 g/m³ saturated at 20 °C
        assertEquals(4.85, absoluteHumidity(0.0, 100.0), 0.05)   // saturated at 0 °C
        assertEquals(24.3, absoluteHumidity(30.0, 80.0), 0.2)    // 30.4 g/m³ saturated at 30 °C
        // Weather RH is relative to liquid water, even below freezing: 2.36 g/m³ saturated at −10 °C.
        assertEquals(1.18, absoluteHumidity(-10.0, 50.0), 0.05)
    }

    @Test fun `same relative humidity holds far less water in cold air`() {
        assertTrue(absoluteHumidity(0.0, 60.0) < absoluteHumidity(25.0, 60.0) / 4)
    }

    @Test fun `bands and the cold and flu note`() {
        assertEquals("Very dry", absoluteHumidityBand(absoluteHumidity(2.0, 60.0)))   // about 3.4
        assertEquals("Moderate", absoluteHumidityBand(absoluteHumidity(15.0, 60.0)))  // about 7.7
        assertEquals("Humid", absoluteHumidityBand(absoluteHumidity(25.0, 70.0)))     // about 16.1
        val dry = absoluteHumidityNote(3.4)
        assertTrue(dry, dry.contains("cold and flu"))
        assertTrue(dry, dry.contains("doesn't make anyone ill by itself"))
        assertFalse(absoluteHumidityNote(9.0).contains("this dry"))
        assertEquals("5.9 g/m³", absoluteHumidityValue(5.93))
    }

    @Test fun `the dry threshold sits at 6 and humid at 12 g per cubic metre`() {
        assertEquals("Very dry", absoluteHumidityBand(5.99))
        assertEquals("Moderate", absoluteHumidityBand(6.0))
        assertEquals("Moderate", absoluteHumidityBand(11.99))
        assertEquals("Humid", absoluteHumidityBand(12.0))
    }
}
