package uk.org.tomek.talary.ui.rates

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.talary.resources.Res
import uk.org.tomek.talary.resources.app_name
import uk.org.tomek.talary.resources.rates_change
import uk.org.tomek.talary.resources.rates_header
import uk.org.tomek.talary.resources.rates_refresh
import uk.org.tomek.talary.ui.rates.model.ExchangeRatesUiState
import uk.org.tomek.talary.ui.theme.TalaryTheme

/**
 * Stateful entry point: resolves the view model and hands its state to the stateless screen below.
 *
 * The view model is a parameter so callers, previews and tests can supply their own instance; the
 * default resolves it from the app's Metro graph.
 */
@Composable
fun ExchangeRatesScreen(
    modifier: Modifier = Modifier,
    viewModel: ExchangeRatesViewModel = metroViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ExchangeRatesScreen(
        state = state,
        onBaseCurrencySelected = viewModel::selectBaseCurrency,
        onRetry = viewModel::retry,
        modifier = modifier,
    )
}

/**
 * Exchange rates screen: app bar, base currency header, and the body for the current state.
 *
 * The state-dependent bodies live in their own screens so each one can be previewed without
 * reconstructing the whole app chrome.
 */
@Composable
internal fun ExchangeRatesScreen(
    state: ExchangeRatesUiState,
    onBaseCurrencySelected: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCurrencyPicker by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.app_name)) },
                actions = {
                    if (!state.isBusy) {
                        TextButton(onClick = onRetry) { Text(stringResource(Res.string.rates_refresh)) }
                    }
                },
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        ) {
            BaseCurrencyHeader(
                code = state.baseCurrency,
                name = state.baseCurrencyName,
                canChange = state.availableCurrencies.size > 1,
                onChangeClick = { showCurrencyPicker = true },
            )

            if (state is ExchangeRatesUiState.Data && state.isRefreshing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                when (state) {
                    is ExchangeRatesUiState.Loading ->
                        ExchangeRatesLoadingScreen()

                    is ExchangeRatesUiState.Error ->
                        ExchangeRatesErrorScreen(onRetry = onRetry)

                    is ExchangeRatesUiState.Data ->
                        ExchangeRatesContentScreen(state = state, onRetry = onRetry)
                }
            }
        }
    }

    if (showCurrencyPicker) {
        CurrencyPickerSheet(
            currencies = state.availableCurrencies,
            selectedCode = state.baseCurrency,
            onSelected = { code ->
                showCurrencyPicker = false
                onBaseCurrencySelected(code)
            },
            onDismiss = { showCurrencyPicker = false },
        )
    }
}

@Composable
private fun BaseCurrencyHeader(
    code: String,
    name: String,
    canChange: Boolean,
    onChangeClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.rates_header, code),
                style = MaterialTheme.typography.headlineMedium,
            )
            if (name != code) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (canChange) {
            TextButton(onClick = onChangeClick) {
                Text(stringResource(Res.string.rates_change))
            }
        }
    }
}

@Preview
@Composable
private fun ExchangeRatesScreenPreview() {
    TalaryTheme {
        ExchangeRatesScreen(
            state = previewExchangeRatesData(),
            onBaseCurrencySelected = {},
            onRetry = {},
        )
    }
}
