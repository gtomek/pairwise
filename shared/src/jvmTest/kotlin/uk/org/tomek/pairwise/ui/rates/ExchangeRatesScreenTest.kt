package uk.org.tomek.pairwise.ui.rates

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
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

        onNodeWithTag(TestTags.RATES_SCREEN).assertExists()
        onNodeWithTag(TestTags.RATES_SEARCH).assertExists()
        onNodeWithTag(TestTags.RATES_REFRESH).assertExists()
        onNodeWithTag(TestTags.RATES_SWAP).assertExists()
        onNodeWithTag(TestTags.RATES_PAIR).assertExists()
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

        onNodeWithTag(TestTags.RATES_RETRY).performClick()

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

        onNodeWithTag(TestTags.RATES_SEARCH).performTextInput("GBP")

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

        onNodeWithTag(TestTags.RATES_LIST)
            .performScrollToNode(hasTestTag(TestTags.rateRow("A31")))
        onNodeWithTag(TestTags.rateRow("A31")).assertExists()

        onNodeWithTag(TestTags.RATES_LIST)
            .performScrollToNode(hasTestTag(TestTags.RATES_SHOW_MORE))
        onNodeWithTag(TestTags.RATES_SHOW_MORE)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHasClickAction()
            .performClick()

        onNodeWithTag(TestTags.RATES_LIST)
            .performScrollToNode(hasTestTag(TestTags.rateRow("A39")))
        onNodeWithTag(TestTags.rateRow("A32")).assertExists()
        onNodeWithTag(TestTags.rateRow("A39")).assertExists()
    }

    @Test
    fun themeToggleReportsDarkStateAndInvokesItsCallback() = runComposeUiTest {
        var toggled = 0

        setContent {
            PairwiseTheme(darkTheme = true) {
                ExchangeRatesScreen(
                    state = previewExchangeRatesData(),
                    onSwap = {},
                    onRefresh = {},
                    onRetry = {},
                    onOpenPair = {},
                    onRateClick = {},
                    darkTheme = true,
                    onToggleTheme = { toggled += 1 },
                )
            }
        }

        onNodeWithTag(TestTags.RATES_THEME).assertIsOn().performClick()
        onNodeWithTag(TestTags.RATES_REFRESH).assertExists()
        onNodeWithContentDescription("Switch to light theme").assertExists()

        assertEquals(1, toggled)
    }

    @Test
    fun refreshActionCanBeActivatedByPointerKeyboardAndAssistiveTechnology() = runComposeUiTest {
        var refreshed = 0

        setContent {
            PairwiseTheme {
                ExchangeRatesScreen(
                    state = previewExchangeRatesData(),
                    onSwap = {},
                    onRefresh = { refreshed += 1 },
                    onRetry = {},
                    onOpenPair = {},
                    onRateClick = {},
                )
            }
        }

        val refresh = onNodeWithTag(TestTags.RATES_REFRESH)
            .assertHasClickAction()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick))
        onNodeWithContentDescription("Refresh rates").assertHasClickAction()

        refresh.performClick()
        assertEquals(1, refreshed)

        refresh.requestFocus()
        refresh.assertIsFocused()
        refresh.performKeyInput { pressKey(Key.Enter) }
        assertEquals(2, refreshed)
        refresh.performKeyInput { pressKey(Key.Spacebar) }
        assertEquals(3, refreshed)

        refresh.performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(4, refreshed)
    }

    @Test
    fun refreshingActionIsDisabledAndExposesItsBusyState() = runComposeUiTest {
        var refreshed = 0

        setContent {
            PairwiseTheme {
                ExchangeRatesScreen(
                    state = previewExchangeRatesData(isRefreshing = true),
                    onSwap = {},
                    onRefresh = { refreshed += 1 },
                    onRetry = {},
                    onOpenPair = {},
                    onRateClick = {},
                )
            }
        }

        onNodeWithTag(TestTags.RATES_REFRESH)
            .assertIsNotEnabled()
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.StateDescription,
                    "Refreshing rates…",
                ),
            )
        assertEquals(0, refreshed)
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

        onNodeWithTag(TestTags.RATES_PAIR)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHasClickAction()
            .assertContentDescriptionEquals("EUR \u2192 CHF, Open currency pair")

        onNodeWithTag(TestTags.rateRow("USD")).performClick()
        onNodeWithTag(TestTags.RATES_SWAP).performClick()
        onNodeWithTag(TestTags.RATES_PAIR).performClick()

        assertEquals("USD", selected)
        assertTrue(swapped)
        assertTrue(pairOpened)
    }

    @Test
    fun rateRowsExposeButtonRoleAndSelectedState() = runComposeUiTest {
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

        onNodeWithTag(TestTags.rateRow("CHF"))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHasClickAction()
            .assertIsSelected()
        onNodeWithTag(TestTags.rateRow("USD"))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHasClickAction()
            .assertIsNotSelected()
    }
}
