package uk.org.tomek.pairwise.ui.detail

import androidx.compose.runtime.Immutable
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairRate
import uk.org.tomek.pairwise.domain.model.RatePoint
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.domain.rates.RatesError
import uk.org.tomek.pairwise.domain.rates.SeriesStats

/** Loading state of one independently-fetched part of the detail screen. */
@Immutable
sealed interface DetailLoad {
    data object Loading : DetailLoad
    data object Loaded : DetailLoad
    data class Failed(val error: RatesError) : DetailLoad
}

/**
 * Everything the rate detail screen needs.
 *
 * The latest rate and the chart series load independently: the hero can show a rate while
 * the chart reports its own failure, so the two statuses are kept apart.
 */
@Immutable
data class RateDetailUiState(
    val pair: CurrencyPair = CurrencyPair.Default,
    val latest: PairRate? = null,
    val latestStatus: DetailLoad = DetailLoad.Loading,
    val period: ChartPeriod = ChartPeriod.W1,
    val series: List<RatePoint> = emptyList(),
    val stats: SeriesStats? = null,
    val seriesStatus: DetailLoad = DetailLoad.Loading,
    val amount: String = DEFAULT_AMOUNT,
    val tableOpen: Boolean = false,
) {
    val rate: Double?
        get() = latest?.rate

    /** The chart needs at least two points to draw a line. */
    val hasChart: Boolean
        get() = series.size >= 2

    /** The series loaded successfully but has nothing to draw. */
    val seriesEmpty: Boolean
        get() = seriesStatus == DetailLoad.Loaded && !hasChart
}

const val DEFAULT_AMOUNT: String = "100"
