package uk.org.tomek.pairwise.networking.widget

import kotlinx.coroutines.withTimeoutOrNull
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.domain.model.WidgetCurrency
import uk.org.tomek.pairwise.domain.model.WidgetCurrencies
import uk.org.tomek.pairwise.domain.rates.RatesError
import uk.org.tomek.pairwise.domain.rates.asRatesError
import uk.org.tomek.pairwise.networking.api.remote.FrankfurterApiImpl
import uk.org.tomek.pairwise.networking.createHttpClient
import uk.org.tomek.pairwise.networking.repository.ExchangeRatesRepositoryImpl

/**
 * The small, UI-free entry point widgets use to load a pair.
 *
 * Android calls this from its worker and iOS calls it from the WidgetKit extension. It lives in
 * the networking module, not the shared UI module, so the iOS extension does not have to link
 * Compose or the whole application framework.
 *
 * Null means the pair could not be loaded; widgets then keep their cached value.
 */
/** A widget fetch result that distinguishes a permanent failure from a retryable one. */
data class WidgetSnapshotResult(
    val snapshot: PairSnapshot?,
    val retryable: Boolean,
)

object WidgetRates {

    /** WidgetKit gives a timeline roughly thirty seconds, so do not approach its limit. */
    private const val SNAPSHOT_TIMEOUT_MILLIS = 20_000L

    private val repository by lazy {
        ExchangeRatesRepositoryImpl(FrankfurterApiImpl(createHttpClient()))
    }

    suspend fun snapshot(base: String, quote: String): PairSnapshot? =
        snapshotResult(base, quote).snapshot

    /**
     * Android uses the error flag to decide between retrying and leaving a permanent failure
     * alone. The iOS extension only needs [snapshot].
     */
    suspend fun snapshotResult(base: String, quote: String): WidgetSnapshotResult {
        val result = withTimeoutOrNull(SNAPSHOT_TIMEOUT_MILLIS) {
            repository.getSnapshot(base = base, quote = quote)
        } ?: return WidgetSnapshotResult(snapshot = null, retryable = true)

        return result.fold(
            onSuccess = { snapshot ->
                WidgetSnapshotResult(snapshot = snapshot, retryable = false)
            },
            onFailure = { error ->
                WidgetSnapshotResult(
                    snapshot = null,
                    retryable = error.asRatesError().isRetryable,
                )
            },
        )
    }

    /**
     * The currencies the widget picker offers.
     *
     * Exposed through this facade so the list is part of the iOS framework's public API rather
     * than an implementation detail of the domain module.
     */
    fun currencies(): List<WidgetCurrency> = WidgetCurrencies.all
}

internal val RatesError.isRetryable: Boolean
    get() = when (this) {
        is RatesError.Network -> true
        is RatesError.Http -> status == 408 || status == 429 || status >= 500
        is RatesError.NotFound -> false
        is RatesError.Unknown -> true
    }
