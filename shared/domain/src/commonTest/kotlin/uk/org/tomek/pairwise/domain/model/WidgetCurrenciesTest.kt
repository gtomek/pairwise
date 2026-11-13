package uk.org.tomek.pairwise.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WidgetCurrenciesTest {

    @Test
    fun codesAreUniqueAndUppercase() {
        val codes = WidgetCurrencies.all.map { it.code }

        assertEquals(codes.size, codes.distinct().size)
        assertTrue(codes.all { it.length == 3 && it.all(Char::isUpperCase) })
    }

    @Test
    fun everyEntryHasAFlagCode() {
        assertTrue(WidgetCurrencies.all.all { it.flagCode.length == 2 })
    }

    @Test
    fun lookupIsCaseInsensitiveAndTrims() {
        assertEquals("CHF", WidgetCurrencies.find(" chf ")?.code)
        assertNull(WidgetCurrencies.find("XYZ"))
    }

    @Test
    fun unknownCurrencyFallsBackToItsCode() {
        assertEquals("XYZ", WidgetCurrencies.name("XYZ"))
        assertEquals("Swiss Franc", WidgetCurrencies.name("CHF"))
    }
}
