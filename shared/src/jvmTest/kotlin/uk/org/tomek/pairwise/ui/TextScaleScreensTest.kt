@file:Suppress("MagicNumber")

package uk.org.tomek.pairwise.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.ui.detail.RateDetailScreen
import uk.org.tomek.pairwise.ui.detail.previewDetailState
import uk.org.tomek.pairwise.ui.rates.ExchangeRatesScreen
import uk.org.tomek.pairwise.ui.rates.model.ExchangeRateUi
import uk.org.tomek.pairwise.ui.rates.previewExchangeRatesData
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TextScaleScreensTest {

    private val longRates = listOf(
        ExchangeRateUi(
            code = "CHF",
            name = "Swiss Franc",
            rate = 1_234_567.89,
            deltaPct = 12.34,
        ),
        ExchangeRateUi(
            code = "GBP",
            name = "British Pound Sterling (United Kingdom)",
            rate = 0.00012345,
            deltaPct = -0.55,
        ),
        ExchangeRateUi(
            code = "USD",
            name = "United States Dollar",
            rate = 123.456789,
            deltaPct = 0.12,
        ),
        ExchangeRateUi(
            code = "PLN",
            name = "Polish Złoty",
            rate = 4.3121,
            deltaPct = 1.25,
        ),
    )

    @Test
    fun exchangeRatesScreenAtDoubleTextScaleFitsAndStaysInteractive() = runComposeUiTest {
        var clicked: String? = null

        setContent {
            DoubleTextScaleFrame {
                PairwiseTheme {
                    ExchangeRatesScreen(
                        state = previewExchangeRatesData(rates = longRates),
                        onSwap = {},
                        onRefresh = {},
                        onRetry = {},
                        onOpenPair = {},
                        onRateClick = { clicked = it },
                    )
                }
            }
        }

        onNodeWithTag(TestTags.RATES_SCREEN).assertExists()
        onNodeWithTag(TestTags.RATES_SEARCH).assertExists()
        onNodeWithTag(TestTags.RATES_SWAP).assertExists()
        onNodeWithTag(TestTags.RATES_PAIR).assertExists()
        onNodeWithText("6 Nov 2026").assertExists()

        onNodeWithTag(TestTags.RATES_LIST)
            .performScrollToNode(hasTestTag(TestTags.rateRow("CHF")))
        onNodeWithTag(TestTags.rateRow("CHF"))
            .assertExists()
            .assertIsSelected()
            .performClick()
        waitForIdle()

        assertEquals("CHF", clicked)

        onNodeWithTag(TestTags.RATES_LIST)
            .performScrollToNode(hasTestTag(TestTags.rateRow("GBP")))
        onNodeWithTag(TestTags.rateRow("GBP")).assertExists()
        onNodeWithTag(TestTags.rateRow("GBP")).performClick()
        waitForIdle()

        assertEquals("GBP", clicked)
    }

    @Test
    fun detailScreenAtDoubleTextScaleKeepsControlsUsable() = runComposeUiTest {
        val state = mutableStateOf(previewDetailState())
        var selectedPeriod: ChartPeriod? = null
        var amount: String? = null
        var tableToggled = false

        setContent {
            DoubleTextScaleFrame {
                PairwiseTheme {
                    RateDetailScreen(
                        state = state.value,
                        deltaPct = -0.55,
                        baseName = "Euro",
                        quoteName = "Swiss Franc",
                        onBack = {},
                        onSwap = {},
                        onOpenPair = {},
                        onPeriodChange = {
                            selectedPeriod = it
                            state.value = state.value.copy(period = it)
                        },
                        onRetry = {},
                        onAmountChange = {
                            amount = it
                            state.value = state.value.copy(amount = it)
                        },
                        onTableToggle = {
                            tableToggled = true
                            state.value = state.value.copy(tableOpen = !state.value.tableOpen)
                        },
                    )
                }
            }
        }

        onNodeWithTag(TestTags.DETAIL_SCREEN).assertExists()
        onNodeWithTag(TestTags.DETAIL_LIST).assertExists()
        onNodeWithText("12 Nov 2026").assertExists()

        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.detailPeriod(ChartPeriod.M1)))
        onNodeWithTag(TestTags.detailPeriod(ChartPeriod.M1)).performClick()
        waitForIdle()

        assertEquals(ChartPeriod.M1, selectedPeriod)
        onNodeWithTag(TestTags.detailPeriod(ChartPeriod.M1)).assertIsSelected()

        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_AMOUNT))
        onNodeWithTag(TestTags.DETAIL_AMOUNT).performTextReplacement("250")
        waitForIdle()

        assertEquals("250", amount)
        onNodeWithText("230.8", substring = true).assertExists()

        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_TABLE_TOGGLE))
        onNodeWithTag(TestTags.DETAIL_TABLE_TOGGLE).performClick()
        waitForIdle()

        assertTrue(tableToggled)
        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_TABLE))
        onNodeWithTag(TestTags.DETAIL_TABLE).assertExists()
    }

    @Test
    fun detailScreenAtDoubleTextScaleShowsLongConvertedResult() = runComposeUiTest {
        val base = previewDetailState()
        val longState = base.copy(
            latest = base.latest?.copy(rate = 123_456.78),
        )

        setContent {
            DoubleTextScaleFrame {
                PairwiseTheme {
                    RateDetailScreen(
                        state = longState,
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
        }

        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_AMOUNT))
        onNodeWithTag(TestTags.DETAIL_AMOUNT).assertExists()
        onNodeWithText("12,345,678.00").assertExists()
    }

    @Test
    fun chartHeaderLeavesUsableWidthForTitleAtDoubleTextScale() = runComposeUiTest {
        setContent {
            DoubleTextScaleFrame {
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
        }

        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_CHART))
        onNodeWithText("EUR / CHF · past week")
            .assertExists()
            .assertWidthIsAtLeast(150.dp)
    }
}

@Composable
private fun DoubleTextScaleFrame(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(density = density.density, fontScale = 2f),
    ) {
        Box(
            modifier = Modifier
                .width(320.dp)
                .fillMaxHeight(),
        ) {
            content()
        }
    }
}
