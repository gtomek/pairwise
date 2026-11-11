package uk.org.tomek.talary.ui.rates

import uk.org.tomek.talary.ui.rates.model.CurrencyOption
import uk.org.tomek.talary.ui.rates.model.ExchangeRateUi
import uk.org.tomek.talary.ui.rates.model.ExchangeRatesUiState

/**
 * Shared sample data for the exchange rates previews.
 *
 * Keeping it in one place stops the screen previews from drifting apart.
 *
 * This lives in `commonMain` on purpose: a separate `commonPreview` source set would have to
 * be wired into every target's compilation for a few dozen lines of constants, and Android
 * Studio only discovers previews that compile as part of a main source set. The values are
 * inert data and are not referenced by production composables.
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

internal fun previewExchangeRatesData(
    rates: List<ExchangeRateUi> = previewRates,
    isRefreshing: Boolean = false,
    refreshFailed: Boolean = false,
) = ExchangeRatesUiState.Data(
    baseCurrency = "EUR",
    availableCurrencies = previewCurrencies,
    date = "2026-11-06",
    rates = rates,
    isRefreshing = isRefreshing,
    refreshFailed = refreshFailed,
)
