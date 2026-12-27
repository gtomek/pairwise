package uk.org.tomek.pairwise.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.ui.detail.PeriodControl
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class TextScaleControlsTest {

    @Test
    fun ratesAppBarControlsStayReachableAtLargeText() = runComposeUiTest {
        var refreshes = 0
        var themeToggles = 0
        var swaps = 0
        var pairOpens = 0

        setContent {
            LargeTextContainer {
                RatesAppBar(
                    pair = CurrencyPair("EUR", "CHF"),
                    onSwap = { swaps += 1 },
                    onOpenPair = { pairOpens += 1 },
                    onRefresh = { refreshes += 1 },
                    swapLabel = "Swap currencies",
                    pairLabel = "Open currency pair",
                    refreshLabel = "Refresh rates",
                    darkTheme = false,
                    onToggleTheme = { themeToggles += 1 },
                    themeLabel = "Switch to dark theme",
                    isBusy = false,
                    refreshStateLabel = null,
                )
            }
        }

        onNodeWithTag(TestTags.RATES_REFRESH)
            .assertExists()
            .assertHasClickAction()
            .performClick()
        onNodeWithTag(TestTags.RATES_THEME)
            .assertExists()
            .assertHasClickAction()
            .performClick()
        onNodeWithTag(TestTags.RATES_SWAP)
            .assertExists()
            .assertHasClickAction()
            .performClick()
        onNodeWithTag(TestTags.RATES_PAIR)
            .assertExists()
            .assertHasClickAction()
            .assertHeightIsAtLeast(48.dp)
            .performClick()

        assertEquals(1, refreshes)
        assertEquals(1, themeToggles)
        assertEquals(1, swaps)
        assertEquals(1, pairOpens)
    }

    @Test
    fun detailAppBarControlsStayReachableAtLargeText() = runComposeUiTest {
        var backs = 0
        var swaps = 0
        var pairOpens = 0

        setContent {
            LargeTextContainer {
                DetailAppBar(
                    pair = CurrencyPair("EUR", "CHF"),
                    onBack = { backs += 1 },
                    onSwap = { swaps += 1 },
                    onOpenPair = { pairOpens += 1 },
                    backLabel = "Rates",
                    swapLabel = "Swap currencies",
                    pairLabel = "Open currency pair",
                )
            }
        }

        onNodeWithTag(TestTags.DETAIL_BACK)
            .assertExists()
            .assertHasClickAction()
            .assertHeightIsAtLeast(44.dp)
            .performClick()
        onNodeWithTag(TestTags.DETAIL_SWAP)
            .assertExists()
            .assertHasClickAction()
            .performClick()
        onNodeWithTag(TestTags.DETAIL_PAIR)
            .assertExists()
            .assertHasClickAction()
            .assertHeightIsAtLeast(48.dp)
            .performClick()

        assertEquals(1, backs)
        assertEquals(1, swaps)
        assertEquals(1, pairOpens)
    }

    @Test
    fun searchFieldGrowsAndAcceptsInputAtLargeText() = runComposeUiTest {
        var query = ""

        setContent {
            LargeTextContainer {
                var text by remember { mutableStateOf("") }
                PairwiseSearchField(
                    value = text,
                    onValueChange = {
                        text = it
                        query = it
                    },
                    label = "Currency",
                    placeholder = "Search currencies...",
                    testTag = TestTags.RATES_SEARCH,
                )
            }
        }

        onNodeWithTag(TestTags.RATES_SEARCH)
            .assertExists()
            .assertHasClickAction()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
            .performTextInput("GBP")

        waitForIdle()
        assertEquals("GBP", query)
    }

    @Test
    fun inlineErrorRetryRemainsClickableAtLargeText() = runComposeUiTest {
        var retries = 0

        setContent {
            LargeTextContainer {
                InlineError(
                    title = "Couldn't load rates",
                    message = "Check your connection and try again.",
                    onRetry = { retries += 1 },
                    retryTestTag = TestTags.RATES_RETRY,
                )
            }
        }

        onNodeWithTag(TestTags.RATES_RETRY)
            .assertExists()
            .assertHasClickAction()
            .assertHeightIsAtLeast(44.dp)
            .performClick()

        assertEquals(1, retries)
    }

    @Test
    fun periodControlRemainsSelectableAtLargeText() = runComposeUiTest {
        var selected: ChartPeriod? = null

        setContent {
            LargeTextContainer {
                PeriodControl(
                    selected = ChartPeriod.W1,
                    onSelect = { selected = it },
                )
            }
        }

        ChartPeriod.entries.forEach { period ->
            val tab = onNodeWithTag(TestTags.detailPeriod(period))
                .assertExists()
                .assertHasClickAction()
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
                .assertHeightIsAtLeast(48.dp)
            if (period == ChartPeriod.W1) {
                tab.assertIsSelected()
            }
        }

        onNodeWithTag(TestTags.detailPeriod(ChartPeriod.M1)).performClick()
        assertEquals(ChartPeriod.M1, selected)
    }
}

@Composable
private fun LargeTextContainer(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 2f)) {
        PairwiseTheme {
            Box(modifier = Modifier.width(320.dp)) {
                content()
            }
        }
    }
}
