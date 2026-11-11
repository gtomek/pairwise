package uk.org.tomek.talary.ui.rates

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import uk.org.tomek.talary.ui.theme.TalaryTheme

/**
 * First load, or a base switch, while there are no rates to show yet.
 */
@Composable
internal fun ExchangeRatesLoadingScreen(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Preview
@Composable
private fun ExchangeRatesLoadingScreenPreview() {
    TalaryTheme {
        ExchangeRatesLoadingScreen()
    }
}
