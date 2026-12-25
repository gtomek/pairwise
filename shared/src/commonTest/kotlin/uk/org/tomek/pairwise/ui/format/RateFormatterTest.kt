package uk.org.tomek.pairwise.ui.format

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class RateFormatterTest {

    @Test
    fun keepsSmallRatesReadable() {
        assertEquals("0.0001", formatRate(0.0001))
        assertEquals("0.2321", formatRate(0.2321))
    }

    @Test
    fun usesTwoDecimalsForOrdinaryRates() {
        assertEquals("1.00", formatRate(1.0))
        assertEquals("4.31", formatRate(4.31))
        assertEquals("1.0825", formatRate(1.0825))
    }

    @Test
    fun scalesPrecisionWithMagnitude() {
        assertEquals("1,234.57", formatRate(1234.5678))
        assertEquals("123.456", formatRate(123.456))
        assertEquals("0.012345", formatRate(0.012345))
    }

    @Test
    fun handlesNonFiniteValues() {
        assertEquals("—", formatRate(Double.NaN))
        assertEquals("—", formatRate(Double.POSITIVE_INFINITY))
    }

    @Test
    fun usesEnglishSeparatorsByDefault() {
        assertEquals("1,234.57", formatRate(1234.5678))
    }

    @Test
    fun languageRegionsMatchTheirBaseLanguage() {
        assertEquals(AppLocale.French, AppLocale.of("fr-CA"))
        assertEquals(AppLocale.German, AppLocale.of("de-AT"))
        assertEquals(AppLocale.Italian, AppLocale.of("it-IT"))
        assertEquals(AppLocale.English, AppLocale.of("es"))
    }

    @Test
    fun usesFrenchSeparators() {
        assertEquals("1\u202F234,57", formatRate(1234.5678, AppLocale.French))
    }

    @Test
    fun usesGermanSeparators() {
        assertEquals("1.234,57", formatRate(1234.5678, AppLocale.German))
    }

    @Test
    fun usesItalianSeparators() {
        assertEquals("1.234,57", formatRate(1234.5678, AppLocale.Italian))
    }

    @Test
    fun formatsDeltasWithAnExplicitSign() {
        assertEquals("+1.50%", formatDelta(1.5))
        assertEquals("\u22120.50%", formatDelta(-0.5))
        assertEquals("0.00%", formatDelta(0.0))
        assertEquals("—", formatDelta(null))
    }

    @Test
    fun formatsDeltasWithLocaleSeparators() {
        assertEquals("+12,50%", formatDelta(12.5, AppLocale.French))
        assertEquals("+12,50%", formatDelta(12.5, AppLocale.German))
        assertEquals("+12,50%", formatDelta(12.5, AppLocale.Italian))
    }

    @Test
    fun formatsLongDatesPerLocale() {
        val months = MonthNames(
            short = listOf(
                "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
            ),
        )

        assertEquals("6 Nov 2026", formatDateLong(LocalDate(2026, 11, 6), months, AppLocale.English))
        assertEquals("6 Nov 2026", formatDateLong(LocalDate(2026, 11, 6), months, AppLocale.French))
        assertEquals("6. Nov 2026", formatDateLong(LocalDate(2026, 11, 6), months, AppLocale.German))
        assertEquals("6 Nov 2026", formatDateLong(LocalDate(2026, 11, 6), months, AppLocale.Italian))
    }
}
