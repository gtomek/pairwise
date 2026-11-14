package uk.org.tomek.pairwise.ui.sheet

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.ui.rates.previewCurrencies
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class PairSheetContentTest {

    @Test
    fun doneCommitsTheDraft() = runComposeUiTest {
        var committed: CurrencyPair? = null
        var dismissed = false

        setContent {
            PairwiseTheme {
                PairSheetContent(
                    pair = CurrencyPair(base = "EUR", quote = "CHF"),
                    currencies = previewCurrencies,
                    onDismiss = { dismissed = true },
                    onPairChange = { committed = it },
                )
            }
        }

        onNodeWithText("FROM").performClick()
        onNodeWithText("GBP").performClick()
        onNodeWithText("Done").performClick()

        assertEquals(CurrencyPair(base = "GBP", quote = "CHF"), committed)
        assertTrue(dismissed)
    }

    @Test
    fun changingThePairWithoutDoneDoesNotCommit() = runComposeUiTest {
        var committed: CurrencyPair? = null

        setContent {
            PairwiseTheme {
                PairSheetContent(
                    pair = CurrencyPair(base = "EUR", quote = "CHF"),
                    currencies = previewCurrencies,
                    onDismiss = {},
                    onPairChange = { committed = it },
                )
            }
        }

        onNodeWithText("FROM").performClick()
        onNodeWithText("GBP").performClick()

        // The sheet is back on the overview showing the draft, but nothing has been committed.
        onNodeWithText("GBP").assertExists()
        assertNull(committed)
    }

    @Test
    fun swappingTheDraftIsAlsoCommittedByDone() = runComposeUiTest {
        var committed: CurrencyPair? = null

        setContent {
            PairwiseTheme {
                PairSheetContent(
                    pair = CurrencyPair(base = "EUR", quote = "CHF"),
                    currencies = previewCurrencies,
                    onDismiss = {},
                    onPairChange = { committed = it },
                )
            }
        }

        onNodeWithContentDescription("Swap from and to currencies").performClick()
        onNodeWithText("Done").performClick()

        assertEquals(CurrencyPair(base = "CHF", quote = "EUR"), committed)
    }

    @Test
    fun pickerSearchFiltersCurrencies() = runComposeUiTest {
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
        onNodeWithTag(TestTags.SHEET_SEARCH).performTextInput("GBP")

        onNodeWithTag(TestTags.sheetCurrency("GBP")).assertExists()
        onNodeWithTag(TestTags.sheetCurrency("USD")).assertDoesNotExist()
        onNodeWithTag(TestTags.sheetCurrency("CHF")).assertDoesNotExist()
    }

    @Test
    fun backFromPickerReturnsToOverview() = runComposeUiTest {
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
        onNodeWithTag(TestTags.SHEET_BACK).performClick()

        onNodeWithTag(TestTags.SHEET_FROM).assertExists()
        onNodeWithTag(TestTags.SHEET_DONE).assertExists()
    }

    @Test
    fun selectedCurrencyIsMarked() = runComposeUiTest {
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

        onNodeWithContentDescription("EUR, Euro, selected").assertExists()
    }

    @Test
    fun quoteSelectionCommitsTheNewQuote() = runComposeUiTest {
        var committed: CurrencyPair? = null
        var dismissed = false

        setContent {
            PairwiseTheme {
                PairSheetContent(
                    pair = CurrencyPair(base = "EUR", quote = "CHF"),
                    currencies = previewCurrencies,
                    onDismiss = { dismissed = true },
                    onPairChange = { committed = it },
                )
            }
        }

        onNodeWithTag(TestTags.SHEET_TO).performClick()
        onNodeWithTag(TestTags.sheetCurrency("GBP")).performClick()
        onNodeWithTag(TestTags.SHEET_DONE).performClick()

        assertEquals(CurrencyPair(base = "EUR", quote = "GBP"), committed)
        assertTrue(dismissed)
    }

    @Test
    fun doneWithoutChangesCommitsNothing() = runComposeUiTest {
        var committed: CurrencyPair? = null
        var dismissed = false

        setContent {
            PairwiseTheme {
                PairSheetContent(
                    pair = CurrencyPair(base = "EUR", quote = "CHF"),
                    currencies = previewCurrencies,
                    onDismiss = { dismissed = true },
                    onPairChange = { committed = it },
                )
            }
        }

        onNodeWithText("Done").performClick()

        assertNull(committed)
        assertTrue(dismissed)
    }
}
