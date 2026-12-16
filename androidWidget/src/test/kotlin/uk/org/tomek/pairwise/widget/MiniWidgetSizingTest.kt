package uk.org.tomek.pairwise.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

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
}
