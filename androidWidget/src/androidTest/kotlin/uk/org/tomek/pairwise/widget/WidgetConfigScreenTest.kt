package uk.org.tomek.pairwise.widget

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.WidgetCurrencies
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme

@RunWith(AndroidJUnit4::class)
class WidgetConfigScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun saveReturnsTheSelectedPair() {
        var saved: CurrencyPair? = null

        composeRule.setContent {
            PairwiseTheme {
                WidgetConfigScreen(
                    initialPair = CurrencyPair("EUR", "CHF"),
                    currencies = WidgetCurrencies.all,
                    onCancel = {},
                    onSave = { saved = it },
                )
            }
        }

        composeRule.onNodeWithTag(WidgetTestTags.FROM_PICKER).performClick()
        composeRule.onNodeWithTag(WidgetTestTags.currency("GBP")).performClick()
        composeRule.onNodeWithTag(WidgetTestTags.SAVE).performClick()

        assertEquals(CurrencyPair("GBP", "CHF"), saved)
    }

    @Test
    fun quoteSelectionIsSaved() {
        var saved: CurrencyPair? = null

        composeRule.setContent {
            PairwiseTheme {
                WidgetConfigScreen(
                    initialPair = CurrencyPair("EUR", "CHF"),
                    currencies = WidgetCurrencies.all,
                    onCancel = {},
                    onSave = { saved = it },
                )
            }
        }

        composeRule.onNodeWithTag(WidgetTestTags.TO_PICKER).performClick()
        composeRule.onNodeWithTag(WidgetTestTags.currency("GBP")).performClick()
        composeRule.onNodeWithTag(WidgetTestTags.SAVE).performClick()

        assertEquals(CurrencyPair("EUR", "GBP"), saved)
    }

    @Test
    fun cancelDoesNotSave() {
        var cancelled = false
        var saved: CurrencyPair? = null

        composeRule.setContent {
            PairwiseTheme {
                WidgetConfigScreen(
                    initialPair = CurrencyPair("EUR", "CHF"),
                    currencies = WidgetCurrencies.all,
                    onCancel = { cancelled = true },
                    onSave = { saved = it },
                )
            }
        }

        composeRule.onNodeWithTag(WidgetTestTags.CANCEL).performClick()

        assertTrue(cancelled)
        assertEquals(null, saved)
    }
}
