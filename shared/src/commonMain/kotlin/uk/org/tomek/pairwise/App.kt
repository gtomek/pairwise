package uk.org.tomek.pairwise

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import uk.org.tomek.pairwise.di.AppGraph
import uk.org.tomek.pairwise.ui.components.PairwiseAppFrame
import uk.org.tomek.pairwise.ui.rates.ExchangeRatesScreen
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme

/**
 * Composition root shared by every platform entry point.
 *
 * The graph is created once by the platform and passed down; feature screens own their view
 * models, so this only supplies the graph-backed view model factory, the app theme, the
 * system-bar insets and the width-capped, centred app frame.
 */
@Composable
fun App(appGraph: AppGraph) {
    CompositionLocalProvider(
        LocalMetroViewModelFactory provides appGraph.metroViewModelFactory,
    ) {
        PairwiseTheme {
            val colors = LocalPairwiseColors.current
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                PairwiseAppFrame {
                    ExchangeRatesScreen()
                }
            }
        }
    }
}
