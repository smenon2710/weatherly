package com.example.weatherly.data.repository

import com.example.weatherly.data.model.UnitSystem
import org.junit.Assert.assertEquals
import org.junit.Test

class DayOutlookTipsTest {

    private fun rainTip(code: Int, pop: Int?) =
        WeatherRepository.buildDayOutlookTips(code, high = 76, low = 71, pop = pop, windMax = 10, units = UnitSystem.IMPERIAL)
            .first().text

    @Test fun `a showers code with a low chance says possible, not likely`() {
        assertEquals("Showers possible — worth keeping an umbrella handy.", rainTip(80, 18))
    }

    @Test fun `a rain code with a real chance, or no chance figure, says likely`() {
        assertEquals("Rain likely — pack an umbrella or raincoat if you'll be outdoors.", rainTip(80, 40))
        assertEquals("Rain likely — pack an umbrella or raincoat if you'll be outdoors.", rainTip(61, null))
    }

    @Test fun `a high chance says likely even on a cloudy code`() {
        assertEquals("Rain likely — pack an umbrella or raincoat if you'll be outdoors.", rainTip(3, 60))
    }
}
