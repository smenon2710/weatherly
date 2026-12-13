package com.example.weatherly.util

import com.example.weatherly.data.model.WeatherData
import com.example.weatherly.data.model.isCelsius
import kotlin.math.exp

/*
 * How much water the air actually holds (H1, versionCode 20), as specific humidity: grams of water
 * vapour per kilogram of air. Relative humidity says how close the air is to saturation, not how
 * much water it holds, so 60% on a freezing day is far drier air than 60% in summer.
 *
 * Why g/kg and these thresholds (checked 2026-12-12; first shipped as g/m³ with an unchecked 6):
 *  - Barreca & Shimshack, "Absolute humidity, temperature, and influenza mortality: 30 years of
 *    county-level evidence from the United States", Am J Epidemiol 2012;176(Suppl 7):S114–S122
 *    (doi 10.1093/aje/kws259): monthly data for 359 US counties, 1973–2002 — influenza mortality
 *    rose when humidity fell below about 6 g of water vapour per kg of air. → DRY_AIR_G_PER_KG.
 *  - Shaman et al., PLoS Biol 2010 (doi 10.1371/journal.pbio.1000316): the onset of US winter flu
 *    seasons followed weeks of unusually low absolute humidity (specific humidity).
 *  - Shaman & Kohn, PNAS 2009 (doi 10.1073/pnas.0806852106): in lab data, absolute humidity
 *    explains flu virus survival and transmission far better than relative humidity.
 *  - Tamerius et al., PLoS Pathog 2013 (doi 10.1371/journal.ppat.1003194): places whose monthly
 *    specific humidity drops below about 11–12 g/kg have cold-dry-season flu peaks.
 *    → HUMID_AIR_G_PER_KG (12), the top of that range.
 * The studies are about flu (not colds in general), about weeks and months of dry air (not a
 * single day), and about populations (not a person's risk). The wording follows that.
 */

/** Specific humidity, g/kg, from the temperature in true °C, relative humidity (%) and the
 * surface pressure (hPa). Vapour pressure from the Magnus form with Bolton's (1980) constants;
 * q = 622·e / (p − 0.378·e). Checked: 20 °C, 50%, 1013 hPa gives 7.2 g/kg (tables: 7.2). */
fun specificHumidity(tempC: Double, relativeHumidityPct: Double, pressureHpa: Double = 1013.25): Double {
    val e = 6.112 * exp(17.67 * tempC / (tempC + 243.5)) * relativeHumidityPct / 100.0
    return 622.0 * e / (pressureHpa - 0.378 * e)
}

/** Below this the air is "Very dry" and gets the flu sentence (Barreca & Shimshack 2012). About a
 * 6–7 °C (43–44 °F) dew point at sea level. */
const val DRY_AIR_G_PER_KG = 6.0

/** At or above this the bar calls the air "Humid" (Tamerius et al. 2013's 11–12 g/kg). */
const val HUMID_AIR_G_PER_KG = 12.0

/** The right end of the Humidity sheet's bar; higher readings sit at the end. */
const val MOISTURE_SCALE_MAX = 20.0

/** The air's moisture now, g/kg; null without a humidity reading. Uses the temperature in true °C
 * (never the user's unit) and the forecast's surface pressure (sea-level standard without one). */
fun airMoistureNow(d: WeatherData): Double? = d.humidity?.let { rh ->
    val tempC = if (d.isCelsius) d.currentTempC.toDouble() else (d.currentTempC - 32) * 5.0 / 9.0
    specificHumidity(tempC, rh.toDouble(), d.pressureHpa?.toDouble() ?: 1013.25)
}

/** "Very dry", "Moderate" or "Humid". */
fun moistureBand(q: Double): String = when {
    q < DRY_AIR_G_PER_KG -> "Very dry"
    q < HUMID_AIR_G_PER_KG -> "Moderate"
    else -> "Humid"
}

/** "2.2 g/kg" */
fun moistureValue(q: Double): String = "%.1f g/kg".format(java.util.Locale.US, q)

/**
 * The caption under the Humidity sheet's bar. Only very dry air gets the flu sentence, worded as
 * the studies found it — past flu seasons, weeks of dry air — and saying plainly that the weather
 * isn't the cause. Otherwise it only explains the measure.
 */
fun moistureNote(q: Double): String =
    if (q < DRY_AIR_G_PER_KG) {
        "Studies of past US flu seasons found more flu when the air stayed this dry for weeks " +
            "(under 6 g of water per kg of air). Weather doesn't make anyone ill by itself."
    } else {
        "Grams of water in each kilogram of air. Unlike relative humidity, it doesn't depend on " +
            "how warm the air is."
    }
