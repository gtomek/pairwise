package uk.org.tomek.pairwise.ui.sheet

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.ui.rates.previewCurrencies
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class PairSheetTextScaleTest {

    @Composable
    private fun ScaledPairSheetContent(
        pair: CurrencyPair = CurrencyPair(base = "EUR", quote = "CHF"),
        onDismiss: () -> Unit = {},
        onPairChange: (CurrencyPair) -> Unit = {},
    ) {
        CompositionLocalProvider(LocalDensity provides Density(1f, fontScale = 2f)) {
            PairwiseTheme {
                Box(modifier = Modifier.requiredWidth(320.dp)) {
                    PairSheetContent(
                        pair = pair,
                        currencies = previewCurrencies,
                        onDismiss = onDismiss,
                        onPairChange = onPairChange,
                    )
                }
            }
        }
    }

    @Test
    fun overviewKeepsControlsClickableAndDoneTallEnoughAt200Percent() = runComposeUiTest {
        var dismissed = false

        setContent {
            ScaledPairSheetContent(onDismiss = { dismissed = true })
        }

        onNodeWithTag(TestTags.SHEET).assertIsDisplayed()
        onNodeWithText("Currency pair").assertIsDisplayed()
        onNodeWithTag(TestTags.SHEET_FROM).assertIsDisplayed().assertHasClickAction()
        onNodeWithTag(TestTags.SHEET_TO).assertIsDisplayed().assertHasClickAction()
        onNodeWithTag(TestTags.SHEET_DONE)
            .assertIsDisplayed()
            .assertHasClickAction()
            .assertHeightIsAtLeast(48.dp)
            .performClick()

        assertTrue(dismissed)
    }

    @Test
    fun fromPickerKeepsTitleSearchRowsAndBackUsableAt200Percent() = runComposeUiTest {
        setContent {
            ScaledPairSheetContent()
        }

        onNodeWithTag(TestTags.SHEET_FROM).assertIsDisplayed().performClick()

        onNodeWithText("Choose from currency").assertIsDisplayed()
        onNodeWithTag(TestTags.SHEET_SEARCH).assertIsDisplayed().assertHasClickAction()
        onNodeWithText("SEARCH CURRENCIES").assertIsDisplayed()
        onNodeWithTag(TestTags.sheetCurrency("EUR"))
            .assertIsDisplayed()
            .assertHasClickAction()
        onNodeWithTag(TestTags.sheetCurrency("CHF")).assertIsDisplayed()
        onNodeWithTag(TestTags.SHEET_BACK)
            .assertIsDisplayed()
            .assertHasClickAction()
            .performClick()

        onNodeWithTag(TestTags.SHEET_FROM).assertIsDisplayed()
        onNodeWithTag(TestTags.SHEET_DONE)
            .assertIsDisplayed()
            .assertHasClickAction()
            .assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun searchingSelectingAndDoneStillWorkAt200Percent() = runComposeUiTest {
        var committed: CurrencyPair? = null
        var dismissed = false

        setContent {
            ScaledPairSheetContent(
                onDismiss = { dismissed = true },
                onPairChange = { committed = it },
            )
        }

        onNodeWithTag(TestTags.SHEET_FROM).assertIsDisplayed().performClick()
        onNodeWithTag(TestTags.SHEET_SEARCH).performTextInput("GBP")

        onNodeWithTag(TestTags.sheetCurrency("GBP"))
            .assertIsDisplayed()
            .assertHasClickAction()
            .performClick()
        onNodeWithTag(TestTags.sheetCurrency("CHF")).assertDoesNotExist()

        onNodeWithTag(TestTags.SHEET_DONE)
            .assertIsDisplayed()
            .assertHasClickAction()
            .assertHeightIsAtLeast(48.dp)
            .performClick()

        assertEquals(CurrencyPair(base = "GBP", quote = "CHF"), committed)
        assertTrue(dismissed)
    }
}
