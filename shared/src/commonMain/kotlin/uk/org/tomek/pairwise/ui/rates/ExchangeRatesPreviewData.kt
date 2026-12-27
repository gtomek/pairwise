@file:Suppress("MagicNumber")

package uk.org.tomek.pairwise.ui.rates

import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.DEFAULT_BASE_CURRENCY
import uk.org.tomek.pairwise.domain.model.DEFAULT_QUOTE_CURRENCY
import uk.org.tomek.pairwise.ui.rates.model.CurrencyOption
import uk.org.tomek.pairwise.ui.rates.model.ExchangeRateUi
import uk.org.tomek.pairwise.ui.rates.model.ExchangeRatesUiState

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
    CurrencyOption(code = "CHF", name = "Swiss Franc"),
    CurrencyOption(code = "GBP", name = "British Pound"),
    CurrencyOption(code = "PLN", name = "Polish Złoty"),
    CurrencyOption(code = "USD", name = "United States Dollar"),
)

internal val previewRates = listOf(
    ExchangeRateUi(code = "CHF", name = "Swiss Franc", rate = 0.9412, deltaPct = 0.12),
    ExchangeRateUi(code = "GBP", name = "British Pound", rate = 0.8472, deltaPct = -0.12),
    ExchangeRateUi(code = "PLN", name = "Polish Złoty", rate = 4.3121, deltaPct = 1.25),
    ExchangeRateUi(code = "USD", name = "United States Dollar", rate = 1.0874, deltaPct = 0.45),
)

internal fun previewExchangeRatesData(
    rates: List<ExchangeRateUi> = previewRates,
    isRefreshing: Boolean = false,
    refreshFailed: Boolean = false,
    refreshSucceeded: Boolean = false,
) = ExchangeRatesUiState.Data(
    baseCurrency = DEFAULT_BASE_CURRENCY,
    quoteCurrency = DEFAULT_QUOTE_CURRENCY,
    availableCurrencies = previewCurrencies,
    date = LocalDate(2026, 11, 6),
    rates = rates,
    isRefreshing = isRefreshing,
    refreshFailed = refreshFailed,
    refreshSucceeded = refreshSucceeded,
)

internal fun previewExchangeRatesLoading() = ExchangeRatesUiState.Loading(
    baseCurrency = DEFAULT_BASE_CURRENCY,
    quoteCurrency = DEFAULT_QUOTE_CURRENCY,
    availableCurrencies = previewCurrencies,
)

internal fun previewExchangeRatesError() = ExchangeRatesUiState.Error(
    baseCurrency = DEFAULT_BASE_CURRENCY,
    quoteCurrency = DEFAULT_QUOTE_CURRENCY,
    availableCurrencies = previewCurrencies,
)
