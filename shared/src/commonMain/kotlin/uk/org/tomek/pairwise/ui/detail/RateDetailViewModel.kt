package uk.org.tomek.pairwise.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairRate
import uk.org.tomek.pairwise.domain.model.RatePoint
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.domain.rates.RatesError
import uk.org.tomek.pairwise.domain.rates.SeriesStatsCalculator
import uk.org.tomek.pairwise.domain.rates.asRatesError
import uk.org.tomek.pairwise.domain.rates.windowEndingAt
import uk.org.tomek.pairwise.domain.repository.ExchangeRatesRepository
import uk.org.tomek.pairwise.ui.selection.SelectedPair
import kotlin.time.Clock

@Inject
@ContributesIntoMap(AppScope::class)
@ViewModelKey
class RateDetailViewModel(private val repository: ExchangeRatesRepository, selectedPair: SelectedPair) : ViewModel() {

    private val _state = MutableStateFlow(RateDetailUiState(pair = selectedPair.current))
    val state: StateFlow<RateDetailUiState> = _state.asStateFlow()

    private val selectedPairRegistration = selectedPair.observe(::onSelectedPairChanged)

    private var latestJob: Job? = null
    private var seriesJob: Job? = null
    private var attached = false
    private var loadedPair: CurrencyPair? = null

    override fun onCleared() {
        selectedPairRegistration()
        super.onCleared()
    }

    /**
     * Marks the detail destination visible. Loads the selected pair the first time; reopening
     * the same pair keeps its controls and loaded data.
     */
    fun setActive(active: Boolean) {
        attached = active
        if (!active) return
        val pair = _state.value.pair
        if (loadedPair == pair) return
        loadedPair = pair
        cancelRequests()
        load(pair)
    }

    private fun onSelectedPairChanged(pair: CurrencyPair) {
        if (_state.value.pair == pair) return
        cancelRequests()
        _state.update { it.forPair(pair) }
        loadedPair = null
        if (attached) {
            loadedPair = pair
            load(pair)
        }
    }

    fun selectPeriod(period: ChartPeriod) {
        if (period == _state.value.period) return
        // Only the chart belongs to the period. Cancelling the latest-rate request here
        // would leave its status stuck on Loading until the next retry.
        seriesJob?.cancel()
        _state.update {
            it.copy(
                period = period,
                series = emptyList(),
                stats = null,
                seriesStatus = DetailLoad.Loading,
            )
        }
        loadSeries(_state.value.pair, period, _state.value.latest?.date)
    }

    fun retry() {
        cancelRequests()
        _state.update {
            it.copy(
                latest = null,
                latestStatus = DetailLoad.Loading,
                series = emptyList(),
                stats = null,
                seriesStatus = DetailLoad.Loading,
            )
        }
        load(_state.value.pair)
    }

    fun onAmountChange(amount: String) {
        _state.update { it.copy(amount = amount) }
    }

    fun toggleTable() {
        _state.update { it.copy(tableOpen = !it.tableOpen) }
    }

    private fun cancelRequests() {
        latestJob?.cancel()
        seriesJob?.cancel()
    }

    private fun load(pair: CurrencyPair) {
        latestJob = viewModelScope.launch {
            if (pair.base == pair.quote) {
                // A currency against itself needs no request and cannot fail.
                val latest = PairRate(
                    base = pair.base,
                    quote = pair.quote,
                    date = Clock.System.todayIn(TimeZone.currentSystemDefault()),
                    rate = 1.0,
                )
                _state.update {
                    it.copy(latest = latest, latestStatus = DetailLoad.Loaded)
                }
                loadSeries(pair, _state.value.period, latest.date)
                return@launch
            }

            val result = repository.getRate(pair.base, pair.quote)
            ensureActive()

            val latest = result.getOrNull()
            if (latest == null) {
                // Without the latest rate the chart has no end date and the two requests
                // would fail together anyway, so report the failure once.
                val error = result.exceptionOrNull().toRatesError()
                _state.update {
                    it.copy(
                        latest = null,
                        latestStatus = DetailLoad.Failed(error),
                        series = emptyList(),
                        stats = null,
                        seriesStatus = DetailLoad.Failed(error),
                    )
                }
                return@launch
            }

            _state.update { it.copy(latest = latest, latestStatus = DetailLoad.Loaded) }
            loadSeries(pair, _state.value.period, latest.date)
        }
    }

    private fun loadSeries(pair: CurrencyPair, period: ChartPeriod, endDate: LocalDate? = null) {
        val end = endDate ?: _state.value.latest?.date ?: Clock.System.todayIn(TimeZone.currentSystemDefault())

        seriesJob?.cancel()
        seriesJob = viewModelScope.launch {
            if (pair.base == pair.quote) {
                // A currency against itself is a flat line; no request can improve on that.
                val window = period.windowEndingAt(end)
                applySeries(
                    listOf(
                        RatePoint(window.start, 1.0),
                        RatePoint(window.end, 1.0),
                    ),
                )
                return@launch
            }

            val result = repository.getSeries(pair.base, pair.quote, period, end)
            ensureActive()

            val points = result.getOrNull()
            if (points != null) {
                applySeries(points)
            } else {
                _state.update {
                    it.copy(
                        series = emptyList(),
                        stats = null,
                        seriesStatus = DetailLoad.Failed(result.exceptionOrNull().toRatesError()),
                    )
                }
            }
        }
    }

    private fun applySeries(points: List<RatePoint>) {
        _state.update {
            it.copy(
                series = points,
                stats = SeriesStatsCalculator.calculate(points),
                seriesStatus = DetailLoad.Loaded,
            )
        }
    }
}

private fun Throwable?.toRatesError(): RatesError = this?.asRatesError() ?: RatesError.Unknown
