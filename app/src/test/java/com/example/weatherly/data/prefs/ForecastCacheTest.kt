package com.example.weatherly.data.prefs

import com.example.weatherly.data.model.DayEntry
import com.example.weatherly.data.model.HourEntry
import com.example.weatherly.data.model.WeatherData
import com.example.weatherly.data.model.isCelsius
import com.example.weatherly.util.ageText
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ForecastCacheTest {

    private fun weather(fetchedAt: Long = 0L) = WeatherData(
        locationName = "Test City",
        currentTempC = 20, highTodayC = 25, lowTodayC = 15,
        realFeelC = 20, condition = "Clear sky", currentIcon = 0,
        isDay = true, humidity = 50,
        windKmh = 10, windGustKmh = 10, windDir = "N", windUnit = "km/h",
        pressureHpa = 1013, cloudCoverPct = 0,
        precipMm = 0.0, precipUnit = "mm",
        uvIndex = null, uvLabel = null,
        visibility = 10, visibilityUnit = "km",
        aqi = null, aqiLabel = null,
        sunrise = "6:00 AM", sunset = "8:00 PM",
        headline = null, comparedToYesterday = null,
        tips = emptyList(), weekMinC = 10, weekMaxC = 30,
        hourly = listOf(HourEntry("Now", 20, 0, isDay = true, precipChance = 0)),
        hourlyUv = emptyList(), hourlyWind = emptyList(), hourlyFeels = emptyList(),
        hourlyHumidity = emptyList(), hourlyVisibility = emptyList(),
        hourlyPressure = emptyList(), hourlyPrecipProb = emptyList(),
        hourlyAqi = emptyList(),
        daily = listOf(
            DayEntry("Today", "Today", 25, 15, 0, null, null, null, null, 10, null, null)
        ),
        fetchedAt = fetchedAt
    )

    @Test fun `a forecast round-trips through the cache`() {
        val w = weather(fetchedAt = 1_000L)
        assertEquals(w, ForecastCache.decode(ForecastCache.encode(w)))
    }

    /**
     * JSON written by an older version lacks every field added since. Each such field has a
     * constructor default, so it still loads — without one, the app would open blank after an
     * update instead of showing the cached forecast.
     */
    @Test fun `JSON from an older version without newer fields still loads`() {
        val mapAdapter = Moshi.Builder().build().adapter<MutableMap<String, Any?>>(
            Types.newParameterizedType(MutableMap::class.java, String::class.java, Any::class.java)
        )
        val json = mapAdapter.fromJson(ForecastCache.encode(weather(fetchedAt = 1_000L)))!!
        listOf(
            "alerts", "alertsChecked", "fetchedAt", "hourlyPrecipAmount", "hourlySnowfall",
            "dewPointC", "timezone", "tides", "dayInsights", "tempUnit", "respiratory"
        ).forEach { json.remove(it) }
        @Suppress("UNCHECKED_CAST")
        (json["daily"] as List<MutableMap<String, Any?>>)[0].apply {
            remove("tips"); remove("dayHourly"); remove("windGustMaxKmh")
        }

        val old = ForecastCache.decode(mapAdapter.toJson(json))
        assertNotNull(old)
        assertEquals("Test City", old!!.locationName)
        assertTrue(old.alerts.isEmpty())
        assertTrue(old.alertsChecked)
        assertEquals(0L, old.fetchedAt)
        // Written before °C-with-mph existed: km/h wind still means °C.
        assertTrue(old.isCelsius)
    }

    @Test fun `unreadable JSON gives nothing rather than a crash`() {
        assertNull(ForecastCache.decode("not json"))
    }

    @Test fun `saved time is the fetch time, not the save time`() {
        assertEquals(1_000L, ForecastCache.savedTime(weather(fetchedAt = 1_000L), now = 9_999L))
        assertEquals(9_999L, ForecastCache.savedTime(weather(fetchedAt = 0L), now = 9_999L))
    }

    @Test fun `age text counts minutes, then hours`() {
        val now = 10 * 3_600_000L
        assertEquals("just now", ageText(now - 30_000, now))
        assertEquals("12m ago", ageText(now - 12 * 60_000, now))
        assertEquals("3h ago", ageText(now - 3 * 3_600_000, now))
    }
}
