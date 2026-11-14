package uk.org.tomek.pairwise.ui.rates

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import uk.org.tomek.pairwise.ui.rates.model.ExchangeRateUi
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ExchangeRatesScreenTest {

    @Test
    fun dataStateShowsRowsAndPairControls() = runComposeUiTest {
        setContent {
            PairwiseTheme {
                ExchangeRatesScreen(
                    state = previewExchangeRatesData(),
                    onSwap = {},
                    onRefresh = {},
                    onRetry = {},
                    onOpenPair = {},
                    onRateClick = {},
                )
            }
        }

        onNodeWithTag(TestTags.RatesScreen).assertExists()
        onNodeWithTag(TestTags.RatesSearch).assertExists()
        onNodeWithTag(TestTags.RatesSwap).assertExists()
        onNodeWithTag(TestTags.RatesPair).assertExists()
        onNodeWithTag(TestTags.rateRow("CHF")).assertExists()
        onNodeWithTag(TestTags.rateRow("GBP")).assertExists()
        onNodeWithTag(TestTags.rateRow("PLN")).assertExists()
        onNodeWithTag(TestTags.rateRow("USD")).assertExists()
    }

    @Test
    fun errorStateInvokesRetry() = runComposeUiTest {
        var retried = false

        setContent {
            PairwiseTheme {
                ExchangeRatesScreen(
                    state = previewExchangeRatesError(),
                    onSwap = {},
                    onRefresh = {},
                    onRetry = { retried = true },
                    onOpenPair = {},
                    onRateClick = {},
                )
            }
        }

        onNodeWithTag(TestTags.RatesRetry).performClick()

        assertTrue(retried)
    }

    @Test
    fun searchFiltersRows() = runComposeUiTest {
        setContent {
            PairwiseTheme {
                ExchangeRatesScreen(
                    state = previewExchangeRatesData(),
                    onSwap = {},
                    onRefresh = {},
                    onRetry = {},
                    onOpenPair = {},
                    onRateClick = {},
                )
            }
        }

        onNodeWithTag(TestTags.RatesSearch).performTextInput("GBP")

        onNodeWithTag(TestTags.rateRow("GBP")).assertExists()
        onNodeWithTag(TestTags.rateRow("USD")).assertDoesNotExist()
        onNodeWithTag(TestTags.rateRow("CHF")).assertDoesNotExist()
    }

    @Test
    fun showMoreRevealsTheNextPage() = runComposeUiTest {
        val rates = (0 until 40).map { index ->
            ExchangeRateUi(
                code = "A${index.toString().padStart(2, '0')}",
                name = "Currency $index",
                rate = 1.0 + index,
                deltaPct = 0.1,
            )
        }

        setContent {
            PairwiseTheme {
                ExchangeRatesScreen(
                    state = previewExchangeRatesData(rates = rates),
                    onSwap = {},
                    onRefresh = {},
                    onRetry = {},
                    onOpenPair = {},
                    onRateClick = {},
                )
            }
        }

        onNodeWithTag(TestTags.RatesList)
            .performScrollToNode(hasTestTag(TestTags.rateRow("A31")))
        onNodeWithTag(TestTags.rateRow("A31")).assertExists()

        onNodeWithTag(TestTags.RatesList)
            .performScrollToNode(hasTestTag(TestTags.RatesShowMore))
        onNodeWithTag(TestTags.RatesShowMore).performClick()

        onNodeWithTag(TestTags.RatesList)
            .performScrollToNode(hasTestTag(TestTags.rateRow("A39")))
        onNodeWithTag(TestTags.rateRow("A32")).assertExists()
        onNodeWithTag(TestTags.rateRow("A39")).assertExists()
    }

    @Test
    fun rowAndAppBarActionsReportTheirTargets() = runComposeUiTest {
        var selected: String? = null
        var swapped = false
        var pairOpened = false

        setContent {
            PairwiseTheme {
                ExchangeRatesScreen(
                    state = previewExchangeRatesData(),
                    onSwap = { swapped = true },
                    onRefresh = {},
                    onRetry = {},
                    onOpenPair = { pairOpened = true },
                    onRateClick = { selected = it },
                )
            }
        }

        onNodeWithTag(TestTags.rateRow("USD")).performClick()
        onNodeWithTag(TestTags.RatesSwap).performClick()
        onNodeWithTag(TestTags.RatesPair).performClick()

        assertEquals("USD", selected)
        assertTrue(swapped)
        assertTrue(pairOpened)
    }
}
