package uk.org.tomek.pairwise.ui.detail

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import uk.org.tomek.pairwise.ui.format.rememberAppLocale
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class RateDetailConvertAccessibilityTest {

    private val fieldLabel = "Amount in EUR"
    private val emptyError = "Enter an amount to convert."
    private val invalidError = "Enter a number, for example 100 or 12.5."

    @Test
    fun validAmountFieldExposesLabelValueAndNoError() = runComposeUiTest {
        setConvertAmount("100")

        onNodeWithTag(TestTags.DETAIL_AMOUNT)
            .assertContentDescriptionEquals(fieldLabel)
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.EditableText,
                    AnnotatedString("100"),
                ),
            )
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
        onNodeWithTag(TestTags.DETAIL_CONVERT_STATUS).assertDoesNotExist()
    }

    @Test
    fun emptyAmountFieldExposesItsLabelAndErrorMessage() = runComposeUiTest {
        setConvertAmount("")

        onNodeWithTag(TestTags.DETAIL_AMOUNT)
            .assertContentDescriptionEquals(fieldLabel)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, emptyError))
        onNodeWithTag(TestTags.DETAIL_CONVERT_STATUS).assertTextEquals(emptyError)
        onNodeWithText("AMOUNT IN EUR").assertExists()
    }

    @Test
    fun invalidAmountFieldExposesItsLabelValueAndErrorMessage() = runComposeUiTest {
        setConvertAmount("abc")

        onNodeWithTag(TestTags.DETAIL_AMOUNT)
            .assertContentDescriptionEquals(fieldLabel)
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.EditableText,
                    AnnotatedString("abc"),
                ),
            )
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, invalidError))
        onNodeWithTag(TestTags.DETAIL_CONVERT_STATUS).assertTextEquals(invalidError)
    }

    private fun ComposeUiTest.setConvertAmount(amount: String) {
        setContent {
            PairwiseTheme {
                ConvertBlock(
                    state = previewDetailState(amount = amount),
                    locale = rememberAppLocale(),
                    onAmountChange = {},
                )
            }
        }
    }
}
