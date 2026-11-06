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

private const val LOAD_ERROR_MESSAGE =
    "Couldn't load exchange rates. Check your connection and try again."

class ExchangeRatesViewModel(
    private val repository: ExchangeRatesRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ExchangeRatesUiState())
    val state: StateFlow<ExchangeRatesUiState> = _state.asStateFlow()

    private var currencyNames: Map<String, String> = emptyMap()
    private var loadJob: Job? = null

    init {
        loadRates(_state.value.baseCurrency)
    }

    fun selectBaseCurrency(code: String) {
        if (code == _state.value.baseCurrency) return
        _state.update { it.copy(baseCurrency = code) }
        loadRates(code)
    }

    fun retry() {
        loadRates(_state.value.baseCurrency)
    }

    private fun loadRates(baseCurrency: String) {
        // A new selection supersedes an in-flight request.
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            if (currencyNames.isEmpty()) {
                repository.getCurrencies()
                    .onSuccess { currencies ->
                        currencyNames = currencies.associate { it.code to it.name }
                        val codes = currencies.map { it.code }.sorted()
                        _state.update {
                            it.copy(availableBases = codes.sortedBy { code -> if (code == baseCurrency) 0 else 1 })
                        }
                    }
            }

            repository.getLatestRates(baseCurrency = baseCurrency)
                .onSuccess { latest ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            date = latest.date,
                            rates = latest.rates
                                .map { (code, rate) ->
                                    ExchangeRateUi(
                                        code = code,
                                        name = currencyNames[code] ?: code,
                                        rate = rate,
                                    )
                                }
                                .sortedBy { rate -> rate.code },
                            errorMessage = null,
                        )
                    }
                }
                .onFailure {
                    _state.update { it.copy(isLoading = false, errorMessage = LOAD_ERROR_MESSAGE) }
                }
        }
    }
}
