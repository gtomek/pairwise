package uk.org.tomek.talary.ui.rates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.talary.resources.Res
import uk.org.tomek.talary.resources.rates_as_of
import uk.org.tomek.talary.resources.rates_empty
import uk.org.tomek.talary.resources.rates_error_refresh
import uk.org.tomek.talary.resources.rates_retry
import uk.org.tomek.talary.resources.rates_source
import uk.org.tomek.talary.ui.format.formatRate
import uk.org.tomek.talary.ui.rates.model.ExchangeRateUi
import uk.org.tomek.talary.ui.rates.model.ExchangeRatesUiState
import uk.org.tomek.talary.ui.theme.TalaryTheme

/**
 * Rates for the selected base, plus any inline refresh error and the data source note.
 *
 * Only [ExchangeRatesUiState.Data] reaches this screen, so an empty [ExchangeRatesUiState.Data.rates]
 * list means "no rates published", not "loading".
 */
@Composable
internal fun ExchangeRatesContentScreen(
    state: ExchangeRatesUiState.Data,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    ) {
        if (state.refreshFailed) {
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

@Preview(name = "Light Mode")
@Composable
private fun ExchangeRatesContentScreenPreview() {
    TalaryTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ExchangeRatesContentScreen(state = previewExchangeRatesData(), onRetry = {})
        }
    }
}

@Preview(name = "Dark Mode")
@Composable
private fun ExchangeRatesContentScreenDarkPreview() {
    TalaryTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ExchangeRatesContentScreen(state = previewExchangeRatesData(), onRetry = {})
        }
    }
}

@Preview(name = "Refresh error")
@Composable
private fun ExchangeRatesContentScreenRefreshErrorPreview() {
    TalaryTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ExchangeRatesContentScreen(
                state = previewExchangeRatesData(refreshFailed = true),
                onRetry = {},
            )
        }
    }
}

@Preview(name = "Empty")
@Composable
private fun ExchangeRatesContentScreenEmptyPreview() {
    TalaryTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ExchangeRatesContentScreen(
                state = previewExchangeRatesData(rates = emptyList()),
                onRetry = {},
            )
        }
    }
}
