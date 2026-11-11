package uk.org.tomek.talary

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
import uk.org.tomek.talary.di.AppGraph
import uk.org.tomek.talary.ui.components.TalaryPhoneColumn
import uk.org.tomek.talary.ui.rates.ExchangeRatesScreen
import uk.org.tomek.talary.ui.theme.LocalTalaryColors
import uk.org.tomek.talary.ui.theme.TalaryTheme

/**
 * Composition root shared by every platform entry point.
 *
 * The graph is created once by the platform and passed down; feature screens own their view
 * models, so this only supplies the graph-backed view model factory, the app theme, the
 * system-bar insets and the centred phone column used by desktop and web.
 */
@Composable
fun App(appGraph: AppGraph) {
    CompositionLocalProvider(
        LocalMetroViewModelFactory provides appGraph.metroViewModelFactory,
    ) {
        TalaryTheme {
            val colors = LocalTalaryColors.current
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                TalaryPhoneColumn {
                    ExchangeRatesScreen()
                }
            }
        }
    }
}
