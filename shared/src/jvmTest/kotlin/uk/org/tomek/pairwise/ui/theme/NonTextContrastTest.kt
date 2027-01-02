package uk.org.tomek.pairwise.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** Guards the WCAG 1.4.11 non-text contrast floor for interactive control boundaries and states. */
class NonTextContrastTest {

    @Test
    fun lightPaletteMeetsControlContrastInEveryState() {
        assertControlContrast(LightPairwiseColors, "light")
    }

    @Test
    fun darkPaletteMeetsControlContrastInEveryState() {
        assertControlContrast(DarkPairwiseColors, "dark")
    }

    @Test
    fun decorativeDividersStayDistinctFromControlBoundaries() {
        assertNotEquals(LightPairwiseColors.line, LightPairwiseColors.controlBorder)
        assertNotEquals(DarkPairwiseColors.line, DarkPairwiseColors.controlBorder)
    }

    private fun assertControlContrast(colors: PairwiseColors, theme: String) {
        val boundaryFills = listOf(
            "background" to colors.background,
            "surface" to colors.surface,
            "surfaceElevated" to colors.surfaceElevated,
            "controlTrack" to colors.controlTrack,
            "accentSoft" to colors.accentSoft,
        )
        boundaryFills.forEach { (name, fill) ->
            assertAtLeastThreeToOne(colors.controlBorder, fill, "$theme controlBorder on $name")
        }

        listOf(
            "surface" to colors.surface,
            "background" to colors.background,
            "controlTrack" to colors.controlTrack,
            "controlSelected" to colors.controlSelected,
            "accentSoft" to colors.accentSoft,
        ).forEach { (name, fill) ->
            assertAtLeastThreeToOne(colors.accent, fill, "$theme selected-state accent on $name")
        }

        listOf(
            "background" to colors.background,
            "surface" to colors.surface,
            "surfaceElevated" to colors.surfaceElevated,
        ).forEach { (name, fill) ->
            assertAtLeastThreeToOne(colors.rowChevron, fill, "$theme rowChevron on $name")
        }
    }

    private fun assertAtLeastThreeToOne(foreground: Color, background: Color, label: String) {
        val ratio = contrastRatio(foreground, background)
        assertTrue(ratio >= 3.0, "$label contrast was $ratio:1, expected at least 3:1")
    }

    private fun contrastRatio(first: Color, second: Color): Double {
        val l1 = relativeLuminance(first)
        val l2 = relativeLuminance(second)
        val lighter = maxOf(l1, l2)
        val darker = minOf(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(color: Color): Double =
        0.2126 * linearize(color.red) + 0.7152 * linearize(color.green) + 0.0722 * linearize(color.blue)

    private fun linearize(channel: Float): Double {
        val value = channel.toDouble()
        return if (value <= 0.04045) value / 12.92 else ((value + 0.055) / 1.055).pow(2.4)
    }
}
