package uk.org.tomek.pairwise.ui.rates

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertAll
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import uk.org.tomek.pairwise.ui.components.SEARCH_STATUS_SETTLE_MILLIS
import uk.org.tomek.pairwise.ui.rates.model.ExchangeRateUi
import uk.org.tomek.pairwise.ui.rates.model.ExchangeRatesUiState
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.testing.advanceFrames
import uk.org.tomek.pairwise.ui.testing.assertLiveStatus
import uk.org.tomek.pairwise.ui.testing.assertNoLiveStatuses
import uk.org.tomek.pairwise.ui.testing.assertNotLiveStatus
import uk.org.tomek.pairwise.ui.testing.assertSingleLiveStatus
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class RatesStatusAccessibilityTest {

    private val loadingText = "Loading latest rates…"
    private val loadErrorText = "Couldn’t load exchange rates. Check your connection and try again."
    private val refreshErrorText = "Couldn’t refresh rates. Showing the last update."
    private val emptySearchText = "No currencies match."

    @Test
    fun loadingStateIsAPoliteStatus() = runComposeUiTest {
        mainClock.autoAdvance = false
        setRatesScreen { previewExchangeRatesLoading() }

        advanceFrames()

        onNodeWithTag(TestTags.RATES_LOADING_STATUS)
            .assertLiveStatus(LiveRegionMode.Polite, loadingText)
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion))
            .assertCountEquals(1)
    }

    @Test
    fun loadFailureAnnouncesOnlyTheErrorMessageAssertively() = runComposeUiTest {
        mainClock.autoAdvance = false
        setRatesScreen { previewExchangeRatesError() }

        advanceFrames()

        onNodeWithTag(TestTags.RATES_LOADING_STATUS).assertDoesNotExist()
        onNodeWithTag(TestTags.RATES_ERROR_STATUS)
            .assertLiveStatus(LiveRegionMode.Assertive, loadErrorText)
        onAllNodes(hasText("Rates unavailable"))
            .assertAll(SemanticsMatcher.keyNotDefined(SemanticsProperties.LiveRegion))
        assertSingleLiveStatus(LiveRegionMode.Assertive, loadErrorText)
    }

    @Test
    fun refreshFailureReannouncesAfterTheErrorIsClearedAndReturns() = runComposeUiTest {
        mainClock.autoAdvance = false
        var state by mutableStateOf(previewExchangeRatesData(refreshFailed = true))
        setRatesScreen { state }

        advanceFrames()
        assertSingleLiveStatus(LiveRegionMode.Assertive, refreshErrorText)

        state = previewExchangeRatesData()
        advanceFrames()
        onNodeWithTag(TestTags.RATES_ERROR_STATUS).assertDoesNotExist()
        assertNoLiveStatuses()

        state = previewExchangeRatesData(refreshFailed = true)
        advanceFrames(1)
        onNodeWithTag(TestTags.RATES_ERROR_STATUS)
            .assertLiveStatus(LiveRegionMode.Assertive, "")
        advanceFrames()
        assertSingleLiveStatus(LiveRegionMode.Assertive, refreshErrorText)
    }

    @Test
    fun resultCountWaitsForTheQueryToSettle() = runComposeUiTest {
        mainClock.autoAdvance = false
        setRatesScreen { previewExchangeRatesData() }

        settleSearch()
        onNodeWithTag(TestTags.RATES_RESULT_STATUS)
            .assertLiveStatus(LiveRegionMode.Polite, "4 currencies")
        assertSingleLiveStatus(LiveRegionMode.Polite, "4 currencies")

        onNodeWithTag(TestTags.RATES_SEARCH).performTextInput("GBP")
        advanceFrames(1)
        onNodeWithTag(TestTags.rateRow("GBP")).assertExists()
        onNodeWithTag(TestTags.rateRow("USD")).assertDoesNotExist()
        onNodeWithTag(TestTags.RATES_RESULT_STATUS)
            .assertLiveStatus(LiveRegionMode.Polite, "4 currencies")

        mainClock.advanceTimeBy(SEARCH_STATUS_SETTLE_MILLIS - 32)
        advanceFrames(1)
        onNodeWithTag(TestTags.RATES_RESULT_STATUS)
            .assertLiveStatus(LiveRegionMode.Polite, "4 currencies")

        settleSearch()
        onNodeWithTag(TestTags.RATES_RESULT_STATUS)
            .assertLiveStatus(LiveRegionMode.Polite, "1 match")
        assertSingleLiveStatus(LiveRegionMode.Polite, "1 match")
    }

    @Test
    fun emptySearchAnnouncesOnlyAfterSettlingAndSuppressesTheCount() = runComposeUiTest {
        mainClock.autoAdvance = false
        setRatesScreen { previewExchangeRatesData() }

        onNodeWithTag(TestTags.RATES_SEARCH).performTextInput("zzz")
        advanceFrames(1)

        onNodeWithTag(TestTags.RATES_EMPTY_STATUS)
            .assertExists()
            .assertNotLiveStatus()
            .assertTextEquals(emptySearchText)
        assertNoLiveStatuses()

        settleSearch()

        onNodeWithTag(TestTags.RATES_EMPTY_STATUS)
            .assertLiveStatus(LiveRegionMode.Polite, emptySearchText)
        onNodeWithTag(TestTags.RATES_RESULT_STATUS).assertNotLiveStatus()
        assertSingleLiveStatus(LiveRegionMode.Polite, emptySearchText)
    }

    @Test
    fun transientEmptySearchDoesNotAnnounceWhenTheQueryChanges() = runComposeUiTest {
        mainClock.autoAdvance = false
        setRatesScreen { previewExchangeRatesData() }

        onNodeWithTag(TestTags.RATES_SEARCH).performTextInput("zzz")
        advanceFrames(1)
        onNodeWithTag(TestTags.RATES_EMPTY_STATUS).assertNotLiveStatus()

        onNodeWithTag(TestTags.RATES_SEARCH).performTextReplacement("GBP")
        advanceFrames(1)
        onNodeWithTag(TestTags.RATES_EMPTY_STATUS).assertDoesNotExist()
        assertNoLiveStatuses()

        settleSearch()

        onNodeWithTag(TestTags.RATES_EMPTY_STATUS).assertDoesNotExist()
        assertSingleLiveStatus(LiveRegionMode.Polite, "1 match")
    }

    @Test
    fun scrollingResultCountOutAndBackDoesNotReannounce() = runComposeUiTest {
        mainClock.autoAdvance = false
        setRatesScreen { previewExchangeRatesData(rates = manyRates()) }
        settleSearch()
        onNodeWithTag(TestTags.RATES_RESULT_STATUS)
            .assertLiveStatus(LiveRegionMode.Polite, "40 currencies")

        onNodeWithTag(TestTags.RATES_LIST).performScrollToIndex(36)
        advanceFrames(1)
        onNodeWithTag(TestTags.RATES_RESULT_STATUS).assertDoesNotExist()

        onNodeWithTag(TestTags.RATES_LIST).performScrollToIndex(0)
        advanceFrames(1)
        onNodeWithTag(TestTags.RATES_RESULT_STATUS)
            .assertLiveStatus(LiveRegionMode.Polite, "40 currencies")
    }

    @Test
    fun refreshBusyAndSuccessArePoliteStatuses() = runComposeUiTest {
        mainClock.autoAdvance = false
        var state by mutableStateOf(previewExchangeRatesData())
        setRatesScreen { state }

        advanceFrames(1)
        onNodeWithTag(TestTags.RATES_REFRESH_STATUS).assertDoesNotExist()

        state = previewExchangeRatesData(isRefreshing = true)
        advanceFrames()
        onNodeWithTag(TestTags.RATES_REFRESH_STATUS)
            .assertLiveStatus(LiveRegionMode.Polite, "Refreshing rates…")
        assertSingleLiveStatus(LiveRegionMode.Polite, "Refreshing rates…")

        state = previewExchangeRatesData(refreshSucceeded = true)
        advanceFrames()
        onNodeWithTag(TestTags.RATES_REFRESH_STATUS)
            .assertLiveStatus(LiveRegionMode.Polite, "Rates updated.")
        assertSingleLiveStatus(LiveRegionMode.Polite, "Rates updated.")
    }

    @Test
    fun refreshSuccessClearsAndCanBeAnnouncedAgain() = runComposeUiTest {
        mainClock.autoAdvance = false
        var state by mutableStateOf(previewExchangeRatesData(refreshSucceeded = true))
        setRatesScreen { state }

        advanceFrames()
        onNodeWithTag(TestTags.RATES_REFRESH_STATUS)
            .assertLiveStatus(LiveRegionMode.Polite, "Rates updated.")

        mainClock.advanceTimeBy(REFRESH_SUCCESS_STATUS_MILLIS)
        advanceFrames()
        onNodeWithTag(TestTags.RATES_REFRESH_STATUS).assertDoesNotExist()

        state = previewExchangeRatesData(isRefreshing = true)
        advanceFrames()
        onNodeWithTag(TestTags.RATES_REFRESH_STATUS)
            .assertLiveStatus(LiveRegionMode.Polite, "Refreshing rates…")

        state = previewExchangeRatesData(refreshSucceeded = true)
        advanceFrames()
        onNodeWithTag(TestTags.RATES_REFRESH_STATUS)
            .assertLiveStatus(LiveRegionMode.Polite, "Rates updated.")
    }

    @Test
    fun refreshFailureStaysAnnouncedWhileTheListIsScrolled() = runComposeUiTest {
        mainClock.autoAdvance = false
        setRatesScreen {
            previewExchangeRatesData(rates = manyRates(), refreshFailed = true)
        }
        advanceFrames()
        assertSingleLiveStatus(LiveRegionMode.Assertive, refreshErrorText)

        onNodeWithTag(TestTags.RATES_LIST).performScrollToIndex(30)
        advanceFrames(1)
        onNodeWithTag(TestTags.RATES_ERROR_STATUS)
            .assertLiveStatus(LiveRegionMode.Assertive, refreshErrorText)
        onNodeWithTag(TestTags.RATES_RETRY).assertExists()
        assertSingleLiveStatus(LiveRegionMode.Assertive, refreshErrorText)
    }

    private fun ComposeUiTest.setRatesScreen(state: () -> ExchangeRatesUiState) {
        setContent {
            PairwiseTheme {
                ExchangeRatesScreen(
                    state = state(),
                    onSwap = {},
                    onRefresh = {},
                    onRetry = {},
                    onOpenPair = {},
                    onRateClick = {},
                )
            }
        }
    }

    private fun ComposeUiTest.settleSearch() {
        mainClock.advanceTimeBy(SEARCH_STATUS_SETTLE_MILLIS)
        advanceFrames()
    }

    private fun manyRates(): List<ExchangeRateUi> = (0 until 40).map { index ->
        ExchangeRateUi(
            code = "A${index.toString().padStart(2, '0')}",
            name = "Currency $index",
            rate = 1.0 + index,
            deltaPct = 0.1,
        )
    }
}
