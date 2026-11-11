package uk.org.tomek.talary.ui.rates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.talary.resources.Res
import uk.org.tomek.talary.resources.rates_error_load
import uk.org.tomek.talary.resources.rates_retry
import uk.org.tomek.talary.ui.theme.TalaryTheme

/**
 * Load failed and there are no cached rates for the selected base.
 */
@Composable
internal fun ExchangeRatesErrorScreen(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.rates_error_load),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text(stringResource(Res.string.rates_retry))
        }
    }
}

@Preview(name = "Light Mode")
@Composable
private fun ExchangeRatesErrorScreenPreview() {
    TalaryTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ExchangeRatesErrorScreen(onRetry = {})
        }
    }
}

@Preview(name = "Dark Mode")
@Composable
private fun ExchangeRatesErrorScreenDarkPreview() {
    TalaryTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ExchangeRatesErrorScreen(onRetry = {})
        }
    }
}
