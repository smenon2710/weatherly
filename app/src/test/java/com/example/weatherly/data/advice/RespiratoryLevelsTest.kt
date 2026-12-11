package com.example.weatherly.data.advice

import com.example.weatherly.data.model.CdcAriRow
import com.example.weatherly.data.model.RespiratoryActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RespiratoryLevelsTest {

    // Shaped like the real feed (data.cdc.gov f3zz-zga5, fetched 2026-12-11).
    private val rows = listOf(
        CdcAriRow("2026-12-05T00:00:00.000", "New Jersey", "Moderate", "14.44"),
        CdcAriRow("2026-12-05T00:00:00.000", "Florida", "Data Unavailable", "0.0"),
        CdcAriRow("2026-12-05T00:00:00.000", "Ohio", "High", "17.56"),
        CdcAriRow("2026-11-28T00:00:00.000", "New Jersey", "Low", "12.10"),
        CdcAriRow("2026-11-28T00:00:00.000", "Texas", "Low", "11.00")
    )

    @Test fun `picks the newest week for the state`() {
        assertEquals(RespiratoryActivity("New Jersey", "Moderate", "2026-12-05"), RespiratoryLevels.pick(rows, "New Jersey"))
    }

    @Test fun `a state without a reading shows nothing`() {
        assertNull(RespiratoryLevels.pick(rows, "Florida"))
    }

    @Test fun `an older week is never shown as current`() {
        // Texas only appears in the previous week.
        assertNull(RespiratoryLevels.pick(rows, "Texas"))
    }

    @Test fun `no rows, no reading`() {
        assertNull(RespiratoryLevels.pick(emptyList(), "Ohio"))
    }

    @Test fun `postal codes map to the names CDC uses`() {
        assertEquals("New Jersey", RespiratoryLevels.stateName("NJ"))
        assertEquals("District of Columbia", RespiratoryLevels.stateName("dc"))
        assertNull(RespiratoryLevels.stateName(""))
        assertNull(RespiratoryLevels.stateName(null))
    }

    @Test fun `caption names the source and week, step follows CDC's order`() {
        val c = RespiratoryLevels.caption(RespiratoryActivity("New Jersey", "Moderate", "2026-12-05"))
        assertEquals("CDC · week ending Dec 5 · emergency-department visits for colds, flu, RSV and COVID-19", c)
        assertEquals(0, RespiratoryLevels.step("Very Low"))
        assertEquals(2, RespiratoryLevels.step("Moderate"))
        assertEquals(4, RespiratoryLevels.step("Very High"))
        assertEquals(-1, RespiratoryLevels.step("Data Unavailable"))
    }
}
