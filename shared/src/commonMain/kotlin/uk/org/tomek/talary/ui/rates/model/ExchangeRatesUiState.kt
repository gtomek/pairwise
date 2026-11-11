package uk.org.tomek.talary.ui.rates.model

import androidx.compose.runtime.Immutable

const val DEFAULT_BASE_CURRENCY: String = "EUR"

/**
 * Everything the exchange rates screen needs to render, as three mutually exclusive states.
 *
 * The state type is the source of truth: rates exist only in [Data], so they can never outlive
 * the base currency they were fetched for, and there is no legal "loading plus error plus stale
 * rates" combination for the screen to guard against.
 */
@Immutable
sealed interface ExchangeRatesUiState {
    val baseCurrency: String
    val availableCurrencies: List<CurrencyOption>

    /** Name of the selected base currency, used by the picker button. */
    val baseCurrencyName: String
        get() = availableCurrencies.firstOrNull { it.code == baseCurrency }?.name ?: baseCurrency

    /** True while a request is in flight, including a refresh that still shows [Data]. */
    val isBusy: Boolean

    /** First load, or a base switch, with nothing to show yet. */
    @Immutable
    data class Loading(
        override val baseCurrency: String = DEFAULT_BASE_CURRENCY,
        override val availableCurrencies: List<CurrencyOption> = listOf(
            CurrencyOption(code = DEFAULT_BASE_CURRENCY, name = DEFAULT_BASE_CURRENCY),
        ),
    ) : ExchangeRatesUiState {
        override val isBusy: Boolean get() = true
    }

    /** The last load failed and there are no rates for the selected base. */
    @Immutable
    data class Error(
        override val baseCurrency: String,
        override val availableCurrencies: List<CurrencyOption>,
    ) : ExchangeRatesUiState {
        override val isBusy: Boolean get() = false
    }

    /**
     * Rates for the selected base.
     *
     * [rates] is kept while a manual refresh is in flight, so the list does not flash empty
     * every time the user taps Refresh. A failed refresh sets [refreshFailed] instead of
     * discarding the last good rates.
     */
    @Immutable
    data class Data(
        override val baseCurrency: String,
        override val availableCurrencies: List<CurrencyOption>,
        val date: String?,
        val rates: List<ExchangeRateUi>,
        val isRefreshing: Boolean = false,
        val refreshFailed: Boolean = false,
    ) : ExchangeRatesUiState {
        override val isBusy: Boolean get() = isRefreshing
    }
}

@Immutable
data class CurrencyOption(
    val code: String,
    val name: String,
)

@Immutable
data class ExchangeRateUi(
    val code: String,
    val name: String,
    val rate: Double,
)
