package uk.org.tomek.pairwise.widget

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetConfigSizeTest {

    @Test
    fun narrowCellHidesWeekChangeOption() {
        assertFalse(allowsWeekChange(widthDp = 57))
        assertFalse(allowsWeekChange(widthDp = 80))
        assertFalse(allowsWeekChange(widthDp = 110))
    }

    @Test
    fun wideCellOffersWeekChangeOption() {
        assertTrue(allowsWeekChange(widthDp = 120))
        assertTrue(allowsWeekChange(widthDp = 160))
        // A 2×2 cell reported in dp must not be shrunk by display density.
        assertTrue(allowsWeekChange(widthDp = 150))
    }

    @Test
    fun unknownWidthKeepsWeekChangeOptionAvailable() {
        assertTrue(allowsWeekChange(widthDp = 0))
        assertTrue(allowsWeekChange(widthDp = -1))
    }

    @Test
    fun optionsUseOrientationSpecificWidthBound() {
        // 1×1 cell: bounds are 57dp wide in portrait, 127dp in landscape. The mini layout
        // follows width, so portrait hides the option and landscape offers it. A 1×2 cell
        // has the same width bounds, so tallness alone does not offer it either.
        assertFalse(allowsWeekChangeForOptions(portrait = true, minWidthDp = 57, maxWidthDp = 127))
        assertTrue(allowsWeekChangeForOptions(portrait = false, minWidthDp = 57, maxWidthDp = 127))

        // 2×2 cell: 130dp wide in portrait, so the option is offered in both orientations.
        assertTrue(allowsWeekChangeForOptions(portrait = true, minWidthDp = 130, maxWidthDp = 269))
        assertTrue(allowsWeekChangeForOptions(portrait = false, minWidthDp = 130, maxWidthDp = 269))
    }

    @Test
    fun missingOptionsKeepWeekChangeOptionAvailable() {
        assertTrue(allowsWeekChangeForOptions(portrait = true, minWidthDp = 0, maxWidthDp = 0))
        assertTrue(allowsWeekChangeForOptions(portrait = false, minWidthDp = 0, maxWidthDp = 0))
    }
}
