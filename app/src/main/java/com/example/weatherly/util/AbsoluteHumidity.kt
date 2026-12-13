package com.example.weatherly.util

import kotlin.math.exp

/**
 * Absolute humidity — grams of water vapour in a cubic metre of air — from the air temperature
 * (true °C, not the user's unit) and relative humidity (%). Saturation vapour pressure uses the
 * Magnus form with Bolton's (1980) constants, good to about 0.1% between −30 and 35 °C; 2.1674 is
 * the water-vapour gas-constant factor that turns hPa / K into g/m³. Checked: 20 °C at 50% gives
 * 8.64 g/m³ (reference tables: 8.65).
 *
 * Why it matters (H1, versionCode 20): relative humidity says how close the air is to saturation,
 * not how much water it holds, so 60% on a freezing day is far drier air than 60% in summer.
 * Absolute humidity is the measure research links to influenza: low absolute humidity favours
 * flu virus survival and transmission (Shaman & Kohn, PNAS 2009).
 */
fun absoluteHumidity(tempC: Double, relativeHumidityPct: Double): Double =
    6.112 * exp(17.67 * tempC / (tempC + 243.5)) * relativeHumidityPct * 2.1674 / (273.15 + tempC)

/**
 * Below this the app calls the air "very dry" and adds the cold-and-flu sentence. 6 g/m³ comes
 * from the 2026-12-11 research note (roughly a dew point of 4 °C / 39 °F); the exact figure was
 * not yet checked against the literature when this shipped — see IMPROVEMENT_BACKLOG.md (H1).
 */
const val DRY_AIR_G_PER_M3 = 6.0

/** Above this the Humidity sheet's bar calls the air "Humid" (about a 14 °C / 57 °F dew point). */
const val HUMID_AIR_G_PER_M3 = 12.0

/** The right end of the Humidity sheet's bar; higher readings sit at the end. */
const val AH_SCALE_MAX = 20.0

/** Band name for the Humidity sheet's bar: "Very dry", "Moderate" or "Humid". */
fun absoluteHumidityBand(ah: Double): String = when {
    ah < DRY_AIR_G_PER_M3 -> "Very dry"
    ah < HUMID_AIR_G_PER_M3 -> "Moderate"
    else -> "Humid"
}

/** "5.9 g/m³" */
fun absoluteHumidityValue(ah: Double): String = "%.1f g/m³".format(java.util.Locale.US, ah)

/**
 * The caption under the bar. Only very dry air gets the cold-and-flu sentence; it's worded as
 * "conditions", never as a prediction that the reader will get ill, and says plainly that the
 * weather isn't the cause. Otherwise the caption only explains the measure: since the CDC illness
 * level moved to its own card, the Humidity sheet stays about the air.
 */
fun absoluteHumidityNote(ah: Double): String =
    if (ah < DRY_AIR_G_PER_M3) {
        "Research links air this dry to cold and flu viruses surviving longer and spreading more " +
            "easily. Weather doesn't make anyone ill by itself."
    } else {
        "The water the air actually holds, in grams per cubic metre. Unlike relative humidity, it " +
            "doesn't depend on how warm the air is."
    }
