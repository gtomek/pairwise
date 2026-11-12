package uk.org.tomek.pairwise.ui.sheet

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.ui.rates.previewCurrencies
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme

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
