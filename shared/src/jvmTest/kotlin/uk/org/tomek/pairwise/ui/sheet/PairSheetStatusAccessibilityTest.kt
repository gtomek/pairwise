package uk.org.tomek.pairwise.ui.sheet

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.ui.components.SEARCH_STATUS_SETTLE_MILLIS
import uk.org.tomek.pairwise.ui.rates.previewCurrencies
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.testing.advanceFrames
import uk.org.tomek.pairwise.ui.testing.assertLiveStatus
import uk.org.tomek.pairwise.ui.testing.assertNoLiveStatuses
import uk.org.tomek.pairwise.ui.testing.assertNotLiveStatus
import uk.org.tomek.pairwise.ui.testing.assertSingleLiveStatus
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class PairSheetStatusAccessibilityTest {

    private val emptySearchText = "No currencies match."

    @Test
    fun pickerEmptyStateBecomesPoliteOnlyAfterSearchSettles() = runComposeUiTest {
        mainClock.autoAdvance = false
        showPicker()

        onNodeWithTag(TestTags.SHEET_SEARCH).performTextInput("zzz")
        advanceFrames(1)

        onNodeWithTag(TestTags.SHEET_EMPTY_STATUS)
            .assertExists()
            .assertNotLiveStatus()
            .assertTextEquals(emptySearchText)
        assertNoLiveStatuses()

        settleSearch()

        onNodeWithTag(TestTags.SHEET_EMPTY_STATUS)
            .assertLiveStatus(LiveRegionMode.Polite, emptySearchText)
        assertSingleLiveStatus(LiveRegionMode.Polite, emptySearchText)
    }

    @Test
    fun temporaryPickerEmptyStateIsNotAnnounced() = runComposeUiTest {
        mainClock.autoAdvance = false
        showPicker()

        onNodeWithTag(TestTags.SHEET_SEARCH).performTextInput("zzz")
        advanceFrames(1)
        onNodeWithTag(TestTags.SHEET_EMPTY_STATUS).assertNotLiveStatus()

        onNodeWithTag(TestTags.SHEET_SEARCH).performTextReplacement("GBP")
        advanceFrames(1)
        onNodeWithTag(TestTags.SHEET_EMPTY_STATUS).assertDoesNotExist()
        onNodeWithTag(TestTags.sheetCurrency("GBP")).assertExists()
        assertNoLiveStatuses()

        settleSearch()

        assertNoLiveStatuses()
        onNodeWithTag(TestTags.sheetCurrency("GBP")).assertExists()
    }

    private fun ComposeUiTest.showPicker() {
        setContent {
            PairwiseTheme {
                PairSheetContent(
                    pair = CurrencyPair(base = "EUR", quote = "CHF"),
                    currencies = previewCurrencies,
                    onDismiss = {},
                    onPairChange = {},
                )
            }
        }
        onNodeWithTag(TestTags.SHEET_FROM).performClick()
        advanceFrames(1)
    }

    private fun ComposeUiTest.settleSearch() {
        mainClock.advanceTimeBy(SEARCH_STATUS_SETTLE_MILLIS)
        advanceFrames()
    }
}
