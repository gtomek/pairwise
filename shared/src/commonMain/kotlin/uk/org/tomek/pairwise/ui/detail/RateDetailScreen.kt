package uk.org.tomek.pairwise.ui.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.domain.rates.RatesError
import uk.org.tomek.pairwise.resources.Res
import uk.org.tomek.pairwise.resources.chart_empty
import uk.org.tomek.pairwise.resources.chart_loading
import uk.org.tomek.pairwise.resources.common_swap
import uk.org.tomek.pairwise.resources.detail_back
import uk.org.tomek.pairwise.resources.method_note
import uk.org.tomek.pairwise.resources.period_past_five_years
import uk.org.tomek.pairwise.resources.period_past_month
import uk.org.tomek.pairwise.resources.period_past_three_months
import uk.org.tomek.pairwise.resources.period_past_week
import uk.org.tomek.pairwise.resources.period_past_year
import uk.org.tomek.pairwise.resources.sheet_open_pair
import uk.org.tomek.pairwise.ui.components.DetailAppBar
import uk.org.tomek.pairwise.ui.components.message
import uk.org.tomek.pairwise.ui.components.rememberLiveStatusState
import uk.org.tomek.pairwise.ui.format.rememberAppLocale
import uk.org.tomek.pairwise.ui.format.rememberMonthNames
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import uk.org.tomek.pairwise.ui.theme.PairwiseType

/**
 * Stateful entry point: resolves the view model and hands its state to the stateless screen.
 *
 * The view model is a parameter so callers, previews and tests can supply their own instance;
 * the default resolves it from the app's Metro graph.
 */
@Composable
fun RateDetailScreen(
    deltaPct: Double?,
    baseName: String,
    quoteName: String,
    onBack: (() -> Unit)?,
    onSwap: () -> Unit,
    onOpenPair: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RateDetailViewModel = metroViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    DisposableEffect(viewModel) {
        viewModel.setActive(true)
        onDispose { viewModel.setActive(false) }
    }

    RateDetailScreen(
        state = state,
        deltaPct = deltaPct,
        baseName = baseName,
        quoteName = quoteName,
        onBack = onBack,
        onSwap = onSwap,
        onOpenPair = onOpenPair,
        onPeriodChange = viewModel::selectPeriod,
        onRetry = viewModel::retry,
        onAmountChange = viewModel::onAmountChange,
        onTableToggle = viewModel::toggleTable,
        modifier = modifier,
    )
}

/** Stateless detail UI, previewable without the app graph. */
private val DETAIL_MAX_WIDTH = 720.dp

@Composable
internal fun RateDetailScreen(
    state: RateDetailUiState,
    deltaPct: Double?,
    baseName: String,
    quoteName: String,
    onBack: (() -> Unit)?,
    onSwap: () -> Unit,
    onOpenPair: () -> Unit,
    onPeriodChange: (ChartPeriod) -> Unit,
    onRetry: () -> Unit,
    onAmountChange: (String) -> Unit,
    onTableToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPairwiseColors.current
    val locale = rememberAppLocale()
    val months = rememberMonthNames()
    val periodTitle = state.period.title()

    val chartLoadingAnnouncement = if (state.seriesStatus is DetailLoad.Loading) {
        stringResource(Res.string.chart_loading)
    } else {
        null
    }
    val chartLoadingStatus = rememberLiveStatusState(chartLoadingAnnouncement)

    val chartErrorAnnouncement = when (val series = state.seriesStatus) {
        is DetailLoad.Failed -> series.error.message()
        else -> null
    }
    val chartErrorStatus = rememberLiveStatusState(chartErrorAnnouncement)

    val chartEmptyAnnouncement = if (
        state.seriesStatus !is DetailLoad.Loading &&
        state.seriesStatus !is DetailLoad.Failed &&
        !state.hasChart
    ) {
        stringResource(Res.string.chart_empty)
    } else {
        null
    }
    val chartEmptyStatus = rememberLiveStatusState(chartEmptyAnnouncement)

    val convertStatusAnnouncement = convertStatusMessage(state.amount)
    val convertStatus = rememberLiveStatusState(convertStatusAnnouncement)

    Box(
        modifier = modifier.fillMaxSize().testTag(TestTags.DETAIL_SCREEN),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(modifier = Modifier.widthIn(max = DETAIL_MAX_WIDTH).fillMaxSize()) {
            DetailAppBar(
                pair = state.pair,
                onBack = onBack,
                onSwap = onSwap,
                onOpenPair = onOpenPair,
                backLabel = stringResource(Res.string.detail_back),
                swapLabel = stringResource(Res.string.common_swap),
                pairLabel = stringResource(Res.string.sheet_open_pair),
            )

            LazyColumn(
                modifier = Modifier.weight(1f).testTag(TestTags.DETAIL_LIST),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                item {
                    DetailHero(
                        state = state,
                        deltaPct = deltaPct,
                        baseName = baseName,
                        quoteName = quoteName,
                        locale = locale,
                        months = months,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 3.dp),
                    )
                }
                item {
                    PeriodControl(
                        selected = state.period,
                        onSelect = onPeriodChange,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
                    )
                }
                item {
                    ChartCard(
                        state = state,
                        periodTitle = periodTitle,
                        locale = locale,
                        months = months,
                        onRetry = onRetry,
                        modifier = Modifier
                            .padding(start = 16.dp, end = 16.dp, top = 16.dp)
                            .testTag(TestTags.DETAIL_CHART),
                        loadingStatusState = chartLoadingStatus,
                        errorStatusState = chartErrorStatus,
                        emptyStatusState = chartEmptyStatus,
                    )
                }
                item {
                    StatsBlock(
                        stats = state.stats,
                        periodTitle = periodTitle,
                        locale = locale,
                        months = months,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
                    )
                }
                item {
                    ConvertBlock(
                        state = state,
                        locale = locale,
                        onAmountChange = onAmountChange,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
                        statusState = convertStatus,
                    )
                }
                item {
                    TableBlock(
                        state = state,
                        periodTitle = periodTitle,
                        locale = locale,
                        months = months,
                        onToggle = onTableToggle,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
                    )
                }
                item {
                    Text(
                        text = stringResource(Res.string.method_note),
                        style = PairwiseType.BodySmall,
                        color = colors.muted,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ChartPeriod.title(): String = when (this) {
    ChartPeriod.W1 -> stringResource(Res.string.period_past_week)
    ChartPeriod.M1 -> stringResource(Res.string.period_past_month)
    ChartPeriod.M3 -> stringResource(Res.string.period_past_three_months)
    ChartPeriod.Y1 -> stringResource(Res.string.period_past_year)
    ChartPeriod.Y5 -> stringResource(Res.string.period_past_five_years)
}

@Preview(name = "Detail – Light", widthDp = 420, heightDp = 940)
@PreviewFontScale
@Composable
private fun RateDetailLightPreview() {
    PairwiseTheme(darkTheme = false) {
        Surface(color = LocalPairwiseColors.current.background) {
            RateDetailScreen(
                state = previewDetailState(),
                deltaPct = -0.55,
                baseName = "Euro",
                quoteName = "Swiss Franc",
                onBack = {},
                onSwap = {},
                onOpenPair = {},
                onPeriodChange = {},
                onRetry = {},
                onAmountChange = {},
                onTableToggle = {},
            )
        }
    }
}

@Preview(name = "Detail – Dark", widthDp = 420, heightDp = 940)
@PreviewFontScale
@Composable
private fun RateDetailDarkPreview() {
    PairwiseTheme(darkTheme = true) {
        Surface(color = LocalPairwiseColors.current.background) {
            RateDetailScreen(
                state = previewDetailState(),
                deltaPct = 0.32,
                baseName = "Euro",
                quoteName = "Swiss Franc",
                onBack = {},
                onSwap = {},
                onOpenPair = {},
                onPeriodChange = {},
                onRetry = {},
                onAmountChange = {},
                onTableToggle = {},
            )
        }
    }
}

@Preview(name = "Detail – Loading", widthDp = 420, heightDp = 940)
@PreviewFontScale
@Composable
private fun RateDetailLoadingPreview() {
    PairwiseTheme {
        Surface(color = LocalPairwiseColors.current.background) {
            RateDetailScreen(
                state = previewDetailState(
                    latestStatus = DetailLoad.Loading,
                    seriesStatus = DetailLoad.Loading,
                ).copy(latest = null, series = emptyList(), stats = null),
                deltaPct = null,
                baseName = "Euro",
                quoteName = "Swiss Franc",
                onBack = {},
                onSwap = {},
                onOpenPair = {},
                onPeriodChange = {},
                onRetry = {},
                onAmountChange = {},
                onTableToggle = {},
            )
        }
    }
}

@Preview(name = "Detail – Error", widthDp = 420, heightDp = 940)
@PreviewFontScale
@Composable
private fun RateDetailErrorPreview() {
    PairwiseTheme {
        Surface(color = LocalPairwiseColors.current.background) {
            RateDetailScreen(
                state = previewDetailState(
                    latestStatus = DetailLoad.Failed(RatesError.Network),
                    seriesStatus = DetailLoad.Failed(RatesError.Network),
                ).copy(latest = null, series = emptyList(), stats = null),
                deltaPct = null,
                baseName = "Euro",
                quoteName = "Swiss Franc",
                onBack = {},
                onSwap = {},
                onOpenPair = {},
                onPeriodChange = {},
                onRetry = {},
                onAmountChange = {},
                onTableToggle = {},
            )
        }
    }
}

@Preview(name = "Detail – Empty chart", widthDp = 420, heightDp = 940)
@PreviewFontScale
@Composable
private fun RateDetailEmptyChartPreview() {
    PairwiseTheme {
        Surface(color = LocalPairwiseColors.current.background) {
            RateDetailScreen(
                state = previewDetailState(series = emptyList()),
                deltaPct = 0.0,
                baseName = "Euro",
                quoteName = "Euro",
                onBack = {},
                onSwap = {},
                onOpenPair = {},
                onPeriodChange = {},
                onRetry = {},
                onAmountChange = {},
                onTableToggle = {},
            )
        }
    }
}
