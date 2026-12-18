package uk.org.tomek.pairwise.deeplink

import uk.org.tomek.pairwise.domain.model.CurrencyPair
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppDeepLinkStateTest {

    @Test
    fun startsWithoutARequest() {
        assertNull(AppDeepLinkState().request)
    }

    @Test
    fun handlingDeepLinksStoresTheRequestAndIncrementsTheToken() {
        val state = AppDeepLinkState()

        state.handleDeepLink(base = "GBP", quote = "CHF", openDetail = true)
        val first = assertNotNull(state.request)
        assertEquals(CurrencyPair("GBP", "CHF"), first.pair)
        assertTrue(first.openDetail)
        assertEquals(1L, first.token)

        state.handleDeepLink(base = "USD", quote = "JPY", openDetail = false)
        val second = assertNotNull(state.request)
        assertEquals(CurrencyPair("USD", "JPY"), second.pair)
        assertTrue(!second.openDetail)
        assertEquals(2L, second.token)

        state.handleDeepLink(base = "USD", quote = "JPY", openDetail = false)
        assertEquals(3L, state.request?.token)
    }
}
