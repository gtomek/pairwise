package uk.org.tomek.talary.ui.rates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uk.org.tomek.talary.domain.repository.ExchangeRatesRepository
import uk.org.tomek.talary.ui.rates.model.CurrencyOption
import uk.org.tomek.talary.ui.rates.model.ExchangeRateUi
import uk.org.tomek.talary.ui.rates.model.ExchangeRatesError
import uk.org.tomek.talary.ui.rates.model.ExchangeRatesUiState

class ExchangeRatesViewModel(
    private val repository: ExchangeRatesRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ExchangeRatesUiState())
    val state: StateFlow<ExchangeRatesUiState> = _state.asStateFlow()

    private var currenciesLoaded = false
    private var loadJob: Job? = null

    init {
        loadRates(_state.value.baseCurrency)
    }

    fun selectBaseCurrency(code: String) {
        if (code == _state.value.baseCurrency) return

        // Rates computed against the previous base must not be shown under the new one.
        _state.update {
            it.copy(
                baseCurrency = code,
                rates = emptyList(),
                date = null,
                ratesBaseCurrency = null,
                error = null,
            )
        }
        loadRates(code)
    }

    fun retry() {
        loadRates(_state.value.baseCurrency)
    }

    private fun loadRates(baseCurrency: String) {
        // A new request supersedes an in-flight one.
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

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
                            it.copy(
                                availableCurrencies = options.ifEmpty {
                                    listOf(CurrencyOption(baseCurrency, baseCurrency))
                                },
                            )
                        }
                    }
            }

            repository.getLatestRates(baseCurrency = baseCurrency)
                .onSuccess { latest ->
                    _state.update {
                        val names = it.availableCurrencies.associate { option ->
                            option.code to option.name
                        }
                        it.copy(
                            isLoading = false,
                            date = latest.date,
                            ratesBaseCurrency = baseCurrency,
                            rates = latest.rates
                                .map { (code, rate) ->
                                    ExchangeRateUi(
                                        code = code,
                                        name = names[code] ?: code,
                                        rate = rate,
                                    )
                                }
                                .sortedBy { rate -> rate.code },
                            error = null,
                        )
                    }
                }
                .onFailure {
                    _state.update {
                        // Keep rates only when they belong to the base that just failed to
                        // refresh. Rates for a different base would be misleading, so drop them
                        // and let the screen show its error state instead.
                        val stale = it.ratesBaseCurrency != baseCurrency
                        it.copy(
                            isLoading = false,
                            error = ExchangeRatesError.LoadFailed,
                            rates = if (stale) emptyList() else it.rates,
                            date = if (stale) null else it.date,
                            ratesBaseCurrency = if (stale) null else it.ratesBaseCurrency,
                        )
                    }
                }
        }
    }
}
