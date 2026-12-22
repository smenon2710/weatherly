package com.example.weatherly.widget

import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/**
 * Fits the widget's content to the size the launcher actually gives it.
 *
 * Why (2026-12-21): the first three-size widget used fixed font sizes and column widths, and on
 * the Pixel it was cropped in the small and medium sizes — the launcher (Onyx) draws widget text
 * in a monospace font, much wider than the system font it was checked with, and the phone's
 * text size is 1.3×. So the layout is worked out from the real size (SizeMode.Exact), the user's
 * font scale, and a monospace-safe estimate of text width: every font and icon size is
 * multiplied by one factor [WidgetFit.k], and when even that would make text too small, fewer
 * days, hours or insight lines are shown instead.
 *
 * The design sizes are large on purpose (user feedback the same day: the small widget's
 * temperature, high/low and icons were hard to read), so the temperature, the condition icon and
 * the high/low come first and the insight sentence only gets whatever room is left.
 *
 * Pure arithmetic, no Android types, so it is unit-tested (WidgetFitTest).
 */
internal enum class WidgetLayout { SMALL, MEDIUM, LARGE }

internal data class WidgetFit(
    val layout: WidgetLayout,
    /** Multiplies every font and icon size; 1 = the design size. */
    val k: Float,
    /** The user's font scale; text sizes in sp are multiplied by it by the system. */
    val fontScale: Float,
    val insightLines: Int,
    val days: Int,
    val hours: Int,
    /** MEDIUM only: the day list's width in dp; the left side takes the rest. */
    val rightColumnDp: Float = 0f,
    /** SMALL: today's high and low under the temperature. */
    val showHighLow: Boolean = true,
    /** SMALL and MEDIUM: the condition icon beside the temperature. */
    val showHeroGlyph: Boolean = true,
) {
    /** Width in dp to reserve for [chars] characters of [baseSp]-sized text. */
    fun textWidthDp(chars: Float, baseSp: Float): Float = chars * baseSp * k * fontScale * CHAR
}

/**
 * Line height as a multiple of the font size. Measured on the Pixel (2026-12-21) a text line's
 * box came out at up to about 1.6× the font size (the system font's padding is large), so these
 * are set to the high end: showing a little less beats cropping.
 */
internal const val LINE = 1.6f

/** A big temperature's line box, relative to its font size. */
internal const val TEMP_LINE = 1.45f

/** A day row is taller than its text line (measured about 1.45–1.6× the font size). */
internal const val DAY_ROW_LINE = 1.7f

/** Average character width as a multiple of the font size — a monospace font's, so it's safe. */
internal const val CHAR = 0.62f

/** Below this the text is too small to read; show less instead. */
private const val K_COMFORT = 0.8f
private const val K_MIN = 0.6f

// Design sizes (sp for text, dp for icons), shared with WeatherWidget.kt.
internal const val PLACE_SP = 13f
internal const val INSIGHT_SP = 12f
internal const val HIGH_LOW_SP = 15f
internal const val SMALL_TEMP_SP = 48f
internal const val SMALL_GLYPH_DP = 40f
internal const val MEDIUM_TEMP_SP = 44f
internal const val MEDIUM_GLYPH_DP = 34f
internal const val LARGE_TEMP_SP = 48f
internal const val LARGE_GLYPH_DP = 34f
internal const val CONDITION_SP = 13f
internal const val DAY_SP = 14f
internal const val HOUR_LABEL_SP = 12f
internal const val HOUR_TEMP_SP = 15f
internal const val HOUR_GLYPH_DP = 24f

/** Characters reserved for a day name: "Today" in the medium list (it starts today), "Wed" in the large one. */
internal const val MEDIUM_DAY_CHARS = 5.4f
internal const val LARGE_DAY_CHARS = 3.4f
/** "-12°" plus slack. */
internal const val TEMP_CHARS = 4.2f
/** A day row's glyph is this many times the row's font size. */
internal const val DAY_GLYPH = 1.5f
/** Fixed gaps in a day row (dp) and the narrowest the range bar may get. */
private const val DAY_ROW_GAPS = 14f
private const val MIN_BAR = 18f
/** "12 AM" plus slack. */
private const val HOUR_CHARS = 5.3f
/** The insight line's icon and gap, before its text. */
internal const val INSIGHT_SIDE_DP = 16f
/** Gap between the temperature and its icon. */
internal const val HERO_GAP = 6f

internal const val SMALL_PAD_H = 12f
internal const val SMALL_PAD_V = 10f
internal const val LARGE_PAD_H = 14f
internal const val LARGE_PAD_V = 12f
internal const val MEDIUM_GAP = 10f

internal fun chooseLayout(wDp: Float, hDp: Float): WidgetLayout = when {
    wDp >= 240f && hDp >= 230f -> WidgetLayout.LARGE
    wDp >= 220f -> WidgetLayout.MEDIUM
    else -> WidgetLayout.SMALL
}

/** [tempChars]: length of the current temperature as shown, e.g. 2 for "4°", 4 for "-12°". */
internal fun fitWidget(wDp: Float, hDp: Float, fontScale: Float, tempChars: Int = 3): WidgetFit {
    val f = fontScale.coerceAtLeast(0.5f)
    val t = tempChars.coerceIn(2, 5).toFloat()
    return when (chooseLayout(wDp, hDp)) {
        WidgetLayout.SMALL -> fitSmall(wDp, hDp, f, t)
        WidgetLayout.MEDIUM -> fitMedium(wDp, hDp, f, t)
        WidgetLayout.LARGE -> fitLarge(wDp, hDp, f)
    }
}

/** Height of the temperature row (temperature beside its icon) per unit k. */
private fun heroRowHeight(f: Float, tempSp: Float, glyphDp: Float, glyph: Boolean): Float =
    max(f * tempSp * TEMP_LINE, if (glyph) glyphDp else 0f)

/** Width of the temperature row per unit k (the [HERO_GAP] comes on top when the icon shows). */
private fun heroRowWidth(f: Float, t: Float, tempSp: Float, glyphDp: Float, glyph: Boolean): Float =
    t * tempSp * CHAR * f + if (glyph) glyphDp else 0f

private fun fitSmall(w: Float, h: Float, f: Float, t: Float): WidgetFit {
    val innerW = w - 2 * SMALL_PAD_H
    val innerH = h - 2 * SMALL_PAD_V - 4f
    fun k(highLow: Boolean, glyph: Boolean): Float {
        val kW = (innerW - if (glyph) HERO_GAP else 0f) / heroRowWidth(f, t, SMALL_TEMP_SP, SMALL_GLYPH_DP, glyph)
        val textLines = PLACE_SP + if (highLow) HIGH_LOW_SP else 0f
        val kH = innerH / (f * textLines * LINE + heroRowHeight(f, SMALL_TEMP_SP, SMALL_GLYPH_DP, glyph))
        return minOf(1f, kW, kH)
    }
    // Drop the high/low before the icon, and both before the text gets unreadably small.
    var highLow = true
    var glyph = true
    var kk = k(highLow, glyph)
    if (kk < 0.7f) { highLow = false; kk = k(highLow, glyph) }
    if (kk < 0.7f) { glyph = false; kk = k(highLow, glyph) }
    kk = kk.coerceAtLeast(K_MIN)
    val used = kk * (f * (PLACE_SP + if (highLow) HIGH_LOW_SP else 0f) * LINE +
        heroRowHeight(f, SMALL_TEMP_SP, SMALL_GLYPH_DP, glyph))
    val lines = floor((innerH - used) / (f * kk * INSIGHT_SP * LINE)).toInt().coerceIn(0, 2)
    return WidgetFit(WidgetLayout.SMALL, kk, f, lines, 0, 0, showHighLow = highLow, showHeroGlyph = glyph)
}

/** Width (dp) a day row needs at factor [k]. */
private fun dayRowWidth(f: Float, k: Float, dayChars: Float): Float =
    k * dayRowPerK(f, dayChars) + DAY_ROW_GAPS + MIN_BAR

private fun dayRowPerK(f: Float, dayChars: Float): Float =
    DAY_SP * (f * CHAR * (dayChars + 2 * TEMP_CHARS) + DAY_GLYPH)

private fun fitMedium(w: Float, h: Float, f: Float, t: Float): WidgetFit {
    val innerW = w - 2 * SMALL_PAD_H - MEDIUM_GAP
    val innerH = h - 2 * SMALL_PAD_V
    // The columns aren't split evenly: the day list gets the width its rows need and the left
    // side the rest, which must still hold the temperature. At 250 dp wide and text 1.3× an even
    // split shrank everything to 60%.
    fun kWidth(glyph: Boolean): Float =
        (innerW - DAY_ROW_GAPS - MIN_BAR - if (glyph) HERO_GAP else 0f) /
            (dayRowPerK(f, MEDIUM_DAY_CHARS) + heroRowWidth(f, t, MEDIUM_TEMP_SP, MEDIUM_GLYPH_DP, glyph))
    val glyph = kWidth(true) >= K_COMFORT
    val kW = kWidth(glyph)
    val kLeftH = (innerH - 4f) / (f * PLACE_SP * LINE + heroRowHeight(f, MEDIUM_TEMP_SP, MEDIUM_GLYPH_DP, glyph))
    var days = 5
    var k: Float
    while (true) {
        val kRowsH = innerH / (days * f * DAY_SP * DAY_ROW_LINE)
        k = minOf(1f, kW, kLeftH, kRowsH)
        if (k >= K_COMFORT || days == 3) break
        // Fewer days only helps when the rows' height is what limits k.
        if (kRowsH > min(kW, kLeftH)) break
        days--
    }
    k = k.coerceAtLeast(K_MIN)
    val leftMin = k * heroRowWidth(f, t, MEDIUM_TEMP_SP, MEDIUM_GLYPH_DP, glyph) + if (glyph) HERO_GAP else 0f
    val right = dayRowWidth(f, k, MEDIUM_DAY_CHARS).coerceAtLeast(innerW * 0.5f).coerceAtMost(innerW - leftMin)
    val heroH = k * (f * PLACE_SP * LINE + heroRowHeight(f, MEDIUM_TEMP_SP, MEDIUM_GLYPH_DP, glyph)) + 4f
    // In a column narrower than about ten characters the sentence broke mid-word ("Fre / ezin /
    // g t…"), so it's left out there.
    val leftW = innerW - right
    val roomForWords = leftW >= INSIGHT_SIDE_DP + 10f * INSIGHT_SP * CHAR * f * k
    val lines = if (!roomForWords) 0 else floor((innerH - heroH) / (f * k * INSIGHT_SP * LINE)).toInt().coerceIn(0, 3)
    return WidgetFit(WidgetLayout.MEDIUM, k, f, lines, days, 0, rightColumnDp = right, showHeroGlyph = glyph)
}

private fun fitLarge(w: Float, h: Float, f: Float): WidgetFit {
    val innerW = w - 2 * LARGE_PAD_H
    val innerH = h - 2 * LARGE_PAD_V
    // Three dividers with their gaps, and the gaps inside the hourly cells.
    val fixed = 3 * 6f + 6f
    // Header: place over temperature on the left; icon, condition and high/low on the right.
    val header = max(
        f * (PLACE_SP * LINE + LARGE_TEMP_SP * TEMP_LINE),
        LARGE_GLYPH_DP + f * (CONDITION_SP + HIGH_LOW_SP) * LINE,
    )
    fun kHeight(days: Int): Float {
        val rest = f * (INSIGHT_SP + HOUR_LABEL_SP + HOUR_TEMP_SP) * LINE + HOUR_GLYPH_DP +
            days * f * DAY_SP * DAY_ROW_LINE
        return (innerH - fixed) / (header + rest)
    }
    val kRowW = (innerW - DAY_ROW_GAPS - MIN_BAR) / dayRowPerK(f, LARGE_DAY_CHARS)
    var days = 4
    var k: Float
    while (true) {
        k = minOf(1f, kRowW, kHeight(days))
        if (k >= K_COMFORT || days == 2) break
        if (kHeight(days) > kRowW) break
        days--
    }
    k = k.coerceAtLeast(K_MIN)
    val cell = HOUR_CHARS * HOUR_LABEL_SP * CHAR * f * k + 2f
    val hours = floor(innerW / cell).toInt().coerceIn(3, 6)
    return WidgetFit(WidgetLayout.LARGE, k, f, 1, days, hours)
}

/** For tests: whether a day row fits [width] at this fit. */
internal fun dayRowFits(fit: WidgetFit, width: Float, dayChars: Float): Boolean =
    dayRowWidth(fit.fontScale, fit.k, dayChars) <= width + 0.5f
