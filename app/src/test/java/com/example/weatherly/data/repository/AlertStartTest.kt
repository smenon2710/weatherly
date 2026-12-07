package com.example.weatherly.data.repository

import com.example.weatherly.data.model.NwsAlertProperties
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** C1b: an alert's start is when the hazard begins (NWS onset), not when it was issued. */
class AlertStartTest {

    private fun props(effective: String?, onset: String?) = NwsAlertProperties(
        id = "a", event = "Wind Advisory", severity = "Moderate", status = "Actual",
        certainty = null, urgency = null, sent = null, headline = null, description = null,
        instruction = null, effective = effective, expires = null, ends = null,
        senderName = null, areaDesc = null, onset = onset
    )

    @Test fun `prefers onset over the issue time`() {
        assertEquals(
            "2026-12-07T09:00:00-05:00",
            WeatherRepository.alertStartIso(props("2026-12-06T18:35:00-05:00", "2026-12-07T09:00:00-05:00"))
        )
    }

    @Test fun `falls back to effective when there is no onset`() {
        assertEquals("2026-12-06T18:35:00-05:00", WeatherRepository.alertStartIso(props("2026-12-06T18:35:00-05:00", null)))
        assertNull(WeatherRepository.alertStartIso(props(null, null)))
    }
}
