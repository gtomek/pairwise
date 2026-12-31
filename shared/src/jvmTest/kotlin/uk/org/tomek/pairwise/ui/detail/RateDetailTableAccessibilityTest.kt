package uk.org.tomek.pairwise.ui.detail

import androidx.compose.runtime.Composable
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class RateDetailTableAccessibilityTest {

    @Test
    fun collapsedToggleExposesButtonRoleStateAndExpandAction() = runComposeUiTest {
        var toggled = false

        setContent {
            DetailScreenUnderTest(
                state = previewDetailState(tableOpen = false),
                onTableToggle = { toggled = true },
            )
        }

        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_TABLE_TOGGLE))

        val toggle = onNodeWithTag(TestTags.DETAIL_TABLE_TOGGLE)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Collapsed"))
            .assertHasClickAction()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Expand))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsActions.Collapse))

        toggle.performClick()
        assertTrue(toggled)
        onNodeWithTag(TestTags.DETAIL_TABLE).assertDoesNotExist()
    }

    @Test
    fun expandedToggleExposesExpandedStateAndCollapseAction() = runComposeUiTest {
        setContent {
            DetailScreenUnderTest(state = previewDetailState(tableOpen = true))
        }

        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_TABLE_TOGGLE))

        onNodeWithTag(TestTags.DETAIL_TABLE_TOGGLE)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Expanded"))
            .assertHasClickAction()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsActions.Expand))

        onNodeWithTag(TestTags.DETAIL_TABLE).assertExists()
    }

    @Test
    fun openTableExposesCollectionAndMergedRowSemantics() = runComposeUiTest {
        setContent {
            DetailScreenUnderTest(state = previewDetailState(tableOpen = true))
        }

        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_TABLE))

        onNodeWithTag(TestTags.DETAIL_TABLE)
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.CollectionInfo,
                    CollectionInfo(rowCount = 11, columnCount = 2),
                ),
            )

        onNode(hasText("6 Nov 2026") and hasText("0.9231"))
            .assert(hasCollectionItemInfo(rowIndex = 1, rowSpan = 1, columnIndex = 0, columnSpan = 2))

        onNode(hasCollectionItemInfo(rowIndex = 0))
            .assert(hasText("DATE"))
            .assert(hasCollectionItemInfo(rowIndex = 0, rowSpan = 1, columnIndex = 0, columnSpan = 2))
    }

    @Test
    fun toggleIsDisabledWithoutChartData() = runComposeUiTest {
        setContent {
            DetailScreenUnderTest(state = previewDetailState(series = emptyList()))
        }

        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_TABLE_TOGGLE))

        onNodeWithTag(TestTags.DETAIL_TABLE_TOGGLE)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertIsNotEnabled()
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsActions.Expand))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsActions.Collapse))
    }

    @Test
    fun toggleCanBeActivatedWithKeyboard() = runComposeUiTest {
        var toggled = false

        setContent {
            DetailScreenUnderTest(
                state = previewDetailState(tableOpen = false),
                onTableToggle = { toggled = true },
            )
        }

        onNodeWithTag(TestTags.DETAIL_LIST)
            .performScrollToNode(hasTestTag(TestTags.DETAIL_TABLE_TOGGLE))

        val toggle = onNodeWithTag(TestTags.DETAIL_TABLE_TOGGLE)
        toggle.requestFocus()
        toggle.assertIsFocused()
        toggle.performKeyInput { pressKey(Key.Enter) }

        assertTrue(toggled)
    }
}

private fun hasCollectionItemInfo(
    rowIndex: Int,
    rowSpan: Int = 1,
    columnIndex: Int = 0,
    columnSpan: Int = 2,
): SemanticsMatcher =
    SemanticsMatcher("has CollectionItemInfo($rowIndex, $rowSpan, $columnIndex, $columnSpan)") { node ->
        val info = node.config.getOrNull(SemanticsProperties.CollectionItemInfo)
            ?: return@SemanticsMatcher false
        info.rowIndex == rowIndex &&
            info.rowSpan == rowSpan &&
            info.columnIndex == columnIndex &&
            info.columnSpan == columnSpan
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
