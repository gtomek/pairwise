package uk.org.tomek.pairwise.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uk.org.tomek.pairwise.ui.format.AppLocale

class MiniWidgetSizingTest {

    @Test
    fun miniWidgetUsesLargerFlagsAndTextOnATypicalCell() {
        assertEquals(21f, miniFlagWidthDp(80f), 0.01f)
        assertEquals(16f, miniFlagHeightDp(80f), 0.01f)
        assertEquals(16f, miniRateFontSize(80f, rateLength = 6), 0.01f)
        assertEquals(11f, miniDeltaFontSize(80f, deltaLength = 6), 0.01f)
    }

    @Test
    fun narrowCellShrinksFlagAndRateJustEnoughToFit() {
        val available = 57f - 8f
        val rateSize = miniRateFontSize(57f, rateLength = 6)
        val deltaSize = miniDeltaFontSize(57f, deltaLength = 6)

        assertEquals(21f, miniFlagWidthDp(57f), 0.01f)
        assertTrue(rateSize < 16f)
        assertTrue(rateSize > 12f)
        assertTrue(rateSize * 6 * 0.62f <= available + 0.01f)
        assertTrue(deltaSize * 6 * 0.62f <= available + 0.01f)
    }

    @Test
    fun verySmallCellKeepsFlagsAndTextWithinBounds() {
        val available = 40f - 8f
        val rateSize = miniRateFontSize(40f, rateLength = 6)
        val deltaSize = miniDeltaFontSize(40f, deltaLength = 7)

        assertEquals(14f, miniFlagWidthDp(40f), 0.01f)
        assertTrue(miniFlagWidthDp(40f) * 2 + 4f <= available)
        assertTrue(rateSize >= 7f)
        assertTrue(rateSize * 6 * 0.62f <= available + 0.01f)
        assertTrue(deltaSize * 7 * 0.62f <= available + 0.01f)
    }

    @Test
    fun maxRateCharsAdaptsToSupportedWidgetSizes() {
        assertEquals(7, widgetRateMaxChars(40f, isMini = true))
        assertEquals(11, widgetRateMaxChars(57f, isMini = true))
        assertEquals(16, widgetRateMaxChars(80f, isMini = true))
        assertEquals(11, widgetRateMaxChars(120f, isMini = false))
        assertTrue(widgetRateMaxChars(250f, isMini = false) > 11)
    }

    @Test
    fun compactRatesFitEstimatedWidthAtSupportedSizes() {
        val sizes = listOf(
            40f to true,
            57f to true,
            80f to true,
            119f to true,
            120f to false,
            160f to false,
            220f to false,
            250f to false,
        )
        val rates = listOf(
            0.000062,
            -0.0000001234,
            1234567.89,
            -1234567.89,
            Double.MAX_VALUE,
            Double.MIN_VALUE,
        )

        for ((width, isMini) in sizes) {
            val maxChars = widgetRateMaxChars(width, isMini)
            val available = if (isMini) miniAvailableWidthDp(width) else regularAvailableWidthDp(width)
            for (rate in rates) {
                val text = formatWidgetRate(rate, AppLocale.English, maxChars)
                val fontSize = if (isMini) {
                    miniRateFontSize(width, text.length)
                } else {
                    regularRateFontSize(width, text.length)
                }
                val estimatedWidth = fontSize * MONOSPACE_CHAR_WIDTH_FACTOR * text.length
                val message = "rate=$rate width=$width text='$text' size=$fontSize " +
                    "estimated=$estimatedWidth available=$available"
                assertTrue(message, estimatedWidth <= available + 0.01f)
            }
        }
    }
}
