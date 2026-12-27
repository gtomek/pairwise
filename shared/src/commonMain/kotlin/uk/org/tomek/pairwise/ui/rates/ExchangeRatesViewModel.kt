package uk.org.tomek.pairwise.ui.rates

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
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.rates.CurrencyPriority
import uk.org.tomek.pairwise.domain.repository.ExchangeRatesRepository
import uk.org.tomek.pairwise.ui.rates.model.CurrencyOption
import uk.org.tomek.pairwise.ui.rates.model.ExchangeRateUi
import uk.org.tomek.pairwise.ui.rates.model.ExchangeRatesUiState
import uk.org.tomek.pairwise.ui.rates.model.includingPair
import uk.org.tomek.pairwise.ui.selection.SelectedPair

@Inject
@ContributesIntoMap(AppScope::class)
@ViewModelKey
class ExchangeRatesViewModel(private val repository: ExchangeRatesRepository, private val selectedPair: SelectedPair) :
    ViewModel() {

    /** The pair to start on, taken from the shared selection so the first request quotes it. */
    private val restoredPair: CurrencyPair = selectedPair.current

    private val _state = MutableStateFlow<ExchangeRatesUiState>(
        ExchangeRatesUiState.Loading(
            baseCurrency = restoredPair.base,
            quoteCurrency = restoredPair.quote,
        ),
    )
    val state: StateFlow<ExchangeRatesUiState> = _state.asStateFlow()

    private val selectedPairRegistration = selectedPair.observe(::onSelectedPairChanged)

    private var currenciesLoaded = false
    private var currenciesJob: Job? = null
    private var loadJob: Job? = null

    init {
        loadBoard(restoredPair.base)
    }

    override fun onCleared() {
        selectedPairRegistration()
        super.onCleared()
    }

    /** Chooses only the base side of the pair; the quote stays where it is. */
    fun selectBaseCurrency(code: String) {
        selectPair(base = code, quote = _state.value.quoteCurrency)
    }

    /** Chooses only the quote side of the pair; the board is already quoted in the base. */
    fun selectQuote(code: String) {
        selectPair(base = _state.value.baseCurrency, quote = code)
    }

    /**
     * Changes the pair, refetching only when the base changes.
     *
     * The latest-rates payload is quoted in the base, so swapping the quote needs no
     * network call; swapping the base does.
     */
    fun selectPair(base: String, quote: String) {
        selectedPair.select(CurrencyPair(base = base, quote = quote))
    }

    private fun onSelectedPairChanged(pair: CurrencyPair) {
        val current = _state.value
        if (pair.base == current.baseCurrency && pair.quote == current.quoteCurrency) return

        if (pair.base == current.baseCurrency) {
            _state.value = current.withPair(base = pair.base, quote = pair.quote)
            return
        }

        // Rates computed against the previous base must not be shown under the new one, so the
        // switch replaces the state outright instead of carrying the old list forward.
        _state.value = ExchangeRatesUiState.Loading(
            baseCurrency = pair.base,
            quoteCurrency = pair.quote,
            availableCurrencies = current.availableCurrencies,
        )
        loadBoard(pair.base)
    }

    fun swapPair() {
        val current = _state.value
        if (current.baseCurrency == current.quoteCurrency) return
        selectPair(base = current.quoteCurrency, quote = current.baseCurrency)
    }

    fun retry() {
        loadBoard(_state.value.baseCurrency)
    }

    /** Reloads while keeping the data already on screen, if there is any. */
    fun refresh() {
        loadBoard(_state.value.baseCurrency)
    }

    private fun loadBoard(baseCurrency: String) {
        // Rates and currency metadata are independent: a slow catalogue must not hide usable
        // rates, and rows can start with ISO-code labels.
        if (!currenciesLoaded && currenciesJob?.isActive != true) {
            currenciesJob = viewModelScope.launch {
                loadCurrenciesIfNeeded()
            }
        }

        // A new request supersedes an in-flight one.
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.startLoading() }
            loadRates(baseCurrency)
        }
    }

    private suspend fun loadCurrenciesIfNeeded() {
        if (currenciesLoaded) return

        repository.getCurrencies()
            .onSuccess { currencies ->
                // An empty list is treated as a valid (if unhelpful) answer so we do
                // not hammer the endpoint on every retry.
                currenciesLoaded = true
                val options = currencies
                    .map { CurrencyOption(code = it.code, name = it.name) }
                    .sortedWith { left, right -> CurrencyPriority.compare(left.code, right.code) }
                _state.update { it.withCurrencies(options) }
            }
    }

    private suspend fun loadRates(baseCurrency: String) {
        repository.getBoard(baseCurrency)
            .onSuccess { board ->
                _state.update { current ->
                    // A response for a base the user has already left must not overwrite
                    // the rates on screen.
                    if (current.baseCurrency != baseCurrency) return@update current

                    val names = current.availableCurrencies.associate { option ->
                        option.code to option.name
                    }
                    ExchangeRatesUiState.Data(
                        baseCurrency = baseCurrency,
                        quoteCurrency = current.quoteCurrency,
                        availableCurrencies = current.availableCurrencies,
                        date = board.maxOfOrNull { it.date },
                        rates = board
                            .filter { it.code != baseCurrency }
                            .map { row ->
                                ExchangeRateUi(
                                    code = row.code,
                                    name = names[row.code] ?: row.code,
                                    rate = row.rate,
                                    deltaPct = row.deltaPct,
                                )
                            },
                        refreshSucceeded = current is ExchangeRatesUiState.Data && current.isRefreshing,
                    )
                }
            }
            .onFailure {
                _state.update { current ->
                    if (current.baseCurrency != baseCurrency) return@update current

                    when (current) {
                        // Same base by construction, so the last good rates stay visible
                        // with an inline error instead of flashing the full error screen.
                        is ExchangeRatesUiState.Data ->
                            current.copy(isRefreshing = false, refreshFailed = true, refreshSucceeded = false)

                        is ExchangeRatesUiState.Loading,
                        is ExchangeRatesUiState.Error,
                        ->
                            ExchangeRatesUiState.Error(
                                baseCurrency = baseCurrency,
                                quoteCurrency = current.quoteCurrency,
                                availableCurrencies = current.availableCurrencies,
                            )
                    }
                }
            }
    }
}

/** Kicks a load off while keeping the data already on screen, if there is any. */
private fun ExchangeRatesUiState.startLoading(): ExchangeRatesUiState = when (this) {
    is ExchangeRatesUiState.Data -> copy(
        isRefreshing = true,
        refreshFailed = false,
        refreshSucceeded = false,
    )

    is ExchangeRatesUiState.Loading,
    is ExchangeRatesUiState.Error,
    -> ExchangeRatesUiState.Loading(
        baseCurrency = baseCurrency,
        quoteCurrency = quoteCurrency,
        availableCurrencies = availableCurrencies,
    )
}

private fun ExchangeRatesUiState.withCurrencies(currencies: List<CurrencyOption>): ExchangeRatesUiState {
    val ensured = currencies.includingPair(baseCurrency, quoteCurrency)
    return when (this) {
        is ExchangeRatesUiState.Loading -> copy(availableCurrencies = ensured)

        is ExchangeRatesUiState.Error -> copy(availableCurrencies = ensured)

        is ExchangeRatesUiState.Data -> {
            val names = ensured.associate { it.code to it.name }
            copy(
                availableCurrencies = ensured,
                rates = rates.map { rate -> rate.copy(name = names[rate.code] ?: rate.name) },
            )
        }
    }
}

private fun ExchangeRatesUiState.withPair(base: String, quote: String): ExchangeRatesUiState {
    val currencies = availableCurrencies.includingPair(base, quote)
    return when (this) {
        is ExchangeRatesUiState.Loading ->
            copy(baseCurrency = base, quoteCurrency = quote, availableCurrencies = currencies)

        is ExchangeRatesUiState.Error ->
            copy(baseCurrency = base, quoteCurrency = quote, availableCurrencies = currencies)

        is ExchangeRatesUiState.Data ->
            copy(baseCurrency = base, quoteCurrency = quote, availableCurrencies = currencies)
    }
}
