package uk.org.tomek.pairwise.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uk.org.tomek.pairwise.ui.format.AppLocale

class WidgetRateFormattingTest {

    @Test
    fun ordinaryRatesKeepTheirNormalFormatting() {
        assertEquals("1.2345", formatWidgetRate(1.2345, AppLocale.English, maxChars = 7))
        assertEquals("0.0001", formatWidgetRate(0.0001, AppLocale.English, maxChars = 7))
        assertEquals("—", formatWidgetRate(Double.NaN, AppLocale.English, maxChars = 7))
        assertEquals("—", formatWidgetRate(Double.POSITIVE_INFINITY, AppLocale.English, maxChars = 7))
    }

    @Test
    fun tinyRatesUseCompactScientificNotation() {
        val idrToUsd = formatWidgetRate(0.000062, AppLocale.English, maxChars = 7)

        assertEquals("6.2e-5", idrToUsd)
        assertEquals("1.2e-7", formatWidgetRate(0.0000001234, AppLocale.English, maxChars = 7))
        assertEquals("-1.2e-7", formatWidgetRate(-0.0000001234, AppLocale.English, maxChars = 7))
        assertTrue(idrToUsd.length <= 7)
    }

    @Test
    fun largeRatesDropGroupingOrUseScientificNotation() {
        assertEquals("1234.57", formatWidgetRate(1234.5678, AppLocale.English, maxChars = 7))
        assertEquals("1234568", formatWidgetRate(1234567.89, AppLocale.English, maxChars = 7))
        assertEquals("-1.2e6", formatWidgetRate(-1234567.89, AppLocale.English, maxChars = 7))
    }

    @Test
    fun widerCellsKeepMorePrecisionWhenItFits() {
        assertEquals("1,234.57", formatWidgetRate(1234.5678, AppLocale.English, maxChars = 11))
        assertEquals("1234567.89", formatWidgetRate(1234567.89, AppLocale.English, maxChars = 11))
    }

    @Test
    fun extremeDoublesStayWithinBudget() {
        val extremes = listOf(
            Double.MAX_VALUE,
            -Double.MAX_VALUE,
            Double.MIN_VALUE,
            -Double.MIN_VALUE,
            1e-100,
            -1e-100,
            1e100,
            -1e100,
        )

        for (value in extremes) {
            val formatted = formatWidgetRate(value, AppLocale.English, maxChars = 7)
            assertTrue("$value formatted as '$formatted'", formatted.length <= 7)
            assertTrue("$value formatted as '$formatted'", formatted != "—")
        }
        assertEquals("1.8e308", formatWidgetRate(Double.MAX_VALUE, AppLocale.English, maxChars = 7))
        assertEquals("5e-324", formatWidgetRate(Double.MIN_VALUE, AppLocale.English, maxChars = 7))
    }

    @Test
    fun compactFormattingUsesLocaleDecimalSeparator() {
        assertEquals("6,2e-5", formatWidgetRate(0.000062, AppLocale.French, maxChars = 7))
        assertEquals("6,2e-5", formatWidgetRate(0.000062, AppLocale.German, maxChars = 7))
        assertEquals("6,2e-5", formatWidgetRate(0.000062, AppLocale.Italian, maxChars = 7))
    }
}
