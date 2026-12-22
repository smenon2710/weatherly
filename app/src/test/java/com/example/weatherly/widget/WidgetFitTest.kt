package com.example.weatherly.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max

class WidgetFitTest {

    private val scales = listOf(0.85f, 1.0f, 1.15f, 1.3f, 1.5f, 2.0f)

    @Test
    fun layoutFollowsTheRealSize() {
        assertEquals(WidgetLayout.SMALL, chooseLayout(110f, 110f))
        assertEquals(WidgetLayout.SMALL, chooseLayout(170f, 340f)) // 2×4
        assertEquals(WidgetLayout.MEDIUM, chooseLayout(250f, 110f))
        assertEquals(WidgetLayout.MEDIUM, chooseLayout(379f, 168f)) // Onyx launcher, full width
        assertEquals(WidgetLayout.LARGE, chooseLayout(250f, 250f))
    }

    @Test
    fun designSizeWhenThereIsRoom() {
        val fit = fitWidget(350f, 400f, 1.0f)
        assertEquals(1f, fit.k, 0.001f)
        assertEquals(4, fit.days)
        assertEquals(6, fit.hours)
    }

    /** The case that was cropped on the Pixel: Onyx's full-width medium, monospace, text 1.3×. */
    @Test
    fun onyxMediumAtLargeTextFits() {
        val fit = fitWidget(379f, 168f, 1.3f, tempChars = 2)
        assertTrue("day row fits", dayRowFits(fit, fit.rightColumnDp, MEDIUM_DAY_CHARS))
        assertTrue(fit.days >= 4)
        assertTrue("readable", fit.k >= 0.8f)
        val rowsH = fit.days * fit.fontScale * fit.k * DAY_SP * DAY_ROW_LINE
        assertTrue("rows fit the height", rowsH <= 168f - 2 * SMALL_PAD_V + 0.5f)
    }

    @Test
    fun mediumDayRowsAndTemperatureFitTheirColumns() {
        for (f in scales) for (w in listOf(220f, 250f, 300f, 379f)) for (h in listOf(110f, 140f, 180f)) for (t in 2..4) {
            val fit = fitWidget(w, h, f, t)
            if (fit.layout != WidgetLayout.MEDIUM || fit.k <= 0.6f) continue
            assertTrue("w=$w h=$h f=$f", dayRowFits(fit, fit.rightColumnDp, MEDIUM_DAY_CHARS))
            val leftW = w - 2 * SMALL_PAD_H - MEDIUM_GAP - fit.rightColumnDp
            val hero = t * MEDIUM_TEMP_SP * CHAR * f * fit.k + if (fit.showHeroGlyph) MEDIUM_GLYPH_DP * fit.k + HERO_GAP else 0f
            assertTrue("temperature fits the left, w=$w f=$f t=$t", leftW + 0.5f >= hero)
        }
    }

    @Test
    fun smallContentFitsItsHeightAndWidth() {
        for (f in scales) for (side in listOf(110f, 140f, 170f, 200f)) for (t in 2..4) {
            val fit = fitWidget(side, side, f, t)
            if (fit.k <= 0.6f) continue
            val hero = max(f * SMALL_TEMP_SP * TEMP_LINE, if (fit.showHeroGlyph) SMALL_GLYPH_DP else 0f)
            val text = PLACE_SP + (if (fit.showHighLow) HIGH_LOW_SP else 0f) + INSIGHT_SP * fit.insightLines
            val used = fit.k * (f * text * LINE + hero)
            assertTrue("side=$side f=$f t=$t used=$used", used <= side - 2 * SMALL_PAD_V - 4f + 0.5f)
            val width = fit.k * (t * SMALL_TEMP_SP * CHAR * f + if (fit.showHeroGlyph) SMALL_GLYPH_DP else 0f) +
                if (fit.showHeroGlyph) HERO_GAP else 0f
            assertTrue("width side=$side f=$f t=$t", width <= side - 2 * SMALL_PAD_H + 0.5f)
        }
    }

    /** User feedback: the small widget's numbers and icons were too small to read. */
    @Test
    fun smallAtAPixelSizedFrameShowsBigTemperatureIconAndHighLow() {
        val fit = fitWidget(170f, 170f, 1.3f, tempChars = 2)
        assertTrue(fit.showHeroGlyph)
        assertTrue(fit.showHighLow)
        assertTrue("temperature at least 40sp", SMALL_TEMP_SP * fit.k >= 40f)
    }

    /** 4×3 at text 1.3× used to shrink to 60% with the even column split. */
    @Test
    fun mediumAt250WideKeepsReadableText() {
        assertTrue(fitWidget(250f, 180f, 1.3f, tempChars = 2).k >= 0.7f)
    }

    @Test
    fun largeShowsFewerDaysRatherThanTinyText() {
        val roomy = fitWidget(350f, 400f, 1.3f)
        val tight = fitWidget(250f, 250f, 1.3f)
        assertTrue(tight.days <= roomy.days)
        assertTrue(tight.k >= 0.6f)
    }
}
