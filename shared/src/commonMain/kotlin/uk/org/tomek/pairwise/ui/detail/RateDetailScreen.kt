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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.domain.rates.RatesError
import uk.org.tomek.pairwise.domain.rates.SeriesStats
import uk.org.tomek.pairwise.resources.Res
import uk.org.tomek.pairwise.resources.chart_empty
import uk.org.tomek.pairwise.resources.chart_help
import uk.org.tomek.pairwise.resources.chart_loading
import uk.org.tomek.pairwise.resources.chart_note_daily
import uk.org.tomek.pairwise.resources.chart_note_monthly
import uk.org.tomek.pairwise.resources.chart_note_weekly
import uk.org.tomek.pairwise.resources.chart_unavailable
import uk.org.tomek.pairwise.resources.common_retry
import uk.org.tomek.pairwise.resources.common_swap
import uk.org.tomek.pairwise.resources.convert_amount_in
import uk.org.tomek.pairwise.resources.convert_empty
import uk.org.tomek.pairwise.resources.convert_invalid
import uk.org.tomek.pairwise.resources.convert_latest_rate
import uk.org.tomek.pairwise.resources.convert_title
import uk.org.tomek.pairwise.resources.detail_back
import uk.org.tomek.pairwise.resources.detail_chart_title
import uk.org.tomek.pairwise.resources.detail_direct
import uk.org.tomek.pairwise.resources.detail_inverse
import uk.org.tomek.pairwise.resources.detail_pair_names
import uk.org.tomek.pairwise.resources.detail_pair_title
import uk.org.tomek.pairwise.resources.detail_period
import uk.org.tomek.pairwise.resources.method_note
import uk.org.tomek.pairwise.resources.period_past_five_years
import uk.org.tomek.pairwise.resources.period_past_month
import uk.org.tomek.pairwise.resources.period_past_three_months
import uk.org.tomek.pairwise.resources.period_past_week
import uk.org.tomek.pairwise.resources.period_past_year
import uk.org.tomek.pairwise.resources.rates_loading_latest
import uk.org.tomek.pairwise.resources.sheet_open_pair
import uk.org.tomek.pairwise.resources.stats_average
import uk.org.tomek.pairwise.resources.stats_high
import uk.org.tomek.pairwise.resources.stats_low
import uk.org.tomek.pairwise.resources.stats_spread
import uk.org.tomek.pairwise.resources.stats_spread_note
import uk.org.tomek.pairwise.resources.table_caption
import uk.org.tomek.pairwise.resources.table_date
import uk.org.tomek.pairwise.resources.table_hide
import uk.org.tomek.pairwise.resources.table_rate
import uk.org.tomek.pairwise.resources.table_show
import uk.org.tomek.pairwise.ui.components.DeltaLabel
import uk.org.tomek.pairwise.ui.components.DetailAppBar
import uk.org.tomek.pairwise.ui.components.SectionHeader
import uk.org.tomek.pairwise.ui.components.StatCell
import uk.org.tomek.pairwise.ui.components.message
import uk.org.tomek.pairwise.ui.components.rememberBridgedTextFieldState
import uk.org.tomek.pairwise.ui.format.AppLocale
import uk.org.tomek.pairwise.ui.format.MonthNames
import uk.org.tomek.pairwise.ui.format.ParsedAmount
import uk.org.tomek.pairwise.ui.format.formatConverted
import uk.org.tomek.pairwise.ui.format.formatDateLong
import uk.org.tomek.pairwise.ui.format.formatDecimal
import uk.org.tomek.pairwise.ui.format.formatRate
import uk.org.tomek.pairwise.ui.format.parseAmount
import uk.org.tomek.pairwise.ui.format.rememberAppLocale
import uk.org.tomek.pairwise.ui.format.rememberMonthNames
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseIcons
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import uk.org.tomek.pairwise.ui.theme.PairwiseType

/** Upper bound for the convert card; values above it are treated as a typo. */
private const val MAX_CONVERTIBLE_AMOUNT = 1e12

/**
 * Stateful entry point: resolves the view model and hands its state to the stateless screen.
 *
 * The view model is a parameter so callers, previews and tests can supply their own instance;
 * the default resolves it from the app's Metro graph.
 */
@Composable
fun RateDetailScreen(
    pair: CurrencyPair,
    deltaPct: Double?,
    baseName: String,
    quoteName: String,
    onBack: () -> Unit,
    onSwap: () -> Unit,
    onOpenPair: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RateDetailViewModel = metroViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(pair) {
        viewModel.show(pair)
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
    onBack: () -> Unit,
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
private fun DetailHero(
    state: RateDetailUiState,
    deltaPct: Double?,
    baseName: String,
    quoteName: String,
    locale: AppLocale,
    months: MonthNames,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPairwiseColors.current
    val rate = state.rate
    val rateText = rate?.let { formatRate(it, locale) } ?: "—"
    val compact = rateText.length >= 9
    val inverse = rate?.takeIf { it != 0.0 && it.isFinite() }?.let { 1.0 / it }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.hero)
            .padding(start = 18.dp, end = 18.dp, top = 15.dp, bottom = 17.dp),
    ) {
        Text(
            text = stringResource(Res.string.detail_pair_title, state.pair.base, state.pair.quote),
            style = PairwiseType.HeroPair,
            color = colors.heroMuted,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = stringResource(Res.string.detail_pair_names, baseName, quoteName),
            style = PairwiseType.HeroNames,
            color = colors.heroMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = rateText,
                style = if (compact) PairwiseType.HeroValueCompact else PairwiseType.HeroValue,
                color = colors.heroText,
                maxLines = 1,
                softWrap = false,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = state.pair.quote,
                style = PairwiseType.HeroUnit,
                color = colors.heroMuted,
            )
        }

        if (rate != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(
                    Res.string.detail_direct,
                    state.pair.base,
                    formatRate(rate, locale),
                    state.pair.quote,
                ),
                style = PairwiseType.Meta,
                color = colors.heroText.copy(alpha = 0.78f),
            )
            if (inverse != null) {
                Spacer(Modifier.height(1.dp))
                Text(
                    text = stringResource(
                        Res.string.detail_inverse,
                        state.pair.quote,
                        formatRate(inverse, locale),
                        state.pair.base,
                    ),
                    style = PairwiseType.Meta,
                    color = colors.heroMuted,
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = colors.heroLine)
        Spacer(Modifier.height(11.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            DeltaLabel(
                pct = deltaPct,
                locale = locale,
                style = PairwiseType.Meta,
                onHero = true,
            )
            if (state.latestStatus == DetailLoad.Loaded) {
                Text(
                    text = stringResource(Res.string.detail_period),
                    style = PairwiseType.Meta,
                    color = colors.heroMuted,
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = state.latest?.date?.let { formatDateLong(it, months, locale) }
                    ?: stringResource(
                        if (state.latestStatus is DetailLoad.Failed) {
                            Res.string.chart_unavailable
                        } else {
                            Res.string.rates_loading_latest
                        },
                    ),
                style = PairwiseType.Meta,
                color = colors.heroMuted,
                textAlign = TextAlign.End,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun PeriodControl(selected: ChartPeriod, onSelect: (ChartPeriod) -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalPairwiseColors.current

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        // Keep the short visual track while the selectable cells extend to a 48dp touch target.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.controlTrack),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 3.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChartPeriod.entries.forEach { period ->
                val active = period == selected
                val shape = RoundedCornerShape(9.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(min = 48.dp)
                        .heightIn(min = 48.dp)
                        .testTag(TestTags.detailPeriod(period))
                        .selectable(
                            selected = active,
                            onClick = { onSelect(period) },
                            role = Role.Tab,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .then(
                                if (active) {
                                    Modifier.shadow(
                                        elevation = 1.dp,
                                        shape = shape,
                                        ambientColor = colors.controlShadow,
                                        spotColor = colors.controlShadow,
                                    )
                                } else {
                                    Modifier
                                },
                            )
                            .clip(shape)
                            .background(if (active) colors.controlSelected else colors.controlTrack),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = period.label(),
                            style = PairwiseType.Meta.copy(
                                fontSize = 11.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                            color = if (active) colors.ink else colors.muted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartCard(
    state: RateDetailUiState,
    periodTitle: String,
    locale: AppLocale,
    months: MonthNames,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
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
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = chartNote(state),
                style = PairwiseType.ChartNote,
                color = colors.muted,
                textAlign = TextAlign.End,
                maxLines = 2,
            )
        }

        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(222.dp),
            contentAlignment = Alignment.Center,
        ) {
            when {
                state.seriesStatus is DetailLoad.Loading -> ChartSkeleton()

                state.seriesStatus is DetailLoad.Failed -> ChartMessage(
                    text = state.seriesStatus.error.message(),
                    onRetry = onRetry,
                )

                !state.hasChart -> Text(
                    text = stringResource(Res.string.chart_empty),
                    style = PairwiseType.Body,
                    color = colors.muted,
                    textAlign = TextAlign.Center,
                )

                else -> RateChart(
                    points = state.series,
                    pair = state.pair,
                    period = state.period,
                    locale = locale,
                    months = months,
                    helpText = stringResource(Res.string.chart_help),
                    modifier = Modifier.fillMaxSize(),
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
private fun ChartMessage(text: String, onRetry: () -> Unit) {
    val colors = LocalPairwiseColors.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = text,
            style = PairwiseType.Body,
            color = colors.inkSecondary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(Res.string.common_retry),
            style = PairwiseType.Button.copy(fontWeight = FontWeight.Normal),
            color = colors.accent,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .testTag(TestTags.DETAIL_RETRY)
                .clickable(onClick = onRetry)
                .padding(horizontal = 8.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun StatsBlock(
    stats: SeriesStats?,
    periodTitle: String,
    locale: AppLocale,
    months: MonthNames,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPairwiseColors.current

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(color = colors.line)
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            StatCell(
                label = stringResource(Res.string.stats_high),
                value = stats?.high?.let { formatRate(it.rate, locale) } ?: "—",
                note = stats?.high?.let { formatDateLong(it.date, months, locale) } ?: "",
                modifier = Modifier.weight(1f).padding(end = 14.dp),
            )
            VerticalDivider(color = colors.line, modifier = Modifier.fillMaxHeight())
            StatCell(
                label = stringResource(Res.string.stats_low),
                value = stats?.low?.let { formatRate(it.rate, locale) } ?: "—",
                note = stats?.low?.let { formatDateLong(it.date, months, locale) } ?: "",
                modifier = Modifier.weight(1f).padding(start = 14.dp),
            )
        }
        HorizontalDivider(color = colors.line)
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            StatCell(
                label = stringResource(Res.string.stats_average),
                value = stats?.average?.let { formatRate(it, locale) } ?: "—",
                note = if (stats != null) periodTitle else "",
                modifier = Modifier.weight(1f).padding(end = 14.dp),
            )
            VerticalDivider(color = colors.line, modifier = Modifier.fillMaxHeight())
            StatCell(
                label = stringResource(Res.string.stats_spread),
                value = stats?.spread?.let { formatRate(it, locale) } ?: "—",
                note = stats?.let {
                    stringResource(
                        Res.string.stats_spread_note,
                        formatDecimal(it.spreadPctOfLow, 2, 2, locale),
                    )
                } ?: "",
                modifier = Modifier.weight(1f).padding(start = 14.dp),
            )
        }
        HorizontalDivider(color = colors.line)
    }
}

@Composable
private fun ConvertBlock(
    state: RateDetailUiState,
    locale: AppLocale,
    onAmountChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPairwiseColors.current
    val shape = RoundedCornerShape(16.dp)
    var focused by remember { mutableStateOf(false) }
    val amountFieldState = rememberBridgedTextFieldState(state.amount, onAmountChange)

    val parsed = parseAmount(state.amount)
    val amount = (parsed as? ParsedAmount.Valid)?.value
        ?.takeIf { it >= 0 && it <= MAX_CONVERTIBLE_AMOUNT }
    val valid = amount != null
    val rate = state.rate
    val converted = if (amount != null && rate != null) {
        amount * rate
    } else {
        null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.line, shape)
            .padding(start = 16.dp, end = 16.dp, top = 15.dp, bottom = 16.dp),
    ) {
        SectionHeader(
            title = stringResource(Res.string.convert_title),
            note = stringResource(Res.string.convert_latest_rate),
        )
        Spacer(Modifier.height(13.dp))
        Text(
            text = stringResource(Res.string.convert_amount_in, state.pair.base).uppercase(),
            style = PairwiseType.FieldLabel,
            color = colors.muted,
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            BasicTextField(
                state = amountFieldState,
                lineLimits = TextFieldLineLimits.SingleLine,
                textStyle = PairwiseType.Amount.copy(
                    color = if (valid) colors.ink else colors.down,
                ),
                cursorBrush = SolidColor(colors.accent),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .weight(1f)
                    .testTag(TestTags.DETAIL_AMOUNT)
                    .onFocusChanged { focused = it.isFocused },
            )
            Text(
                text = state.pair.base,
                style = PairwiseType.HeroUnit,
                color = colors.muted,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
        Spacer(Modifier.height(5.dp))
        HorizontalDivider(color = if (focused) colors.accent else colors.lineStrong)
        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(text = "=", style = PairwiseType.Meta.copy(fontSize = 13.sp), color = colors.faint)
            Text(
                text = converted?.let { formatConverted(it, locale) } ?: "—",
                style = PairwiseType.Converted,
                color = colors.ink,
                maxLines = 1,
            )
            Text(
                text = state.pair.quote,
                style = PairwiseType.Meta.copy(fontSize = 10.5.sp),
                color = colors.muted,
            )
        }
        if (!valid) {
            Spacer(Modifier.height(7.dp))
            Text(
                text = stringResource(
                    if (state.amount.isBlank()) Res.string.convert_empty else Res.string.convert_invalid,
                ),
                style = PairwiseType.BodySmall,
                color = colors.down,
            )
        }
    }
}

@Composable
private fun TableBlock(
    state: RateDetailUiState,
    periodTitle: String,
    locale: AppLocale,
    months: MonthNames,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPairwiseColors.current
    val enabled = state.hasChart
    val shape = RoundedCornerShape(12.dp)

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(color = colors.line)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag(TestTags.DETAIL_TABLE_TOGGLE)
                .then(if (enabled) Modifier.clickable(onClick = onToggle) else Modifier),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(
                    if (state.tableOpen) Res.string.table_hide else Res.string.table_show,
                ),
                style = PairwiseType.Body.copy(fontWeight = FontWeight.Medium),
                color = if (enabled) colors.inkSecondary else colors.faint,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = PairwiseIcons.ChevronDown,
                contentDescription = null,
                tint = if (enabled) colors.inkSecondary else colors.faint,
                modifier = Modifier
                    .size(16.dp)
                    .rotate(if (state.tableOpen) 180f else 0f),
            )
        }
        HorizontalDivider(color = colors.line)

        if (state.tableOpen && state.hasChart) {
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .border(1.dp, colors.line, shape)
                    .background(colors.surface)
                    .testTag(TestTags.DETAIL_TABLE),
            ) {
                Text(
                    text = stringResource(
                        Res.string.table_caption,
                        state.pair.base,
                        state.pair.quote,
                        periodTitle,
                    ),
                    style = PairwiseType.BodySmall,
                    color = colors.muted,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                )
                HorizontalDivider(color = colors.line)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.tableHeader)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.table_date).uppercase(),
                        style = PairwiseType.ListMeta,
                        color = colors.muted,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(Res.string.table_rate, state.pair.quote).uppercase(),
                        style = PairwiseType.ListMeta,
                        color = colors.muted,
                        textAlign = TextAlign.End,
                    )
                }
                LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                    items(state.series.asReversed(), key = { it.date.toString() }) { point ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = formatDateLong(point.date, months, locale),
                                style = PairwiseType.TableCell,
                                color = colors.inkSecondary,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = formatRate(point.rate, locale),
                                style = PairwiseType.TableCell,
                                color = colors.inkSecondary,
                                textAlign = TextAlign.End,
                            )
                        }
                        HorizontalDivider(color = colors.tableRowDivider)
                    }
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

private fun ChartPeriod.label(): String = when (this) {
    ChartPeriod.W1 -> "1W"
    ChartPeriod.M1 -> "1M"
    ChartPeriod.M3 -> "3M"
    ChartPeriod.Y1 -> "1Y"
    ChartPeriod.Y5 -> "5Y"
}

@Composable
private fun DetailPreviewScaffold(content: @Composable () -> Unit) {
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

@Preview(name = "Detail – Light", widthDp = 420, heightDp = 940)
@Composable
private fun RateDetailLightPreview() {
    PairwiseTheme(darkTheme = false) {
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

@Preview(name = "Detail – Dark", widthDp = 420, heightDp = 940)
@Composable
private fun RateDetailDarkPreview() {
    PairwiseTheme(darkTheme = true) {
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

@Preview(name = "Detail – Loading", widthDp = 420, heightDp = 940)
@Composable
private fun RateDetailLoadingPreview() {
    PairwiseTheme {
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

@Preview(name = "Detail – Error", widthDp = 420, heightDp = 940)
@Composable
private fun RateDetailErrorPreview() {
    PairwiseTheme {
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

@Preview(name = "Detail – Empty chart", widthDp = 420, heightDp = 940)
@Composable
private fun RateDetailEmptyChartPreview() {
    PairwiseTheme {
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

@Preview(name = "Detail Hero", widthDp = 420)
@Composable
private fun DetailHeroPreview() {
    DetailPreviewScaffold {
        DetailHero(
            state = previewDetailState(),
            deltaPct = -0.55,
            baseName = "Euro",
            quoteName = "Swiss Franc",
            locale = rememberAppLocale(),
            months = rememberMonthNames(),
        )
    }
}

@Preview(name = "Period Control", widthDp = 420)
@Composable
private fun PeriodControlPreview() {
    DetailPreviewScaffold {
        PeriodControl(selected = ChartPeriod.M1, onSelect = {})
    }
}

@Preview(name = "Chart Card", widthDp = 420)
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
@Composable
private fun ChartSkeletonPreview() {
    DetailPreviewScaffold {
        Box(modifier = Modifier.fillMaxWidth().height(222.dp)) {
            ChartSkeleton()
        }
    }
}

@Preview(name = "Chart Message", widthDp = 420)
@Composable
private fun ChartMessagePreview() {
    DetailPreviewScaffold {
        ChartMessage(text = "Could not reach the rates service.", onRetry = {})
    }
}

@Preview(name = "Stats Block", widthDp = 420)
@Composable
private fun StatsBlockPreview() {
    DetailPreviewScaffold {
        StatsBlock(
            stats = previewDetailState().stats,
            periodTitle = "past month",
            locale = rememberAppLocale(),
            months = rememberMonthNames(),
        )
    }
}

@Preview(name = "Convert Block", widthDp = 420)
@Composable
private fun ConvertBlockPreview() {
    DetailPreviewScaffold {
        ConvertBlock(
            state = previewDetailState(),
            locale = rememberAppLocale(),
            onAmountChange = {},
        )
    }
}

@Preview(name = "Convert Block – Invalid", widthDp = 420)
@Composable
private fun ConvertBlockInvalidPreview() {
    DetailPreviewScaffold {
        ConvertBlock(
            state = previewDetailState(amount = "1.2.3"),
            locale = rememberAppLocale(),
            onAmountChange = {},
        )
    }
}

@Preview(name = "Table Block – Closed", widthDp = 420)
@Composable
private fun TableBlockClosedPreview() {
    DetailPreviewScaffold {
        TableBlock(
            state = previewDetailState(),
            periodTitle = "past month",
            locale = rememberAppLocale(),
            months = rememberMonthNames(),
            onToggle = {},
        )
    }
}

@Preview(name = "Table Block – Open", widthDp = 420)
@Composable
private fun TableBlockOpenPreview() {
    DetailPreviewScaffold {
        TableBlock(
            state = previewDetailState(tableOpen = true),
            periodTitle = "past month",
            locale = rememberAppLocale(),
            months = rememberMonthNames(),
            onToggle = {},
        )
    }
}
