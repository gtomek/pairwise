package uk.org.tomek.pairwise.ui.rates.model

import androidx.compose.runtime.Immutable
import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.DEFAULT_BASE_CURRENCY
import uk.org.tomek.pairwise.domain.model.DEFAULT_QUOTE_CURRENCY
import uk.org.tomek.pairwise.domain.rates.CurrencyPriority

/**
 * Everything the exchange rates screen needs to render, as three mutually exclusive states.
 *
 * The state type is the source of truth: rates exist only in [Data], so they can never outlive
 * the pair they were fetched for, and there is no legal "loading plus error plus stale
 * rates" combination for the screen to guard against.
 */
@Immutable
sealed interface ExchangeRatesUiState {
    val baseCurrency: String
    val quoteCurrency: String
    val availableCurrencies: List<CurrencyOption>

    /** The base/quote pair the screen is currently quoting. */
    val pair: CurrencyPair get() = CurrencyPair(baseCurrency, quoteCurrency)

    /** Name of the selected base currency. */
    val baseCurrencyName: String get() = nameOf(baseCurrency)

    /** Name of the selected quote currency. */
    val quoteCurrencyName: String get() = nameOf(quoteCurrency)

    fun nameOf(code: String): String = availableCurrencies.firstOrNull { it.code == code }?.name ?: code

    /** True while a request is in flight, including a refresh that still shows [Data]. */
    val isBusy: Boolean

    /** First load, or a pair switch, with nothing to show yet. */
    @Immutable
    data class Loading(
        override val baseCurrency: String = DEFAULT_BASE_CURRENCY,
        override val quoteCurrency: String = DEFAULT_QUOTE_CURRENCY,
        override val availableCurrencies: List<CurrencyOption> = fallbackCurrencies(baseCurrency, quoteCurrency),
    ) : ExchangeRatesUiState {
        override val isBusy: Boolean get() = true
    }

    /** The last load failed and there are no rates for the selected pair. */
    @Immutable
    data class Error(
        override val baseCurrency: String,
        override val quoteCurrency: String = DEFAULT_QUOTE_CURRENCY,
        override val availableCurrencies: List<CurrencyOption>,
    ) : ExchangeRatesUiState {
        override val isBusy: Boolean get() = false
    }

    /**
     * Rates for the selected base.
     *
     * [rates] is kept while a manual refresh is in flight, so the list does not flash empty
     * every time the user pulls to refresh. A failed refresh sets [refreshFailed] instead of
     * discarding the last good rates, while a successful refresh sets [refreshSucceeded] so the
     * screen can announce the result even if it misses the transient refreshing state.
     */
    @Immutable
    data class Data(
        override val baseCurrency: String,
        override val quoteCurrency: String = DEFAULT_QUOTE_CURRENCY,
        override val availableCurrencies: List<CurrencyOption>,
        val date: LocalDate?,
        val rates: List<ExchangeRateUi>,
        val isRefreshing: Boolean = false,
        val refreshFailed: Boolean = false,
        val refreshSucceeded: Boolean = false,
    ) : ExchangeRatesUiState {
        override val isBusy: Boolean get() = isRefreshing

        private val quoteRate: ExchangeRateUi?
            get() = rates.firstOrNull { it.code == quoteCurrency }

        /** Latest rate for the summary, falling back to a 1:1 pair. */
        val summaryRate: Double?
            get() = if (baseCurrency == quoteCurrency) 1.0 else quoteRate?.rate

        /** Change since the previous observation for the summary quote, if the board supplied one. */
        val summaryDeltaPct: Double?
            get() = if (baseCurrency == quoteCurrency) 0.0 else quoteRate?.deltaPct

        fun matchingRates(query: String): List<ExchangeRateUi> {
            val needle = query.trim().lowercase()
            if (needle.isEmpty()) return rates

            return rates.filter { rate ->
                rate.code.lowercase().contains(needle) || rate.name.lowercase().contains(needle)
            }
        }

        fun visibleRates(query: String, visibleCount: Int): List<ExchangeRateUi> {
            val matches = matchingRates(query)
            return if (query.isBlank()) matches.take(visibleCount) else matches
        }

        /** "Show more" is only useful outside a search, where every match is already shown. */
        fun hasMore(query: String, visibleCount: Int): Boolean =
            query.isBlank() && matchingRates("").size > visibleCount
    }
}

/** Fallback options for a pair whose catalogue is not available yet. */
internal fun fallbackCurrencies(baseCurrency: String, quoteCurrency: String): List<CurrencyOption> =
    listOf(baseCurrency, quoteCurrency)
        .distinct()
        .map { code -> CurrencyOption(code = code, name = code) }
        .sortedWith { left, right -> CurrencyPriority.compare(left.code, right.code) }

/** Ensures the selected pair is represented in the picker even while using fallback options. */
internal fun List<CurrencyOption>.includingPair(baseCurrency: String, quoteCurrency: String): List<CurrencyOption> {
    val missing = listOf(baseCurrency, quoteCurrency)
        .distinct()
        .filter { code -> none { option -> option.code == code } }
    if (missing.isEmpty()) return this
    return (this + missing.map { code -> CurrencyOption(code = code, name = code) })
        .sortedWith { left, right -> CurrencyPriority.compare(left.code, right.code) }
}

@Immutable
data class CurrencyOption(val code: String, val name: String)

@Immutable
data class ExchangeRateUi(val code: String, val name: String, val rate: Double, val deltaPct: Double? = null)
