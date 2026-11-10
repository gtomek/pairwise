package uk.org.tomek.talary.ui.rates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.talary.resources.Res
import uk.org.tomek.talary.resources.app_name
import uk.org.tomek.talary.resources.rates_as_of
import uk.org.tomek.talary.resources.rates_change
import uk.org.tomek.talary.resources.rates_empty
import uk.org.tomek.talary.resources.rates_error_load
import uk.org.tomek.talary.resources.rates_error_refresh
import uk.org.tomek.talary.resources.rates_header
import uk.org.tomek.talary.resources.rates_refresh
import uk.org.tomek.talary.resources.rates_retry
import uk.org.tomek.talary.resources.rates_source
import uk.org.tomek.talary.ui.format.formatRate
import uk.org.tomek.talary.ui.rates.model.CurrencyOption
import uk.org.tomek.talary.ui.rates.model.ExchangeRateUi
import uk.org.tomek.talary.ui.rates.model.ExchangeRatesUiState
import uk.org.tomek.talary.ui.theme.TalaryTheme

@Composable
fun ExchangeRatesScreen(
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
                    if (!state.isLoading) {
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

            if (state.isLoading && state.rates.isNotEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    state.isLoading && state.rates.isEmpty() ->
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

                    state.error != null && state.rates.isEmpty() ->
                        ErrorContent(
                            onRetry = onRetry,
                            modifier = Modifier.align(Alignment.Center),
                        )

                    else -> RatesContent(state = state, onRetry = onRetry)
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

@Composable
private fun RatesContent(
    state: ExchangeRatesUiState,
    onRetry: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    ) {
        state.error?.let {
            item {
                RefreshErrorBanner(onRetry = onRetry)
            }
        }

        state.date?.let { date ->
            item {
                Text(
                    text = stringResource(Res.string.rates_as_of, date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
        }

        if (state.rates.isEmpty()) {
            item {
                Text(
                    text = stringResource(Res.string.rates_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            }
        } else {
            items(state.rates, key = { it.code }) { rate ->
                RateRow(rate)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        item {
            Text(
                text = stringResource(Res.string.rates_source),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }
    }
}

@Composable
private fun RefreshErrorBanner(onRetry: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(Res.string.rates_error_refresh),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onRetry) { Text(stringResource(Res.string.rates_retry)) }
    }
}

@Composable
private fun RateRow(rate: ExchangeRateUi) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = rate.code,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = rate.name,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = formatRate(rate.rate),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun ErrorContent(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.rates_error_load),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) { Text(stringResource(Res.string.rates_retry)) }
    }
}

@Preview
@Composable
private fun ExchangeRatesScreenPreview() {
    TalaryTheme {
        ExchangeRatesScreen(
            state = ExchangeRatesUiState(
                baseCurrency = "PLN",
                availableCurrencies = listOf(
                    CurrencyOption("PLN", "Polish Złoty"),
                    CurrencyOption("EUR", "Euro"),
                    CurrencyOption("GBP", "British Pound"),
                    CurrencyOption("USD", "United States Dollar"),
                ),
                date = "2026-11-06",
                rates = listOf(
                    ExchangeRateUi(code = "EUR", name = "Euro", rate = 0.2321),
                    ExchangeRateUi(code = "GBP", name = "British Pound", rate = 0.1973),
                    ExchangeRateUi(code = "USD", name = "United States Dollar", rate = 0.2718),
                ),
                ratesBaseCurrency = "PLN",
                isLoading = false,
            ),
            onBaseCurrencySelected = {},
            onRetry = {},
        )
    }
}
