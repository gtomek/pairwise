package uk.org.tomek.talary.ui.rates

import uk.org.tomek.talary.ui.rates.model.CurrencyOption
import uk.org.tomek.talary.ui.rates.model.ExchangeRateUi
import uk.org.tomek.talary.ui.rates.model.ExchangeRatesError
import uk.org.tomek.talary.ui.rates.model.ExchangeRatesUiState

/**
 * Shared sample data for the exchange rates previews.
 *
 * Keeping it in one place stops the screen previews from drifting apart.
 */
internal val previewCurrencies = listOf(
    CurrencyOption(code = "EUR", name = "Euro"),
    CurrencyOption(code = "GBP", name = "British Pound"),
    CurrencyOption(code = "PLN", name = "Polish Złoty"),
    CurrencyOption(code = "USD", name = "United States Dollar"),
)

internal val previewRates = listOf(
    ExchangeRateUi(code = "GBP", name = "British Pound", rate = 0.8472),
    ExchangeRateUi(code = "PLN", name = "Polish Złoty", rate = 4.3121),
    ExchangeRateUi(code = "USD", name = "United States Dollar", rate = 1.0874),
)

internal fun previewExchangeRatesState(
    rates: List<ExchangeRateUi> = previewRates,
    error: ExchangeRatesError? = null,
) = ExchangeRatesUiState(
    baseCurrency = "EUR",
    availableCurrencies = previewCurrencies,
    date = "2026-11-06",
    rates = rates,
    ratesBaseCurrency = "EUR",
    isLoading = false,
    error = error,
)
