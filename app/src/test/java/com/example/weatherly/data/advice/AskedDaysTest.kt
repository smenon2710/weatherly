package com.example.weatherly.data.advice

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/** Today is Monday, Dec 7, 2026; the forecast runs to Sunday, Dec 13. */
class AskedDaysTest {

    private val week = (0L..6L).map { LocalDate.of(2026, 12, 7).plusDays(it) }

    private fun days(q: String) = AskedDays.find(q, week).days
    private fun outside(q: String) = AskedDays.find(q, week).outside

    @Test fun `month and day in any common form`() {
        assertEquals(listOf(3), days("will the weather be good on Dec 10"))
        assertEquals(listOf(3), days("December 10th, any rain?"))
        assertEquals(listOf(3), days("how about the 10th of December"))
        assertEquals(listOf(3), days("10 dec"))
        assertEquals(listOf(3), days("weather on 12/10?"))
        assertEquals(listOf(3), days("what about the 10th"))
    }

    @Test fun `weekday names`() {
        assertEquals(listOf(3), days("Is Thursday good for a hike?"))
        assertEquals(listOf(0), days("anything on monday?"))
        assertEquals(listOf(3, 4), days("Thursday or Friday for a picnic?"))
    }

    @Test fun `tomorrow and the day after`() {
        assertEquals(listOf(1), days("Will it be cold tomorrow?"))
        assertEquals(listOf(2), days("and the day after tomorrow?"))
    }

    @Test fun `the same day named twice counts once`() {
        assertEquals(listOf(3), days("Thursday Dec 10 — nice?"))
    }

    @Test fun `a date the forecast doesn't cover is reported, not matched`() {
        val r = AskedDays.find("weather on Dec 20?", week)
        assertEquals(emptyList<Int>(), r.days)
        assertEquals(listOf("dec 20"), r.outside)
        assertEquals(listOf("dec 5"), outside("how was dec 5"))
        assertEquals(listOf("the 25th"), outside("what about the 25th"))
    }

    @Test fun `a January date asked in December is next year's`() {
        val late = (0L..6L).map { LocalDate.of(2026, 12, 29).plusDays(it) }
        assertEquals(listOf(4), AskedDays.find("Jan 2 any snow?", late).days)
    }

    @Test fun `no day named, nothing matched`() {
        assertEquals(AskedDays.Result(emptyList(), emptyList()), AskedDays.find("Best day this week for a long run?", week))
        assertEquals(emptyList<Int>(), days("is it 50/50 for rain")) // not a date
        assertEquals(emptyList<Int>(), days("may I go out?"))
    }

    @Test fun `fractions are amounts, not dates`() {
        assertEquals(emptyList<Int>(), days("will we get 1/2 inch of rain?"))
        assertEquals(emptyList<String>(), outside("will we get 1/2 inch of rain?"))
        assertEquals(emptyList<String>(), outside("about 3/4 in of snow"))
        assertEquals(emptyList<String>(), outside("1 1/2 cm overnight?"))
        assertEquals(listOf(3), days("rain on 12/10?"))
    }
}
