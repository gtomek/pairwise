package uk.org.tomek.pairwise.ui.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertAll
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import uk.org.tomek.pairwise.domain.rates.RatesError
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.testing.advanceFrames
import uk.org.tomek.pairwise.ui.testing.assertLiveStatus
import uk.org.tomek.pairwise.ui.testing.assertSingleLiveStatus
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class DetailStatusAccessibilityTest {

    private val chartLoadingText = "Loading history…"
    private val chartEmptyText = "Not enough data for this period."
    private val chartNetworkError = "Could not reach the rates service. Check your connection and try again."
    private val convertEmptyText = "Enter an amount to convert."
    private val convertInvalidText = "Enter a number, for example 100 or 12.5."

    @Test
    fun chartLoadingNoteIsPoliteAndTheSkeletonAddsNoSecondStatus() = runComposeUiTest {
        mainClock.autoAdvance = false
        showDetail(previewDetailState(seriesStatus = DetailLoad.Loading))
        advanceFrames()

        onNodeWithTag(TestTags.DETAIL_CHART_LOADING_STATUS)
            .assertLiveStatus(LiveRegionMode.Polite, chartLoadingText)
        onNodeWithTag(TestTags.DETAIL_CHART_PLOT).assertDoesNotExist()
        assertSingleLiveStatus(LiveRegionMode.Polite, chartLoadingText)
    }

    @Test
    fun chartFailureIsAssertiveWithoutRepeatingTheHeader() = runComposeUiTest {
        mainClock.autoAdvance = false
        showDetail(
            previewDetailState(
                seriesStatus = DetailLoad.Failed(RatesError.Network),
            ),
        )
        advanceFrames()

        onNodeWithTag(TestTags.DETAIL_CHART_ERROR_STATUS)
            .assertLiveStatus(LiveRegionMode.Assertive, chartNetworkError)
        onAllNodes(hasText("Unavailable"))
            .assertAll(SemanticsMatcher.keyNotDefined(SemanticsProperties.LiveRegion))
        onNodeWithTag(TestTags.DETAIL_CHART_LOADING_STATUS).assertDoesNotExist()
        assertSingleLiveStatus(LiveRegionMode.Assertive, chartNetworkError)
    }

    @Test
    fun chartEmptyStateIsTheOnlyPoliteStatus() = runComposeUiTest {
        mainClock.autoAdvance = false
        showDetail(previewDetailState(series = emptyList()))
        advanceFrames()

        onNodeWithTag(TestTags.DETAIL_CHART_EMPTY_STATUS)
            .assertLiveStatus(LiveRegionMode.Polite, chartEmptyText)
        onAllNodes(hasText(chartEmptyText)).assertCountEquals(2)
        assertSingleLiveStatus(LiveRegionMode.Polite, chartEmptyText)
    }

    @Test
    fun conversionErrorsAreAssertiveAndChangeWithTheValidationMessage() = runComposeUiTest {
        var state by mutableStateOf(previewDetailState(amount = ""))
        setDetailContent { state }
        scrollToConvertStatus()

        onNodeWithTag(TestTags.DETAIL_CONVERT_STATUS)
            .assertLiveStatus(LiveRegionMode.Assertive, convertEmptyText)

        state = previewDetailState(amount = "abc")
        waitForIdle()
        onNodeWithTag(TestTags.DETAIL_CONVERT_STATUS)
            .assertLiveStatus(LiveRegionMode.Assertive, convertInvalidText)
        assertNoOtherAssertiveStatus(convertInvalidText)

        state = previewDetailState(amount = "100")
        waitForIdle()
        onNodeWithTag(TestTags.DETAIL_CONVERT_STATUS).assertDoesNotExist()
        assertNoAssertiveStatuses()

        state = previewDetailState(amount = "abc")
        waitForIdle()
        scrollToConvertStatus()
        onNodeWithTag(TestTags.DETAIL_CONVERT_STATUS)
            .assertLiveStatus(LiveRegionMode.Assertive, convertInvalidText)
    }

    @Test
    fun recompositionWithTheSameConversionErrorDoesNotResetTheStatus() = runComposeUiTest {
        var state by mutableStateOf(previewDetailState(amount = "abc"))
        setDetailContent { state }
        scrollToConvertStatus()
        onNodeWithTag(TestTags.DETAIL_CONVERT_STATUS)
            .assertLiveStatus(LiveRegionMode.Assertive, convertInvalidText)

        mainClock.autoAdvance = false
        state = state.copy(tableOpen = true)
        advanceFrames(1)

        onNodeWithTag(TestTags.DETAIL_CONVERT_STATUS)
            .assertLiveStatus(LiveRegionMode.Assertive, convertInvalidText)
        assertNoOtherAssertiveStatus(convertInvalidText)
    }

    @Test
    fun scrollingChartFailureOutAndBackDoesNotReannounce() = runComposeUiTest {
        mainClock.autoAdvance = false
        setCompactDetailContent {
            previewDetailState(seriesStatus = DetailLoad.Failed(RatesError.Network))
        }
        advanceFrames()
        onNodeWithTag(TestTags.DETAIL_LIST).performScrollToIndex(2)
        advanceFrames()
        onNodeWithTag(TestTags.DETAIL_CHART_ERROR_STATUS)
            .assertLiveStatus(LiveRegionMode.Assertive, chartNetworkError)

        onNodeWithTag(TestTags.DETAIL_LIST).performScrollToIndex(6)
        advanceFrames(1)
        onNodeWithTag(TestTags.DETAIL_CHART_ERROR_STATUS).assertDoesNotExist()

        onNodeWithTag(TestTags.DETAIL_LIST).performScrollToIndex(2)
        advanceFrames(1)
        onNodeWithTag(TestTags.DETAIL_CHART_ERROR_STATUS)
            .assertLiveStatus(LiveRegionMode.Assertive, chartNetworkError)
    }

    @Test
    fun scrollingConversionErrorOutAndBackDoesNotReannounce() = runComposeUiTest {
        mainClock.autoAdvance = false
        setCompactDetailContent { previewDetailState(amount = "") }
        advanceFrames()
        onNodeWithTag(TestTags.DETAIL_LIST).performScrollToIndex(4)
        advanceFrames()
        onNodeWithTag(TestTags.DETAIL_CONVERT_STATUS)
            .assertLiveStatus(LiveRegionMode.Assertive, convertEmptyText)

        onNodeWithTag(TestTags.DETAIL_LIST).performScrollToIndex(0)
        advanceFrames(1)
        onNodeWithTag(TestTags.DETAIL_CONVERT_STATUS).assertDoesNotExist()

        onNodeWithTag(TestTags.DETAIL_LIST).performScrollToIndex(4)
        advanceFrames(1)
        onNodeWithTag(TestTags.DETAIL_CONVERT_STATUS)
            .assertLiveStatus(LiveRegionMode.Assertive, convertEmptyText)
    }

    private fun ComposeUiTest.showDetail(state: RateDetailUiState) {
        setDetailContent { state }
        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_CHART))
    }

    private fun ComposeUiTest.setDetailContent(state: () -> RateDetailUiState) {
        setContent {
            PairwiseTheme {
                DetailScreenUnderTest(state())
            }
        }
    }

    private fun ComposeUiTest.setCompactDetailContent(state: () -> RateDetailUiState) {
        setContent {
            Box(Modifier.size(width = 420.dp, height = 360.dp)) {
                DetailScreenUnderTest(state(), modifier = Modifier.fillMaxSize())
            }
        }
    }

    private fun ComposeUiTest.scrollToConvertStatus() {
        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_CONVERT_STATUS))
    }

    private fun ComposeUiTest.assertNoOtherAssertiveStatus(text: String) {
        onAllNodes(
            SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Assertive),
        ).assertCountEquals(1)
        onNodeWithTag(TestTags.DETAIL_CONVERT_STATUS)
            .assert(
                SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Assertive),
            )
            .assert(hasText(text))
    }

    private fun ComposeUiTest.assertNoAssertiveStatuses() {
        onAllNodes(
            SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Assertive),
        ).assertCountEquals(0)
    }
}

@Composable
private fun DetailScreenUnderTest(state: RateDetailUiState, modifier: Modifier = Modifier) {
    PairwiseTheme {
        RateDetailScreen(
            state = state,
            deltaPct = -0.55,
            baseName = "Euro",
            quoteName = "Swiss Franc",
            onBack = {},
            onSwap = {},
            onOpenPair = {},
            onPeriodChange = {},
            onRetry = {},
            onAmountChange = {},
            onTableToggle = {},
            modifier = modifier,
        )
    }
}
