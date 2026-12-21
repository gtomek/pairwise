package uk.org.tomek.pairwise.ui.detail

import androidx.compose.runtime.Composable
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class RateChartAccessibilityTest {

    private val chartHelp =
        "Interactive chart. Use the Previous point and Next point actions, " +
            "or the left and right arrow keys, to inspect a date."

    @Test
    fun chartExposesSummaryStateActionsAndSingleLiveRegion() = runComposeUiTest {
        setContent {
            DetailScreenUnderTest(previewDetailState())
        }

        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_CHART_PLOT))

        val chart = onNodeWithTag(TestTags.DETAIL_CHART_PLOT)
        chart
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.ContentDescription,
                    listOf("Rate chart for EUR/CHF, past week."),
                ),
            )
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, chartHelp))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
            .assert(hasCustomAction("Previous point"))
            .assert(hasCustomAction("Next point"))

        onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
            .assertCountEquals(1)

        chart.performCustomAccessibilityActionWithLabel("Next point")
        chart.assertPointState("Date 6 Oct 2026, rate 1 EUR = 0.918 CHF")

        chart.performCustomAccessibilityActionWithLabel("Next point")
        chart.assertPointState("Date 9 Oct 2026, rate 1 EUR = 0.9215 CHF")

        chart.performCustomAccessibilityActionWithLabel("Previous point")
        chart.assertPointState("Date 6 Oct 2026, rate 1 EUR = 0.918 CHF")
    }

    @Test
    fun previousFromNoSelectionSelectsLastPoint() = runComposeUiTest {
        setContent {
            DetailScreenUnderTest(previewDetailState())
        }

        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_CHART_PLOT))

        val chart = onNodeWithTag(TestTags.DETAIL_CHART_PLOT)
        chart.performCustomAccessibilityActionWithLabel("Previous point")
        chart.assertPointState("Date 6 Nov 2026, rate 1 EUR = 0.9231 CHF")
    }

    @Test
    fun chartKeyboardArrowsSelectPointsAndTabLeavesFocus() = runComposeUiTest {
        setContent {
            DetailScreenUnderTest(previewDetailState())
        }

        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_CHART_PLOT))

        val chart = onNodeWithTag(TestTags.DETAIL_CHART_PLOT)
        chart.requestFocus()
        chart.assertIsFocused()

        chart.performKeyInput { pressKey(Key.DirectionRight) }
        chart.assertPointState("Date 6 Oct 2026, rate 1 EUR = 0.918 CHF")

        chart.performKeyInput { pressKey(Key.DirectionRight) }
        chart.assertPointState("Date 9 Oct 2026, rate 1 EUR = 0.9215 CHF")

        chart.performKeyInput { pressKey(Key.DirectionLeft) }
        chart.assertPointState("Date 6 Oct 2026, rate 1 EUR = 0.918 CHF")

        chart.performKeyInput { pressKey(Key.DirectionLeft) }
        chart.assertPointState("Date 6 Oct 2026, rate 1 EUR = 0.918 CHF")

        chart.performKeyInput { pressKey(Key.Tab) }
        chart.assertIsNotFocused()
    }
}

private fun hasCustomAction(label: String): SemanticsMatcher = SemanticsMatcher("has custom action $label") { node ->
    node.config.getOrNull(SemanticsActions.CustomActions)
        ?.any { action -> action.label == label } == true
}

private fun SemanticsNodeInteraction.assertPointState(expected: String) {
    assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, expected))
}

@Composable
private fun DetailScreenUnderTest(state: RateDetailUiState, onTableToggle: () -> Unit = {}) {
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
            onTableToggle = onTableToggle,
        )
    }
}
