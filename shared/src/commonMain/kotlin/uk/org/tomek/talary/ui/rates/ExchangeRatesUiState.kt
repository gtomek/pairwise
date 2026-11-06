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
    val errorMessage: String? = null,
)

data class ExchangeRateUi(
    val code: String,
    val name: String,
    val rate: Double,
)
