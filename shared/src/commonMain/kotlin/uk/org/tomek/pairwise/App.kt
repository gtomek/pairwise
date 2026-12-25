package uk.org.tomek.pairwise

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import dev.zacsweers.metrox.viewmodel.metroViewModel
import uk.org.tomek.pairwise.di.AppGraph
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.persistence.ThemePreference
import uk.org.tomek.pairwise.ui.PlatformBackHandler
import uk.org.tomek.pairwise.ui.PlatformThemeChrome
import uk.org.tomek.pairwise.ui.components.PairwiseAppFrame
import uk.org.tomek.pairwise.ui.detail.RateDetailScreen
import uk.org.tomek.pairwise.ui.detail.RateDetailViewModel
import uk.org.tomek.pairwise.ui.rates.ExchangeRatesScreen
import uk.org.tomek.pairwise.ui.rates.ExchangeRatesViewModel
import uk.org.tomek.pairwise.ui.rates.model.ExchangeRatesUiState
import uk.org.tomek.pairwise.ui.sheet.PairSheet
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import uk.org.tomek.pairwise.ui.theme.ThemeViewModel

/**
 * Composition root shared by every platform entry point.
 *
 * The graph is created once by the platform and passed down; this supplies the graph-backed
 * view model factory, the app theme, the system-bar insets, the width-capped app frame, and
 * the small amount of navigation the app has: the rates board is the root destination and a
 * tapped row opens the pair's detail screen. A detail screen opened directly from a deep link
 * or widget is itself a root destination with no back navigation to the rates board.
 */
@Composable
fun App(
    appGraph: AppGraph,
    initialPair: CurrencyPair? = null,
    initialPairToken: Long = 0L,
    initialOpenDetail: Boolean = false,
) {
    CompositionLocalProvider(
        LocalMetroViewModelFactory provides appGraph.metroViewModelFactory,
    ) {
        val themeViewModel: ThemeViewModel = metroViewModel()
        val savedTheme by themeViewModel.preference.collectAsStateWithLifecycle()
        val systemDark = isSystemInDarkTheme()
        val darkTheme = savedTheme?.let { it == ThemePreference.Dark } ?: systemDark

        PlatformThemeChrome(darkTheme)
        PairwiseTheme(darkTheme = darkTheme) {
            PairwiseAppContent(
                initialPair = initialPair,
                initialPairToken = initialPairToken,
                initialOpenDetail = initialOpenDetail,
                darkTheme = darkTheme,
                onToggleTheme = { themeViewModel.toggle(darkTheme) },
            )
        }
    }
}

private enum class AppRoute { Rates, Detail }

@Composable
internal fun PairwiseAppContent(
    initialPair: CurrencyPair?,
    initialPairToken: Long,
    initialOpenDetail: Boolean,
    ratesViewModel: ExchangeRatesViewModel = metroViewModel(),
    detailViewModel: RateDetailViewModel = metroViewModel(),
    darkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
) {
    val colors = LocalPairwiseColors.current
    val ratesState by ratesViewModel.state.collectAsStateWithLifecycle()

    var routeName by rememberSaveable { mutableStateOf(AppRoute.Rates.name) }
    var sheetVisible by rememberSaveable { mutableStateOf(false) }
    var detailIsRoot by rememberSaveable { mutableStateOf(false) }

    // A widget tap carries its pair into the app. The token makes a repeated tap select the
    // pair again even when that pair is already the current one.
    LaunchedEffect(initialPair, initialPairToken, initialOpenDetail) {
        if (initialPair != null) {
            ratesViewModel.selectPair(initialPair.base, initialPair.quote)
            if (initialOpenDetail) {
                sheetVisible = false
                detailIsRoot = true
                routeName = AppRoute.Detail.name
            }
        }
    }

    val route = runCatching { AppRoute.valueOf(routeName) }.getOrDefault(AppRoute.Rates)
    val saveableStateHolder = rememberSaveableStateHolder()

    val pair = ratesState.pair
    val deltaPct = when (val data = ratesState as? ExchangeRatesUiState.Data) {
        null -> null

        else -> if (pair.base == pair.quote) {
            0.0
        } else {
            data.rates.firstOrNull { it.code == pair.quote }?.deltaPct
        }
    }

    val detailCanNavigateBack = route == AppRoute.Detail && !detailIsRoot

    fun closeOverlay() {
        when {
            sheetVisible -> sheetVisible = false
            detailCanNavigateBack -> routeName = AppRoute.Rates.name
        }
    }

    // Root detail has no in-app history, so Android's default back action finishes the app.
    PlatformBackHandler(enabled = sheetVisible || detailCanNavigateBack) { closeOverlay() }

    // Desktop and web have no system back gesture, so Escape closes the top overlay.
    val rootFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { rootFocus.requestFocus() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .focusRequester(rootFocus)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                    val handled = sheetVisible || detailCanNavigateBack
                    if (handled) closeOverlay()
                    handled
                } else {
                    false
                }
            },
    ) {
        PairwiseAppFrame {
            // Each destination keeps its own saveable UI state (search query, scroll
            // position) while the other one is on screen.
            saveableStateHolder.SaveableStateProvider(routeName) {
                when (route) {
                    AppRoute.Rates -> ExchangeRatesScreen(
                        viewModel = ratesViewModel,
                        darkTheme = darkTheme,
                        onToggleTheme = onToggleTheme,
                        onOpenPair = { sheetVisible = true },
                        onRateClick = { code ->
                            ratesViewModel.selectQuote(code)
                            detailIsRoot = false
                            routeName = AppRoute.Detail.name
                        },
                    )

                    AppRoute.Detail -> RateDetailScreen(
                        deltaPct = deltaPct,
                        baseName = ratesState.baseCurrencyName,
                        quoteName = ratesState.quoteCurrencyName,
                        onBack = if (detailIsRoot) null else ({ routeName = AppRoute.Rates.name }),
                        onSwap = ratesViewModel::swapPair,
                        onOpenPair = { sheetVisible = true },
                        viewModel = detailViewModel,
                    )
                }
            }
        }

        if (sheetVisible) {
            PairSheet(
                pair = pair,
                currencies = ratesState.availableCurrencies,
                onDismiss = { sheetVisible = false },
                onPairChange = { next -> ratesViewModel.selectPair(next.base, next.quote) },
            )
        }
    }
}
