package uk.org.tomek.pairwise.deeplink

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import uk.org.tomek.pairwise.domain.model.CurrencyPair

internal data class AppDeepLinkRequest(val pair: CurrencyPair, val openDetail: Boolean, val token: Long)

/**
 * Lets the iOS host push later deep links into the existing Compose controller.
 *
 * The request lives in Compose snapshot state so updating it recomposes [App] with new
 * navigation inputs while preserving all existing screen and view-model state.
 */
class AppDeepLinkState {

    internal var request by mutableStateOf<AppDeepLinkRequest?>(null)
        private set

    private var nextToken = 0L

    fun handleDeepLink(base: String, quote: String, openDetail: Boolean) {
        nextToken += 1
        request = AppDeepLinkRequest(
            pair = CurrencyPair(base = base, quote = quote),
            openDetail = openDetail,
            token = nextToken,
        )
    }
}
