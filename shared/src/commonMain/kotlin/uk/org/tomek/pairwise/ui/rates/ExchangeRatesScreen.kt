package uk.org.tomek.pairwise.ui.rates

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.resources.Res
import uk.org.tomek.pairwise.resources.common_rate_period
import uk.org.tomek.pairwise.resources.common_show_more
import uk.org.tomek.pairwise.resources.common_swap
import uk.org.tomek.pairwise.resources.rates_currency_count
import uk.org.tomek.pairwise.resources.rates_empty
import uk.org.tomek.pairwise.resources.rates_empty_search
import uk.org.tomek.pairwise.resources.rates_equal
import uk.org.tomek.pairwise.resources.rates_error_load
import uk.org.tomek.pairwise.resources.rates_error_refresh
import uk.org.tomek.pairwise.resources.rates_error_title
import uk.org.tomek.pairwise.resources.rates_loading_latest
import uk.org.tomek.pairwise.resources.rates_match_count
import uk.org.tomek.pairwise.resources.rates_refresh
import uk.org.tomek.pairwise.resources.rates_refresh_success
import uk.org.tomek.pairwise.resources.rates_refreshing
import uk.org.tomek.pairwise.resources.rates_row_a11y
import uk.org.tomek.pairwise.resources.rates_row_delta_a11y
import uk.org.tomek.pairwise.resources.rates_search_label
import uk.org.tomek.pairwise.resources.rates_search_placeholder
import uk.org.tomek.pairwise.resources.sheet_open_pair
import uk.org.tomek.pairwise.resources.theme_switch_to_dark
import uk.org.tomek.pairwise.resources.theme_switch_to_light
import uk.org.tomek.pairwise.ui.components.DeltaLabel
import uk.org.tomek.pairwise.ui.components.InlineError
import uk.org.tomek.pairwise.ui.components.InlineNote
import uk.org.tomek.pairwise.ui.components.ListSkeleton
import uk.org.tomek.pairwise.ui.components.LiveStatusState
import uk.org.tomek.pairwise.ui.components.LiveStatusText
import uk.org.tomek.pairwise.ui.components.LocalPairwiseWidthClass
import uk.org.tomek.pairwise.ui.components.PairwiseSearchField
import uk.org.tomek.pairwise.ui.components.PairwiseWidthClass
import uk.org.tomek.pairwise.ui.components.RatesAppBar
import uk.org.tomek.pairwise.ui.components.SourceNote
import uk.org.tomek.pairwise.ui.components.rememberLiveStatusState
import uk.org.tomek.pairwise.ui.components.rememberSettledAnnouncement
import uk.org.tomek.pairwise.ui.format.AppLocale
import uk.org.tomek.pairwise.ui.format.MonthNames
import uk.org.tomek.pairwise.ui.format.formatDateLong
import uk.org.tomek.pairwise.ui.format.formatDelta
import uk.org.tomek.pairwise.ui.format.formatRate
import uk.org.tomek.pairwise.ui.format.rememberAppLocale
import uk.org.tomek.pairwise.ui.format.rememberMonthNames
import uk.org.tomek.pairwise.ui.rates.model.ExchangeRateUi
import uk.org.tomek.pairwise.ui.rates.model.ExchangeRatesUiState
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseIcons
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import uk.org.tomek.pairwise.ui.theme.PairwiseType

private const val RATES_PAGE_SIZE = 32

/** Share of a wide window taken by the summary and search pane. */
private const val SUMMARY_PANE_WEIGHT = 0.42f

/** Time a completed refresh confirmation stays on screen and in the live region. */
internal const val REFRESH_SUCCESS_STATUS_MILLIS = 4_000L

/** Status text, announcements and holders kept above the rates list so scrolling cannot reset them. */
private class RatesStatus(
    val loading: LiveStatusState,
    val countText: String,
    val countAnnouncement: String?,
    val count: LiveStatusState,
    val rows: List<ExchangeRateUi>,
    val refresh: LiveStatusState,
    val emptyAnnouncement: String?,
    val empty: LiveStatusState,
    val errorMessage: String?,
    val error: LiveStatusState,
)

/**
 * Stateful entry point: resolves the view model and hands its state to the stateless screen below.
 *
 * The view model is a parameter so callers, previews and tests can supply their own instance; the
 * default resolves it from the app's Metro graph.
 */
@Composable
fun ExchangeRatesScreen(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    onOpenPair: () -> Unit = {},
    onRateClick: (String) -> Unit = {},
    viewModel: ExchangeRatesViewModel = metroViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ExchangeRatesScreen(
        state = state,
        onSwap = viewModel::swapPair,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::retry,
        onOpenPair = onOpenPair,
        onRateClick = onRateClick,
        darkTheme = darkTheme,
        onToggleTheme = onToggleTheme,
        modifier = modifier,
    )
}

/**
 * Exchange rates screen: app bar, hero summary, search, and the body for the current state.
 *
 * The state-dependent bodies live in this file so the whole screen can be previewed in each
 * state without reconstructing the app chrome.
 */
@Composable
internal fun ExchangeRatesScreen(
    state: ExchangeRatesUiState,
    onSwap: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onOpenPair: () -> Unit,
    onRateClick: (String) -> Unit,
    darkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val locale = rememberAppLocale()
    val months = rememberMonthNames()
    val widthClass = LocalPairwiseWidthClass.current

    var query by rememberSaveable { mutableStateOf("") }
    var visibleCount by rememberSaveable { mutableIntStateOf(RATES_PAGE_SIZE) }

    val data = state as? ExchangeRatesUiState.Data
    val isRefreshing = data?.isRefreshing == true
    val rows = data?.visibleRates(query, visibleCount).orEmpty()

    val count = if (query.isBlank()) {
        data?.rates?.size ?: 0
    } else {
        data?.matchingRates(query)?.size ?: 0
    }
    val countText = if (query.isBlank()) {
        pluralStringResource(Res.plurals.rates_currency_count, count, count)
    } else {
        pluralStringResource(Res.plurals.rates_match_count, count, count)
    }
    val countAnnouncement = rememberSettledAnnouncement(countText.takeIf { data != null && count > 0 })
    val countStatus = rememberLiveStatusState(countAnnouncement)

    val emptyMessage = when {
        data == null || rows.isNotEmpty() -> null
        query.isBlank() -> stringResource(Res.string.rates_empty)
        else -> stringResource(Res.string.rates_empty_search)
    }
    val emptyAnnouncement = rememberSettledAnnouncement(emptyMessage)
    val emptyStatus = rememberLiveStatusState(emptyAnnouncement)

    val errorMessage = when {
        state is ExchangeRatesUiState.Error -> stringResource(Res.string.rates_error_load)
        data?.refreshFailed == true -> stringResource(Res.string.rates_error_refresh)
        else -> null
    }
    val errorStatus = rememberLiveStatusState(errorMessage)

    val loadingAnnouncement = if (state is ExchangeRatesUiState.Loading) {
        stringResource(Res.string.rates_loading_latest)
    } else {
        null
    }
    val loadingStatus = rememberLiveStatusState(loadingAnnouncement)

    val refreshSucceeded = data?.refreshSucceeded == true && data.refreshFailed != true
    var refreshSuccessExpired by remember { mutableStateOf(false) }
    LaunchedEffect(refreshSucceeded) {
        if (refreshSucceeded) {
            refreshSuccessExpired = false
            delay(REFRESH_SUCCESS_STATUS_MILLIS)
            refreshSuccessExpired = true
        } else {
            refreshSuccessExpired = false
        }
    }
    val refreshAnnouncement = when {
        isRefreshing -> stringResource(Res.string.rates_refreshing)
        refreshSucceeded && !refreshSuccessExpired -> stringResource(Res.string.rates_refresh_success)
        else -> null
    }
    val refreshStatus = rememberLiveStatusState(refreshAnnouncement)

    val refreshStateLabel = when {
        isRefreshing -> stringResource(Res.string.rates_refreshing)
        state is ExchangeRatesUiState.Loading -> stringResource(Res.string.rates_loading_latest)
        else -> null
    }

    val status = RatesStatus(
        loading = loadingStatus,
        countText = countText,
        countAnnouncement = countAnnouncement,
        count = countStatus,
        rows = rows,
        refresh = refreshStatus,
        emptyAnnouncement = emptyAnnouncement,
        empty = emptyStatus,
        errorMessage = errorMessage,
        error = errorStatus,
    )
    val onQueryChange = { value: String -> query = value }
    val onShowMore = { visibleCount += RATES_PAGE_SIZE }

    Column(modifier = modifier.fillMaxSize().testTag(TestTags.RATES_SCREEN)) {
        RatesAppBar(
            pair = state.pair,
            onSwap = onSwap,
            onOpenPair = onOpenPair,
            onRefresh = onRefresh,
            swapLabel = stringResource(Res.string.common_swap),
            pairLabel = stringResource(Res.string.sheet_open_pair),
            refreshLabel = stringResource(Res.string.rates_refresh),
            darkTheme = darkTheme,
            onToggleTheme = onToggleTheme,
            themeLabel = stringResource(
                if (darkTheme) Res.string.theme_switch_to_light else Res.string.theme_switch_to_dark,
            ),
            isBusy = state.isBusy,
            refreshStateLabel = refreshStateLabel,
        )

        if (data?.refreshFailed == true) {
            InlineError(
                title = stringResource(Res.string.rates_error_title),
                message = status.errorMessage ?: stringResource(Res.string.rates_error_refresh),
                onRetry = onRetry,
                modifier = Modifier,
                retryTestTag = TestTags.RATES_RETRY,
                messageTestTag = TestTags.RATES_ERROR_STATUS,
                statusState = status.error,
            )
        }

        refreshAnnouncement?.let { message ->
            LiveStatusText(
                text = message,
                mode = LiveRegionMode.Polite,
                state = status.refresh,
                style = PairwiseType.BodySmall,
                color = LocalPairwiseColors.current.muted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 4.dp)
                    .testTag(TestTags.RATES_REFRESH_STATUS),
            )
        }

        if (widthClass != PairwiseWidthClass.Expanded) {
            PullToRefresh(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.weight(1f),
            ) {
                LazyColumn(modifier = Modifier.fillMaxSize().testTag(TestTags.RATES_LIST)) {
                    headerItems(
                        state = state,
                        data = data,
                        months = months,
                        locale = locale,
                        query = query,
                        status = status,
                        onQueryChange = onQueryChange,
                    )
                    bodyItems(
                        state = state,
                        query = query,
                        visibleCount = visibleCount,
                        locale = locale,
                        status = status,
                        onRetry = onRetry,
                        onShowMore = onShowMore,
                        onRateClick = onRateClick,
                    )
                }
            }
        } else {
            // Wide windows get two panes: the pair summary and search stay put on the
            // left while the rates list scrolls on its own on the right.
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .weight(SUMMARY_PANE_WEIGHT)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                ) {
                    RateSummary(
                        pair = state.pair,
                        rate = data?.summaryRate,
                        deltaPct = data?.summaryDeltaPct,
                        dateText = heroDateText(state, data, months, locale),
                        dateLiveMode = LiveRegionMode.Polite.takeIf { state is ExchangeRatesUiState.Loading },
                        dateStatusState = status.loading,
                        locale = locale,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 3.dp),
                    )
                    Spacer(Modifier.height(14.dp))
                    PairwiseSearchField(
                        value = query,
                        onValueChange = onQueryChange,
                        label = stringResource(Res.string.rates_search_label),
                        placeholder = stringResource(Res.string.rates_search_placeholder),
                        modifier = Modifier.padding(horizontal = 20.dp),
                        testTag = TestTags.RATES_SEARCH,
                    )
                    ListMeta(
                        countText = status.countText,
                        announcement = status.countAnnouncement,
                        statusState = status.count,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 2.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                }

                PullToRefresh(
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.weight(1f - SUMMARY_PANE_WEIGHT).fillMaxHeight(),
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize().testTag(TestTags.RATES_LIST)) {
                        bodyItems(
                            state = state,
                            query = query,
                            visibleCount = visibleCount,
                            locale = locale,
                            status = status,
                            onRetry = onRetry,
                            onShowMore = onShowMore,
                            onRateClick = onRateClick,
                        )
                    }
                }
            }
        }
    }
}

/** Summary, search and list heading, as lazy items so they scroll with the rates. */
private fun LazyListScope.headerItems(
    state: ExchangeRatesUiState,
    data: ExchangeRatesUiState.Data?,
    months: MonthNames,
    locale: AppLocale,
    query: String,
    status: RatesStatus,
    onQueryChange: (String) -> Unit,
) {
    item {
        RateSummary(
            pair = state.pair,
            rate = data?.summaryRate,
            deltaPct = data?.summaryDeltaPct,
            dateText = heroDateText(state, data, months, locale),
            dateLiveMode = LiveRegionMode.Polite.takeIf { state is ExchangeRatesUiState.Loading },
            dateStatusState = status.loading,
            locale = locale,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 3.dp),
        )
    }

    item {
        Column {
            Spacer(Modifier.height(14.dp))
            PairwiseSearchField(
                value = query,
                onValueChange = onQueryChange,
                label = stringResource(Res.string.rates_search_label),
                placeholder = stringResource(Res.string.rates_search_placeholder),
                modifier = Modifier.padding(horizontal = 16.dp),
                testTag = TestTags.RATES_SEARCH,
            )
        }
    }

    item {
        ListMeta(
            countText = status.countText,
            announcement = status.countAnnouncement,
            statusState = status.count,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 2.dp),
        )
    }
}

/** Rates body: skeleton, error, empty note, rows, "show more" and the source note. */
private fun LazyListScope.bodyItems(
    state: ExchangeRatesUiState,
    query: String,
    visibleCount: Int,
    locale: AppLocale,
    status: RatesStatus,
    onRetry: () -> Unit,
    onShowMore: () -> Unit,
    onRateClick: (String) -> Unit,
) {
    when (state) {
        is ExchangeRatesUiState.Loading -> {
            item {
                val transition = rememberInfiniteTransition(label = "rates-skeleton")
                // Held as a state object rather than read with `by`, so the pulse is read
                // in the draw phase instead of recomposing the skeleton every frame.
                val pulse = transition.animateFloat(
                    initialValue = 0.55f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(800, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse,
                    ),
                    label = "rates-skeleton-pulse",
                )
                ListSkeleton(pulse = { pulse.value })
            }
        }

        is ExchangeRatesUiState.Error -> {
            item {
                InlineError(
                    title = stringResource(Res.string.rates_error_title),
                    message = status.errorMessage ?: stringResource(Res.string.rates_error_load),
                    onRetry = onRetry,
                    modifier = Modifier,
                    retryTestTag = TestTags.RATES_RETRY,
                    messageTestTag = TestTags.RATES_ERROR_STATUS,
                    statusState = status.error,
                )
            }
        }

        is ExchangeRatesUiState.Data -> {
            if (status.rows.isEmpty()) {
                item {
                    val message = if (query.isBlank()) {
                        stringResource(Res.string.rates_empty)
                    } else {
                        stringResource(Res.string.rates_empty_search)
                    }
                    InlineNote(
                        text = message,
                        mode = LiveRegionMode.Polite.takeIf { status.emptyAnnouncement != null },
                        announceText = status.emptyAnnouncement,
                        modifier = Modifier.testTag(TestTags.RATES_EMPTY_STATUS),
                        statusState = status.empty,
                    )
                }
            } else {
                items(status.rows, key = { it.code }) { row ->
                    val colors = LocalPairwiseColors.current
                    Column {
                        HorizontalDivider(color = colors.line)
                        CurrencyRow(
                            row = row,
                            base = state.baseCurrency,
                            name = state.nameOf(row.code),
                            isSelected = row.code == state.quoteCurrency,
                            locale = locale,
                            onClick = { onRateClick(row.code) },
                        )
                    }
                }
            }

            if (state.hasMore(query, visibleCount)) {
                item {
                    ShowMoreButton(onClick = onShowMore)
                }
            }
        }
    }

    item {
        if (state is ExchangeRatesUiState.Data) {
            SourceNote()
        } else {
            Spacer(Modifier.height(22.dp))
        }
    }
}

@Composable
private fun heroDateText(
    state: ExchangeRatesUiState,
    data: ExchangeRatesUiState.Data?,
    months: MonthNames,
    locale: AppLocale,
): String {
    val date = data?.date
    return when {
        date != null -> formatDateLong(date, months, locale)
        state is ExchangeRatesUiState.Error -> stringResource(Res.string.rates_error_title)
        state is ExchangeRatesUiState.Loading -> stringResource(Res.string.rates_loading_latest)
        else -> "—"
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RateSummary(
    pair: CurrencyPair,
    rate: Double?,
    deltaPct: Double?,
    dateText: String,
    dateLiveMode: LiveRegionMode?,
    locale: AppLocale,
    modifier: Modifier = Modifier,
    dateStatusState: LiveStatusState? = null,
) {
    val colors = LocalPairwiseColors.current
    val rateText = rate?.let { formatRate(it, locale) } ?: "—"
    val compact = rateText.length >= 9
    val rateMaxFontSize = if (compact) 32.sp else 44.sp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.hero)
            .padding(start = 18.dp, end = 18.dp, top = 15.dp, bottom = 17.dp),
    ) {
        Text(
            text = stringResource(Res.string.rates_equal, pair.base).uppercase(),
            style = PairwiseType.Eyebrow,
            color = colors.heroMuted,
        )
        Spacer(Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = rateText,
                style = if (compact) PairwiseType.HeroValueCompact else PairwiseType.HeroValue,
                color = colors.heroText,
                maxLines = 1,
                softWrap = false,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 14.sp,
                    maxFontSize = rateMaxFontSize,
                    stepSize = 0.5.sp,
                ),
                modifier = Modifier.weight(1f, fill = false).alignByBaseline(),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = pair.quote,
                style = PairwiseType.HeroUnit,
                color = colors.heroMuted,
                maxLines = 1,
                modifier = Modifier.alignByBaseline(),
            )
        }
        Spacer(Modifier.height(9.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            DeltaLabel(
                pct = deltaPct,
                locale = locale,
                style = PairwiseType.Meta,
                onHero = true,
            )
            Text(text = "·", style = PairwiseType.Meta, color = colors.heroLine)
            LiveStatusText(
                text = dateText,
                mode = dateLiveMode,
                state = dateStatusState,
                style = PairwiseType.Meta,
                color = colors.heroMuted,
                modifier = if (dateLiveMode != null) {
                    Modifier.testTag(TestTags.RATES_LOADING_STATUS)
                } else {
                    Modifier
                },
            )
        }
    }
}

@Composable
private fun ListMeta(
    countText: String,
    announcement: String?,
    statusState: LiveStatusState?,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPairwiseColors.current

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        LiveStatusText(
            text = countText.uppercase(),
            mode = LiveRegionMode.Polite.takeIf { announcement != null },
            announceText = announcement,
            state = statusState,
            style = PairwiseType.ListMeta,
            color = colors.faint,
            modifier = Modifier.weight(1f).testTag(TestTags.RATES_RESULT_STATUS),
        )
        Text(
            text = stringResource(Res.string.common_rate_period).uppercase(),
            style = PairwiseType.ListMeta,
            color = colors.faint,
        )
    }
}

@Composable
private fun CurrencyRow(
    row: ExchangeRateUi,
    base: String,
    name: String,
    isSelected: Boolean,
    locale: AppLocale,
    onClick: () -> Unit,
) {
    val colors = LocalPairwiseColors.current
    val rateText = formatRate(row.rate, locale)
    val deltaText = formatDelta(row.deltaPct, locale)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val rowBackground = when {
        isSelected && hovered -> colors.selectedRowHover
        isSelected -> colors.accentSoft
        pressed -> colors.rowPressed
        hovered -> colors.rowHover
        else -> colors.background
    }

    val rowDescription = stringResource(
        Res.string.rates_row_a11y,
        row.code,
        name,
        base,
        rateText,
    )
    val deltaDescription = if (row.deltaPct != null) {
        stringResource(Res.string.rates_row_delta_a11y, deltaText)
    } else {
        null
    }
    val description = if (deltaDescription != null) {
        "$rowDescription $deltaDescription"
    } else {
        rowDescription
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBackground)
            .testTag(TestTags.rateRow(row.code))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = description
                // The highlight is the only visual cue for the quoted row, so it also has
                // to reach TalkBack.
                selected = isSelected
            }
            .heightIn(min = 62.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = row.code,
                style = PairwiseType.Code,
                color = if (isSelected) colors.accentStrong else colors.ink,
                maxLines = 1,
                softWrap = false,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 10.sp,
                    maxFontSize = 14.sp,
                    stepSize = 0.5.sp,
                ),
            )
            Text(
                text = name,
                style = PairwiseType.CurrencyName,
                color = colors.muted,
            )
        }
        Column(
            modifier = Modifier.widthIn(max = 150.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = rateText,
                style = PairwiseType.Rate,
                color = colors.ink,
                maxLines = 1,
                softWrap = false,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 9.sp,
                    maxFontSize = 14.sp,
                    stepSize = 0.5.sp,
                ),
            )
            DeltaLabel(
                pct = row.deltaPct,
                locale = locale,
                style = PairwiseType.Delta,
            )
        }
        Icon(
            imageVector = PairwiseIcons.ChevronRight,
            contentDescription = null,
            tint = if (isSelected) colors.accent else colors.rowChevron,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun ShowMoreButton(onClick: () -> Unit) {
    val colors = LocalPairwiseColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (pressed) colors.rowPressed else colors.background)
            .testTag(TestTags.RATES_SHOW_MORE)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = colors.line)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.common_show_more),
                    style = PairwiseType.BodySmall.copy(fontSize = 11.5.sp),
                    color = colors.muted,
                    textAlign = TextAlign.Center,
                )
            }
            HorizontalDivider(color = colors.line)
        }
    }
}

/** Thin wrapper so the experimental pull-to-refresh opt-in stays in one place. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        content = content,
    )
}

@Preview(name = "Light Mode")
@PreviewFontScale
@Composable
private fun ExchangeRatesScreenPreview() {
    PairwiseTheme(darkTheme = false) {
        Surface(color = LocalPairwiseColors.current.background) {
            ExchangeRatesScreen(
                state = previewExchangeRatesData(),
                onOpenPair = {},
                onRateClick = {},
                onSwap = {},
                onRefresh = {},
                onRetry = {},
            )
        }
    }
}

@Preview(name = "Dark Mode")
@PreviewFontScale
@Composable
private fun ExchangeRatesScreenDarkPreview() {
    PairwiseTheme(darkTheme = true) {
        Surface(color = LocalPairwiseColors.current.background) {
            ExchangeRatesScreen(
                state = previewExchangeRatesData(),
                onOpenPair = {},
                onRateClick = {},
                onSwap = {},
                onRefresh = {},
                onRetry = {},
            )
        }
    }
}

/** Two-pane layout used by tablets, foldables and desktop windows. */
@Preview(name = "Wide", widthDp = 1000, heightDp = 780)
@PreviewFontScale
@Composable
private fun ExchangeRatesScreenWidePreview() {
    CompositionLocalProvider(LocalPairwiseWidthClass provides PairwiseWidthClass.Expanded) {
        PairwiseTheme(darkTheme = false) {
            Surface(color = LocalPairwiseColors.current.background) {
                ExchangeRatesScreen(
                    state = previewExchangeRatesData(),
                    onOpenPair = {},
                    onRateClick = {},
                    onSwap = {},
                    onRefresh = {},
                    onRetry = {},
                )
            }
        }
    }
}

@Preview(name = "Loading")
@PreviewFontScale
@Composable
private fun ExchangeRatesScreenLoadingPreview() {
    PairwiseTheme {
        Surface(color = LocalPairwiseColors.current.background) {
            ExchangeRatesScreen(
                state = previewExchangeRatesLoading(),
                onOpenPair = {},
                onRateClick = {},
                onSwap = {},
                onRefresh = {},
                onRetry = {},
            )
        }
    }
}

@Preview(name = "Error")
@PreviewFontScale
@Composable
private fun ExchangeRatesScreenErrorPreview() {
    PairwiseTheme {
        Surface(color = LocalPairwiseColors.current.background) {
            ExchangeRatesScreen(
                state = previewExchangeRatesError(),
                onOpenPair = {},
                onRateClick = {},
                onSwap = {},
                onRefresh = {},
                onRetry = {},
            )
        }
    }
}
