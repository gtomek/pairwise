package uk.org.tomek.talary.ui.rates

const val DEFAULT_BASE_CURRENCY: String = "PLN"

/**
 * Everything the exchange rates screen needs to render.
 *
 * [rates] is kept while a refresh is in flight, so the list does not flash empty
 * every time the user picks a different base currency.
 */
data class ExchangeRatesUiState(
    val baseCurrency: String = DEFAULT_BASE_CURRENCY,
    val availableBases: List<String> = listOf(DEFAULT_BASE_CURRENCY),
    val date: String? = null,
    val rates: List<ExchangeRateUi> = emptyList(),
    val isLoading: Boolean = true,
    val error: ExchangeRatesError? = null,
)

/**
 * Why the last load produced no rates.
 *
 * The view model reports a typed cause rather than display text, so the message can be
 * resolved against the current locale by the UI instead of being frozen at load time.
 */
enum class ExchangeRatesError {
    LoadFailed,
}

data class ExchangeRateUi(
    val code: String,
    val name: String,
    val rate: Double,
)
