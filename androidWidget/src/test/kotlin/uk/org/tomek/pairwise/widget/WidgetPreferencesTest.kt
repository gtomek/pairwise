package uk.org.tomek.pairwise.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import uk.org.tomek.pairwise.domain.model.CurrencyPair

class WidgetPreferencesTest {

    @Test
    fun parsesAStoredPair() {
        assertEquals(CurrencyPair("EUR", "CHF"), WidgetPreferences.parsePair("EUR/CHF"))
    }

    @Test
    fun parsingIsCaseInsensitiveAndTrimsCodes() {
        assertEquals(CurrencyPair("GBP", "CHF"), WidgetPreferences.parsePair(" gbp / chf "))
    }

    @Test
    fun malformedOrUnknownPairsAreRejected() {
        assertNull(WidgetPreferences.parsePair("EUR"))
        assertNull(WidgetPreferences.parsePair("EUR/CHF/USD"))
        assertNull(WidgetPreferences.parsePair("XXX/CHF"))
        assertNull(WidgetPreferences.parsePair("EUR/YYY"))
    }

    @Test
    fun encodingNormalisesKnownCodes() {
        assertEquals("EUR/CHF", WidgetPreferences.encodePair(CurrencyPair("eur", "chf")))
    }

    @Test
    fun encodingFallsBackToDefaultsForUnknownCodes() {
        assertEquals(
            CurrencyPair.Default.let { "${it.base}/${it.quote}" },
            WidgetPreferences.encodePair(CurrencyPair("XXX", "YYY")),
        )
    }
}
