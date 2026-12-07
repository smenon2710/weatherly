package com.example.weatherly.util

import org.junit.Assert.assertEquals
import org.junit.Test

class NwsTextTest {

    // As it reaches the app: normalizeNwsText has joined hard-wrapped lines, kept blank lines.
    private val windAdvisory = "* WHAT...West winds 20 to 30 mph with gusts up to 50 mph expected.\n\n" +
        "* WHERE...Portions of central New Jersey.\n\n" +
        "* WHEN...From 9 AM to 5 PM EST Monday.\n\n" +
        "* IMPACTS...Gusty winds will blow around unsecured objects."

    @Test fun `bullets become headed sections`() {
        assertEquals(
            listOf(
                NwsSection("What", "West winds 20 to 30 mph with gusts up to 50 mph expected."),
                NwsSection("Where", "Portions of central New Jersey."),
                NwsSection("When", "From 9 AM to 5 PM EST Monday."),
                NwsSection("Impacts", "Gusty winds will blow around unsecured objects.")
            ),
            nwsSections(windAdvisory)
        )
    }

    @Test fun `multi-word headings and continuation paragraphs`() {
        val text = "...WIND ADVISORY IN EFFECT FROM 9 AM TO 5 PM...\n\n" +
            "* ADDITIONAL DETAILS...Strongest gusts near the coast.\n\nStay alert."
        assertEquals(
            listOf(
                NwsSection(null, "WIND ADVISORY IN EFFECT FROM 9 AM TO 5 PM"),
                NwsSection("Additional details", "Strongest gusts near the coast.\n\nStay alert.")
            ),
            nwsSections(text)
        )
    }

    @Test fun `plain text without bullets is kept as paragraphs`() {
        assertEquals(
            listOf(NwsSection(null, "Air quality is unhealthy."), NwsSection(null, "Limit time outdoors.")),
            nwsSections("Air quality is unhealthy.\n\nLimit time outdoors.")
        )
        assertEquals(emptyList<NwsSection>(), nwsSections(""))
    }

    @Test fun `areas read with commas`() {
        assertEquals("New Castle, Kent, Inland Sussex", nwsAreaList("New Castle; Kent; Inland Sussex"))
    }
}
