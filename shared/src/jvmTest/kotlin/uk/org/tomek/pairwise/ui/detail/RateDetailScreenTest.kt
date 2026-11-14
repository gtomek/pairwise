package uk.org.tomek.pairwise.ui.detail

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.domain.rates.RatesError
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class RateDetailScreenTest {

    @Test
    fun defaultPeriodIsOneWeek() = runComposeUiTest {
        setContent {
            PairwiseTheme {
                RateDetailScreen(
                    state = previewDetailState(),
                    deltaPct = 0.25,
                    baseName = "Euro",
                    quoteName = "Swiss Franc",
                    onBack = {},
                    onSwap = {},
                    onOpenPair = {},
                    onPeriodChange = {},
                    onRetry = {},
                    onAmountChange = {},
                    onTableToggle = {},
                )
            }
        }

        onNodeWithTag(TestTags.DetailScreen).assertExists()
        onNodeWithTag(TestTags.DetailChart).assertExists()
        onNodeWithText("EUR / CHF · past week").assertExists()
    }

    @Test
    fun periodButtonsReportTheSelectedPeriod() = runComposeUiTest {
        var selected: ChartPeriod? = null

        setContent {
            PairwiseTheme {
                RateDetailScreen(
                    state = previewDetailState(),
                    deltaPct = 0.25,
                    baseName = "Euro",
                    quoteName = "Swiss Franc",
                    onBack = {},
                    onSwap = {},
                    onOpenPair = {},
                    onPeriodChange = { selected = it },
                    onRetry = {},
                    onAmountChange = {},
                    onTableToggle = {},
                )
            }
        }

        onNodeWithTag(TestTags.detailPeriod(ChartPeriod.M1)).performClick()
        assertEquals(ChartPeriod.M1, selected)
    }

    @Test
    fun backSwapAndPairActionsAreForwarded() = runComposeUiTest {
        var backed = false
        var swapped = false
        var pairOpened = false

        setContent {
            PairwiseTheme {
                RateDetailScreen(
                    state = previewDetailState(),
                    deltaPct = 0.25,
                    baseName = "Euro",
                    quoteName = "Swiss Franc",
                    onBack = { backed = true },
                    onSwap = { swapped = true },
                    onOpenPair = { pairOpened = true },
                    onPeriodChange = {},
                    onRetry = {},
                    onAmountChange = {},
                    onTableToggle = {},
                )
            }
        }

        onNodeWithTag(TestTags.DetailBack).performClick()
        onNodeWithTag(TestTags.DetailSwap).performClick()
        onNodeWithTag(TestTags.DetailPair).performClick()

        assertTrue(backed)
        assertTrue(swapped)
        assertTrue(pairOpened)
    }

    @Test
    fun amountInputIsForwarded() = runComposeUiTest {
        var amount: String? = null

        setContent {
            PairwiseTheme {
                RateDetailScreen(
                    state = previewDetailState(),
                    deltaPct = 0.25,
                    baseName = "Euro",
                    quoteName = "Swiss Franc",
                    onBack = {},
                    onSwap = {},
                    onOpenPair = {},
                    onPeriodChange = {},
                    onRetry = {},
                    onAmountChange = { amount = it },
                    onTableToggle = {},
                )
            }
        }

        onNodeWithTag(TestTags.DetailList)
            .performScrollToNode(hasTestTag(TestTags.DetailAmount))
        onNodeWithTag(TestTags.DetailAmount).performTextReplacement("250")

        assertEquals("250", amount)
    }

    @Test
    fun tableToggleIsForwardedAndOpenTableRenders() = runComposeUiTest {
        var toggled = false

        setContent {
            PairwiseTheme {
                RateDetailScreen(
                    state = previewDetailState(),
                    deltaPct = 0.25,
                    baseName = "Euro",
                    quoteName = "Swiss Franc",
                    onBack = {},
                    onSwap = {},
                    onOpenPair = {},
                    onPeriodChange = {},
                    onRetry = {},
                    onAmountChange = {},
                    onTableToggle = { toggled = true },
                )
            }
        }

        onNodeWithTag(TestTags.DetailList)
            .performScrollToNode(hasTestTag(TestTags.DetailTableToggle))
        onNodeWithTag(TestTags.DetailTableToggle).performClick()
        onNodeWithTag(TestTags.DetailTable).assertDoesNotExist()

        assertTrue(toggled)
    }

    @Test
    fun openTableShowsTheSeries() = runComposeUiTest {
        setContent {
            PairwiseTheme {
                RateDetailScreen(
                    state = previewDetailState(tableOpen = true),
                    deltaPct = 0.25,
                    baseName = "Euro",
                    quoteName = "Swiss Franc",
                    onBack = {},
                    onSwap = {},
                    onOpenPair = {},
                    onPeriodChange = {},
                    onRetry = {},
                    onAmountChange = {},
                    onTableToggle = {},
                )
            }
        }

        onNodeWithTag(TestTags.DetailList)
            .performScrollToNode(hasTestTag(TestTags.DetailTable))
        onNodeWithTag(TestTags.DetailTable).assertExists()
    }

    @Test
    fun chartFailureRetries() = runComposeUiTest {
        var retried = false

        setContent {
            PairwiseTheme {
                RateDetailScreen(
                    state = previewDetailState(
                        seriesStatus = DetailLoad.Failed(RatesError.Network),
                    ),
                    deltaPct = 0.25,
                    baseName = "Euro",
                    quoteName = "Swiss Franc",
                    onBack = {},
                    onSwap = {},
                    onOpenPair = {},
                    onPeriodChange = {},
                    onRetry = { retried = true },
                    onAmountChange = {},
                    onTableToggle = {},
                )
            }
        }

        onNodeWithTag(TestTags.DetailRetry).performClick()

        assertTrue(retried)
    }
}
