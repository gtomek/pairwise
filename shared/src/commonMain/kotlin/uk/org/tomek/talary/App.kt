package uk.org.tomek.talary

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import uk.org.tomek.talary.di.AppGraph
import uk.org.tomek.talary.ui.rates.ExchangeRatesScreen
import uk.org.tomek.talary.ui.theme.TalaryTheme

/**
 * Composition root shared by every platform entry point.
 *
 * The graph is created once by the platform and passed down; feature screens own their view
 * models, so this only supplies the graph-backed view model factory and the app theme.
 */
@Composable
fun App(appGraph: AppGraph) {
    CompositionLocalProvider(
        LocalMetroViewModelFactory provides appGraph.metroViewModelFactory,
    ) {
        TalaryTheme {
            ExchangeRatesScreen()
        }
    }
}
