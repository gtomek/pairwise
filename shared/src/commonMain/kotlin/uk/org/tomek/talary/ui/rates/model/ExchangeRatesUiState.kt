package uk.org.tomek.talary.ui.rates.model

import androidx.compose.runtime.Immutable

const val DEFAULT_BASE_CURRENCY: String = "EUR"

/**
 * Everything the exchange rates screen needs to render.
 *
 * [rates] is kept while a manual refresh is in flight, so the list does not flash empty
 * every time the user taps Refresh. Switching the base currency clears [rates] first,
 * because rates computed against the old base must never be shown under the new one.
 * [ratesBaseCurrency] records which base the current [rates] belong to.
 */
@Immutable
data class ExchangeRatesUiState(
    val baseCurrency: String = DEFAULT_BASE_CURRENCY,
    val availableCurrencies: List<CurrencyOption> = listOf(
        CurrencyOption(code = DEFAULT_BASE_CURRENCY, name = DEFAULT_BASE_CURRENCY),
    ),
    val date: String? = null,
    val rates: List<ExchangeRateUi> = emptyList(),
    val ratesBaseCurrency: String? = null,
    val isLoading: Boolean = true,
    val error: ExchangeRatesError? = null,
) {
    /** Name of the selected base currency, used by the picker button. */
    val baseCurrencyName: String
        get() = availableCurrencies.firstOrNull { it.code == baseCurrency }?.name ?: baseCurrency
}

/**
 * Why the last load produced no rates.
 *
 * The view model reports a typed cause rather than display text, so the message can be
 * resolved against the current locale by the UI instead of being frozen at load time.
 */
enum class ExchangeRatesError {
    LoadFailed,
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
