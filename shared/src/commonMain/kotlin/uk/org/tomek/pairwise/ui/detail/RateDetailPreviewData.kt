@file:Suppress("MagicNumber")

package uk.org.tomek.pairwise.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairRate
import uk.org.tomek.pairwise.domain.model.RatePoint
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.domain.rates.SeriesStatsCalculator
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme

/**
 * Shared sample data for the detail previews.
 *
 * Lives in `commonMain` for the same reason as [uk.org.tomek.pairwise.ui.rates.previewCurrencies]:
 * a preview-only source set would have to be wired into every target, and Android Studio only
 * discovers previews that compile with a main source set. The values are inert.
 */
internal val previewDetailSeries: List<RatePoint> = listOf(
    RatePoint(LocalDate(2026, 10, 6), 0.9180),
    RatePoint(LocalDate(2026, 10, 9), 0.9215),
    RatePoint(LocalDate(2026, 10, 13), 0.9162),
    RatePoint(LocalDate(2026, 10, 16), 0.9240),
    RatePoint(LocalDate(2026, 10, 20), 0.9291),
    RatePoint(LocalDate(2026, 10, 23), 0.9255),
    RatePoint(LocalDate(2026, 10, 27), 0.9308),
    RatePoint(LocalDate(2026, 10, 30), 0.9344),
    RatePoint(LocalDate(2026, 11, 3), 0.9301),
    RatePoint(LocalDate(2026, 11, 6), 0.9231),
)

internal fun previewDetailState(
    pair: CurrencyPair = CurrencyPair("EUR", "CHF"),
    latestStatus: DetailLoad = DetailLoad.Loaded,
    seriesStatus: DetailLoad = DetailLoad.Loaded,
    period: ChartPeriod = ChartPeriod.W1,
    amount: String = DEFAULT_AMOUNT,
    tableOpen: Boolean = false,
    series: List<RatePoint> = previewDetailSeries,
): RateDetailUiState = RateDetailUiState(
    pair = pair,
    latest = PairRate(
        base = pair.base,
        quote = pair.quote,
        date = LocalDate(2026, 11, 12),
        rate = 0.92322,
    ),
    latestStatus = latestStatus,
    period = period,
    series = series,
    stats = SeriesStatsCalculator.calculate(series),
    seriesStatus = seriesStatus,
    amount = amount,
    tableOpen = tableOpen,
)

@Composable
internal fun DetailPreviewScaffold(content: @Composable () -> Unit) {
    PairwiseTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LocalPairwiseColors.current.background)
                .padding(16.dp),
        ) {
            content()
        }
    }
}
