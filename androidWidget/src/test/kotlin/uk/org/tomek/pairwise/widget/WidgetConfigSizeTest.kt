package uk.org.tomek.pairwise.widget

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetConfigSizeTest {

    @Test
    fun miniCellHidesWeekChangeOption() {
        assertFalse(allowsWeekChange(widthDp = 80, heightDp = 80))
        assertFalse(allowsWeekChange(widthDp = 110, heightDp = 110))
    }

    @Test
    fun regularAndLargeCellsOfferWeekChangeOption() {
        assertTrue(allowsWeekChange(widthDp = 160, heightDp = 160))
        assertTrue(allowsWeekChange(widthDp = 250, heightDp = 80))
        assertTrue(allowsWeekChange(widthDp = 80, heightDp = 160))
        // A 2×2 cell reported in dp must not be shrunk by display density.
        assertTrue(allowsWeekChange(widthDp = 150, heightDp = 150))
    }

    @Test
    fun unknownSizeKeepsWeekChangeOptionAvailable() {
        assertTrue(allowsWeekChange(widthDp = 0, heightDp = 0))
        assertTrue(allowsWeekChange(widthDp = 0, heightDp = 160))
        assertTrue(allowsWeekChange(widthDp = 160, heightDp = 0))
    }
}
