package com.example.weatherly.util

import kotlin.math.roundToInt

/**
 * The highest UV in the hourly window and when (V5): "Peak 6 around 1 PM." ("… tomorrow" past the
 * first "12 AM" label). Shared by the UV sheet and the chat prompt so both say the same thing.
 * Returns the peak and the sentence.
 */
fun uvPeakText(values: List<Float>, labels: List<String>, dayChangeIndex: Int? =
    labels.indexOfFirst { it == "12 AM" }.takeIf { it >= 0 }): Pair<Int, String> {
    val peakI = values.indices.maxByOrNull { values[it] } ?: return 0 to "UV isn't available right now."
    val peak = values[peakI].roundToInt()
    val at = labels.getOrNull(peakI).orEmpty() +
        if (dayChangeIndex != null && peakI >= dayChangeIndex) " tomorrow" else ""
    return peak to when {
        peak == 0 -> "UV stays at 0 for the next ${values.size} hours."
        peakI == 0 -> "At its peak now: $peak."
        else -> "Peak $peak around $at."
    }
}
