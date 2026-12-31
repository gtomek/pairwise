package uk.org.tomek.pairwise.ui.detail

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.domain.rates.RatesError
import uk.org.tomek.pairwise.resources.Res
import uk.org.tomek.pairwise.resources.chart_empty
import uk.org.tomek.pairwise.resources.chart_help
import uk.org.tomek.pairwise.resources.chart_loading
import uk.org.tomek.pairwise.resources.chart_note_daily
import uk.org.tomek.pairwise.resources.chart_note_monthly
import uk.org.tomek.pairwise.resources.chart_note_weekly
import uk.org.tomek.pairwise.resources.chart_summary
import uk.org.tomek.pairwise.resources.chart_unavailable
import uk.org.tomek.pairwise.resources.common_retry
import uk.org.tomek.pairwise.resources.detail_chart_title
import uk.org.tomek.pairwise.ui.components.LiveStatusState
import uk.org.tomek.pairwise.ui.components.LiveStatusText
import uk.org.tomek.pairwise.ui.components.message
import uk.org.tomek.pairwise.ui.format.AppLocale
import uk.org.tomek.pairwise.ui.format.MonthNames
import uk.org.tomek.pairwise.ui.format.rememberAppLocale
import uk.org.tomek.pairwise.ui.format.rememberMonthNames
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseType

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ChartCard(
    state: RateDetailUiState,
    periodTitle: String,
    locale: AppLocale,
    months: MonthNames,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    loadingStatusState: LiveStatusState? = null,
    errorStatusState: LiveStatusState? = null,
    emptyStatusState: LiveStatusState? = null,
) {
    val colors = LocalPairwiseColors.current
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.line, shape)
            .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 10.dp),
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = stringResource(
                    Res.string.detail_chart_title,
                    state.pair.base,
                    state.pair.quote,
                    periodTitle,
                ),
                style = PairwiseType.ChartTitle,
                color = colors.ink,
            )
            val loadingNote = state.seriesStatus is DetailLoad.Loading
            LiveStatusText(
                text = chartNote(state),
                mode = LiveRegionMode.Polite.takeIf { loadingNote },
                state = loadingStatusState,
                style = PairwiseType.ChartNote,
                color = colors.muted,
                textAlign = TextAlign.End,
                modifier = if (loadingNote) {
                    Modifier.testTag(TestTags.DETAIL_CHART_LOADING_STATUS)
                } else {
                    Modifier
                },
            )
        }

        Spacer(Modifier.height(8.dp))
        val hasLoadedChart = state.seriesStatus !is DetailLoad.Loading &&
            state.seriesStatus !is DetailLoad.Failed &&
            state.hasChart
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (hasLoadedChart) Modifier else Modifier.heightIn(min = 222.dp)),
            contentAlignment = Alignment.Center,
        ) {
            when {
                state.seriesStatus is DetailLoad.Loading -> ChartSkeleton()

                state.seriesStatus is DetailLoad.Failed -> ChartMessage(
                    text = state.seriesStatus.error.message(),
                    onRetry = onRetry,
                    statusState = errorStatusState,
                )

                !state.hasChart -> LiveStatusText(
                    text = stringResource(Res.string.chart_empty),
                    mode = LiveRegionMode.Polite,
                    state = emptyStatusState,
                    style = PairwiseType.Body,
                    color = colors.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag(TestTags.DETAIL_CHART_EMPTY_STATUS),
                )

                else -> RateChart(
                    points = state.series,
                    pair = state.pair,
                    period = state.period,
                    locale = locale,
                    months = months,
                    helpText = stringResource(Res.string.chart_help),
                    summaryText = stringResource(
                        Res.string.chart_summary,
                        state.pair.base,
                        state.pair.quote,
                        periodTitle,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(TestTags.DETAIL_CHART_PLOT),
                )
            }
        }
    }
}

@Composable
private fun chartNote(state: RateDetailUiState): String = when {
    state.seriesStatus is DetailLoad.Loading -> stringResource(Res.string.chart_loading)

    state.seriesStatus is DetailLoad.Failed -> stringResource(Res.string.chart_unavailable)

    !state.hasChart -> stringResource(Res.string.chart_empty)

    else -> {
        val count = state.series.size
        when (state.period) {
            ChartPeriod.Y1 -> pluralStringResource(Res.plurals.chart_note_weekly, count, count)
            ChartPeriod.Y5 -> pluralStringResource(Res.plurals.chart_note_monthly, count, count)
            else -> pluralStringResource(Res.plurals.chart_note_daily, count, count)
        }
    }
}

@Composable
private fun ChartSkeleton() {
    val colors = LocalPairwiseColors.current
    val transition = rememberInfiniteTransition(label = "chart-skeleton")
    val pulse by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "chart-skeleton-pulse",
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
    ) {
        listOf(0.70f, 0.96f, 0.82f).forEach { fraction ->
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(9.dp)
                    .alpha(pulse)
                    .background(colors.skeleton, RoundedCornerShape(5.dp)),
            )
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun ChartMessage(text: String, onRetry: () -> Unit, statusState: LiveStatusState? = null) {
    val colors = LocalPairwiseColors.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        LiveStatusText(
            text = text,
            mode = LiveRegionMode.Assertive,
            state = statusState,
            style = PairwiseType.Body,
            color = colors.inkSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag(TestTags.DETAIL_CHART_ERROR_STATUS),
        )
        Text(
            text = stringResource(Res.string.common_retry),
            style = PairwiseType.Button.copy(fontWeight = FontWeight.Normal),
            color = colors.accent,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .testTag(TestTags.DETAIL_RETRY)
                .clickable(role = Role.Button, onClick = onRetry)
                .padding(horizontal = 8.dp, vertical = 8.dp),
        )
    }
}

@Preview(name = "Chart Card", widthDp = 420)
@PreviewFontScale
@Composable
private fun ChartCardPreview() {
    DetailPreviewScaffold {
        ChartCard(
            state = previewDetailState(),
            periodTitle = "past month",
            locale = rememberAppLocale(),
            months = rememberMonthNames(),
            onRetry = {},
        )
    }
}

@Preview(name = "Chart Card – Loading", widthDp = 420)
@PreviewFontScale
@Composable
private fun ChartCardLoadingPreview() {
    DetailPreviewScaffold {
        ChartCard(
            state = previewDetailState(seriesStatus = DetailLoad.Loading),
            periodTitle = "past month",
            locale = rememberAppLocale(),
            months = rememberMonthNames(),
            onRetry = {},
        )
    }
}

@Preview(name = "Chart Card – Failed", widthDp = 420)
@PreviewFontScale
@Composable
private fun ChartCardFailedPreview() {
    DetailPreviewScaffold {
        ChartCard(
            state = previewDetailState(seriesStatus = DetailLoad.Failed(RatesError.Network)),
            periodTitle = "past month",
            locale = rememberAppLocale(),
            months = rememberMonthNames(),
            onRetry = {},
        )
    }
}

@Preview(name = "Chart Card – Empty", widthDp = 420)
@PreviewFontScale
@Composable
private fun ChartCardEmptyPreview() {
    DetailPreviewScaffold {
        ChartCard(
            state = previewDetailState(series = emptyList()),
            periodTitle = "past month",
            locale = rememberAppLocale(),
            months = rememberMonthNames(),
            onRetry = {},
        )
    }
}

@Preview(name = "Chart Skeleton", widthDp = 420)
@PreviewFontScale
@Composable
private fun ChartSkeletonPreview() {
    DetailPreviewScaffold {
        Box(modifier = Modifier.fillMaxWidth().height(222.dp)) {
            ChartSkeleton()
        }
    }
}

@Preview(name = "Chart Message", widthDp = 420)
@PreviewFontScale
@Composable
private fun ChartMessagePreview() {
    DetailPreviewScaffold {
        ChartMessage(text = "Could not reach the rates service.", onRetry = {})
    }
}
