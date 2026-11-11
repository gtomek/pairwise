package uk.org.tomek.talary

import androidx.compose.runtime.Composable
import uk.org.tomek.talary.ui.rates.ExchangeRatesScreen
import uk.org.tomek.talary.ui.theme.TalaryTheme

/**
 * Composition root shared by every platform entry point.
 *
 * Feature screens own their view models, so this only supplies the app theme.
 */
@Composable
fun App() {
    TalaryTheme {
        ExchangeRatesScreen()
    }
}
