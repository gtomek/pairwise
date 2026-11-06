package uk.org.tomek.talary

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import uk.org.tomek.talary.di.getKoin
import uk.org.tomek.talary.domain.repository.ExchangeRatesRepository
import uk.org.tomek.talary.ui.rates.ExchangeRatesScreen
import uk.org.tomek.talary.ui.rates.ExchangeRatesViewModel
import uk.org.tomek.talary.ui.theme.TalaryTheme

@Composable
fun App() {
    val viewModel = viewModel<ExchangeRatesViewModel> {
        ExchangeRatesViewModel(repository = getKoin().get<ExchangeRatesRepository>())
    }
    val state by viewModel.state.collectAsStateWithLifecycle()

    TalaryTheme {
        ExchangeRatesScreen(
            state = state,
            onBaseCurrencySelected = viewModel::selectBaseCurrency,
            onRetry = viewModel::retry,
        )
    }
}
