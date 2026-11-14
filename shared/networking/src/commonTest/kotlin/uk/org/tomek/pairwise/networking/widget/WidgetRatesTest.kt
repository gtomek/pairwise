package uk.org.tomek.pairwise.networking.widget

import uk.org.tomek.pairwise.domain.rates.RatesError
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WidgetRatesTest {

    @Test
    fun networkAndServerFailuresAreRetryable() {
        assertTrue(RatesError.Network.isRetryable)
        assertTrue(RatesError.Http(408).isRetryable)
        assertTrue(RatesError.Http(429).isRetryable)
        assertTrue(RatesError.Http(500).isRetryable)
        assertTrue(RatesError.Unknown.isRetryable)
    }

    @Test
    fun missingAndClientFailuresArePermanent() {
        assertFalse(RatesError.NotFound.isRetryable)
        assertFalse(RatesError.Http(400).isRetryable)
        assertFalse(RatesError.Http(404).isRetryable)
    }
}
