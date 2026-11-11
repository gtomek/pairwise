package uk.org.tomek.talary.ui.rates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uk.org.tomek.talary.domain.repository.ExchangeRatesRepository
import uk.org.tomek.talary.ui.rates.model.CurrencyOption
import uk.org.tomek.talary.ui.rates.model.ExchangeRateUi
import uk.org.tomek.talary.ui.rates.model.ExchangeRatesUiState

@Inject
@ContributesIntoMap(AppScope::class)
@ViewModelKey
class ExchangeRatesViewModel(
    private val repository: ExchangeRatesRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<ExchangeRatesUiState>(ExchangeRatesUiState.Loading())
    val state: StateFlow<ExchangeRatesUiState> = _state.asStateFlow()

    private var currenciesLoaded = false
    private var loadJob: Job? = null

    init {
        loadRates(_state.value.baseCurrency)
    }

    fun selectBaseCurrency(code: String) {
        val current = _state.value
        if (code == current.baseCurrency) return

        // Rates computed against the previous base must not be shown under the new one, so the
        // switch replaces the state outright instead of carrying the old list forward.
        _state.value = ExchangeRatesUiState.Loading(
            baseCurrency = code,
            availableCurrencies = current.availableCurrencies,
        )
        loadRates(code)
    }

    fun retry() {
        loadRates(_state.value.baseCurrency)
    }

    private fun loadRates(baseCurrency: String) {
        // A new request supersedes an in-flight one.
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.startLoading() }

            if (!currenciesLoaded) {
                repository.getCurrencies()
                    .onSuccess { currencies ->
                        // An empty list is treated as a valid (if unhelpful) answer so we do
                        // not hammer the endpoint on every retry.
                        currenciesLoaded = true
                        val options = currencies
                            .map { CurrencyOption(code = it.code, name = it.name) }
                            .sortedBy { it.code }
                        _state.update {
                            it.withCurrencies(
                                options.ifEmpty {
                                    listOf(CurrencyOption(baseCurrency, baseCurrency))
                                },
                            )
                        }
                    }
            }

            repository.getLatestRates(baseCurrency = baseCurrency)
                .onSuccess { latest ->
                    _state.update { current ->
                        val names = current.availableCurrencies.associate { option ->
                            option.code to option.name
                        }
                        ExchangeRatesUiState.Data(
                            baseCurrency = baseCurrency,
                            availableCurrencies = current.availableCurrencies,
                            date = latest.date,
                            rates = latest.rates
                                .map { (code, rate) ->
                                    ExchangeRateUi(
                                        code = code,
                                        name = names[code] ?: code,
                                        rate = rate,
                                    )
                                }
                                .sortedBy { rate -> rate.code },
                        )
                    }
                }
                .onFailure {
                    _state.update { current ->
                        when (current) {
                            // Same base by construction, so the last good rates stay visible
                            // with an inline error instead of flashing the full error screen.
                            is ExchangeRatesUiState.Data ->
                                current.copy(isRefreshing = false, refreshFailed = true)

                            is ExchangeRatesUiState.Loading,
                            is ExchangeRatesUiState.Error ->
                                ExchangeRatesUiState.Error(
                                    baseCurrency = baseCurrency,
                                    availableCurrencies = current.availableCurrencies,
                                )
                        }
                    }
                }
        }
    }

    /** Kicks a load off while keeping the data already on screen, if there is any. */
    private fun ExchangeRatesUiState.startLoading(): ExchangeRatesUiState = when (this) {
        is ExchangeRatesUiState.Data -> copy(isRefreshing = true, refreshFailed = false)
        is ExchangeRatesUiState.Loading,
        is ExchangeRatesUiState.Error -> ExchangeRatesUiState.Loading(
            baseCurrency = baseCurrency,
            availableCurrencies = availableCurrencies,
        )
    }

    private fun ExchangeRatesUiState.withCurrencies(
        currencies: List<CurrencyOption>,
    ): ExchangeRatesUiState = when (this) {
        is ExchangeRatesUiState.Loading -> copy(availableCurrencies = currencies)
        is ExchangeRatesUiState.Error -> copy(availableCurrencies = currencies)
        is ExchangeRatesUiState.Data -> copy(availableCurrencies = currencies)
    }
}
