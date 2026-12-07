package com.example.weatherly.ui

import com.example.weatherly.data.model.AppFont
import com.example.weatherly.data.repository.AiAvailability
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsSummaryTest {

    @Test fun `notifications summary lists what's on`() {
        assertEquals(RowSummary("Off"), notificationsSummary(alerts = false, status = false, backgroundLocation = false))
        assertEquals(RowSummary("Severe alerts"), notificationsSummary(alerts = true, status = false, backgroundLocation = true))
        assertEquals(RowSummary("Severe alerts · Current conditions"), notificationsSummary(true, true, true))
    }

    @Test fun `a notification that can't work says so`() {
        assertEquals(RowSummary("Needs location all the time", warn = true), notificationsSummary(true, false, backgroundLocation = false))
    }

    @Test fun `ai summary names the engine`() {
        assertEquals("On-device AI", aiSummary(AiAvailability.ON_DEVICE))
        assertEquals("Your OpenRouter key", aiSummary(AiAvailability.OWN_KEY))
        assertEquals("Quick answers only — add a key for AI", aiSummary(AiAvailability.NONE))
    }

    @Test fun `a stored font name that no longer exists falls back to the default`() {
        assertEquals(AppFont.UBUNTU, AppFont.fromName("UBUNTU"))
        assertEquals(AppFont.DEFAULT, AppFont.fromName("COMIC_SANS"))
        assertEquals(AppFont.DEFAULT, AppFont.fromName(null))
    }

    @Test fun `every bundled font carries its licence`() {
        AppFont.entries.filter { it != AppFont.DEFAULT }.forEach {
            assert(it.fontRes != null && it.licenseFile != null) { "${it.name} has no font or licence" }
        }
    }

    @Test fun `licence text is reflowed into paragraphs`() {
        val raw = "-----\nUBUNTU FONT LICENCE\n-----\n\nPREAMBLE\nThis licence allows the fonts to be used,\nstudied, modified and\nredistributed freely.\n\n1. First condition\nwraps here.\n2. Second.\n"
        assertEquals(
            "UBUNTU FONT LICENCE\n\nPREAMBLE\nThis licence allows the fonts to be used, studied, modified and redistributed freely.\n\n1. First condition wraps here.\n2. Second.",
            reflowLicence(raw)
        )
    }
}
