package uk.org.tomek.pairwise.ui.detail

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairRate
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.domain.rates.RatesError
import uk.org.tomek.pairwise.testing.FakeDetailRepository
import uk.org.tomek.pairwise.testing.FakePairPreferences
import uk.org.tomek.pairwise.testing.FakeTimeProvider
import uk.org.tomek.pairwise.ui.selection.SelectedPair
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class RateDetailScreenTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun openingNonDefaultPairRendersRequestedPairImmediately() = runComposeUiTest {
        val requested = CurrencyPair("GBP", "CHF")
        val repository = FakeDetailRepository().apply { rateGate = CompletableDeferred() }
        val viewModel = RateDetailViewModel(
            repository,
            SelectedPair(FakePairPreferences(stored = requested)),
            FakeTimeProvider(),
        )

        setContent {
            PairwiseTheme {
                RateDetailScreen(
                    deltaPct = null,
                    baseName = "British Pound",
                    quoteName = "Swiss Franc",
                    onBack = {},
                    onSwap = {},
                    onOpenPair = {},
                    viewModel = viewModel,
                )
            }
        }

        onNodeWithTag(TestTags.DETAIL_SCREEN).assertExists()
        onNodeWithText("GBP / CHF").assertExists()
        onNodeWithText("EUR / CHF").assertDoesNotExist()
    }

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

        onNodeWithTag(TestTags.DETAIL_SCREEN).assertExists()
        onNodeWithTag(TestTags.DETAIL_CHART).assertExists()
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
    fun periodTabsExposeSelectedTabSemantics() = runComposeUiTest {
        setContent {
            PairwiseTheme {
                RateDetailScreen(
                    state = previewDetailState(period = ChartPeriod.M3),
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

        ChartPeriod.entries.forEach { period ->
            val tab = onNodeWithTag(TestTags.detailPeriod(period))
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
                .assertHasClickAction()
            if (period == ChartPeriod.M3) {
                tab.assertIsSelected()
            } else {
                tab.assertIsNotSelected()
            }
        }
    }

    @Test
    fun periodTabsMeetMinimumTouchTargetSize() = runComposeUiTest {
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

        ChartPeriod.entries.forEach { period ->
            onNodeWithTag(TestTags.detailPeriod(period))
                .assertWidthIsAtLeast(48.dp)
                .assertHeightIsAtLeast(48.dp)
        }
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

        onNodeWithTag(TestTags.DETAIL_BACK)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHasClickAction()
            .performClick()
        onNodeWithTag(TestTags.DETAIL_SWAP).performClick()
        onNodeWithTag(TestTags.DETAIL_PAIR)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHasClickAction()
            .assertContentDescriptionEquals("EUR \u2192 CHF, Open currency pair")
            .performClick()

        assertTrue(backed)
        assertTrue(swapped)
        assertTrue(pairOpened)
    }

    @Test
    fun rootDetailOmitsBackActionAndKeepsOtherControls() = runComposeUiTest {
        setContent {
            PairwiseTheme {
                RateDetailScreen(
                    state = previewDetailState(),
                    deltaPct = 0.25,
                    baseName = "Euro",
                    quoteName = "Swiss Franc",
                    onBack = null,
                    onSwap = {},
                    onOpenPair = {},
                    onPeriodChange = {},
                    onRetry = {},
                    onAmountChange = {},
                    onTableToggle = {},
                )
            }
        }

        onNodeWithTag(TestTags.DETAIL_SCREEN).assertExists()
        onNodeWithTag(TestTags.DETAIL_BACK).assertDoesNotExist()
        onNodeWithTag(TestTags.DETAIL_SWAP).assertExists()
        onNodeWithTag(TestTags.DETAIL_PAIR).assertExists()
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

        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_AMOUNT))
        onNodeWithTag(TestTags.DETAIL_AMOUNT).performTextReplacement("250")
        waitForIdle()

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

        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_TABLE_TOGGLE))
        onNodeWithTag(TestTags.DETAIL_TABLE_TOGGLE).performClick()
        onNodeWithTag(TestTags.DETAIL_TABLE).assertDoesNotExist()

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

        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_TABLE))
        onNodeWithTag(TestTags.DETAIL_TABLE).assertExists()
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

        onNodeWithTag(TestTags.DETAIL_RETRY)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHasClickAction()
            .performClick()

        assertTrue(retried)
    }
}
