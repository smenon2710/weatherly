package com.example.weatherly.ui.components

import com.example.weatherly.data.model.MetricChart
import org.junit.Assert.assertEquals
import org.junit.Test

class UvPeakTest {
    private fun chart(values: List<Int>, labels: List<String>, dayChange: Int? = null) =
        MetricChart(labels, values.map { it.toFloat() }, "", dayChange)

    @Test fun `names the peak and its hour`() {
        assertEquals(6 to "Peak 6 around 1 PM.",
            uvPeakText(chart(listOf(3, 5, 6, 4), listOf("Now", "12 PM", "1 PM", "2 PM"))))
    }

    @Test fun `a peak after midnight is tomorrow`() {
        assertEquals(4 to "Peak 4 around 12 PM tomorrow.",
            uvPeakText(chart(listOf(0, 0, 2, 4), listOf("Now", "12 AM", "11 AM", "12 PM"), dayChange = 1)))
    }

    @Test fun `peak now and no UV at all`() {
        assertEquals(7 to "At its peak now: 7.", uvPeakText(chart(listOf(7, 6, 5), listOf("Now", "1 PM", "2 PM"))))
        assertEquals(0 to "UV stays at 0 for the next 3 hours.", uvPeakText(chart(listOf(0, 0, 0), listOf("Now", "1 AM", "2 AM"))))
    }
}
