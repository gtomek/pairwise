package uk.org.tomek.talary.ui.format

import kotlin.test.Test
import kotlin.test.assertEquals

class RateFormatterTest {

    @Test
    fun trimsTrailingZeros() {
        assertEquals("1", formatRate(1.0))
        assertEquals("4.31", formatRate(4.31))
        assertEquals("1.0825", formatRate(1.0825))
    }

    @Test
    fun keepsSmallRatesReadable() {
        assertEquals("0.0001", formatRate(0.0001))
        assertEquals("0.2321", formatRate(0.2321))
    }

    @Test
    fun supportsCustomPrecision() {
        assertEquals("4.3", formatRate(4.31, decimals = 1))
        assertEquals("4", formatRate(4.31, decimals = 0))
    }

    @Test
    fun handlesNonFiniteValues() {
        assertEquals("—", formatRate(Double.NaN))
        assertEquals("—", formatRate(Double.POSITIVE_INFINITY))
    }
}
