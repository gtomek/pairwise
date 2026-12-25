package uk.org.tomek.pairwise

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.widget.WidgetDeepLink

@RunWith(AndroidJUnit4::class)
class MainActivityWidgetLaunchTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun normalLaunchStartsOnTheRatesBoard() {
        val scenario = ActivityScenario.launch<MainActivity>(launchIntent())

        scenario.use { scenario ->
            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodesWithTag(TestTags.RATES_SCREEN)
                    .fetchSemanticsNodes(atLeastOneRootRequired = false)
                    .isNotEmpty()
            }
            composeRule.onNodeWithTag(TestTags.RATES_SCREEN).assertExists()
            composeRule.onNodeWithTag(TestTags.DETAIL_SCREEN).assertDoesNotExist()
        }
    }

    @Test
    fun widgetIntentOpensDetailForTheConfiguredPair() {
        val scenario = ActivityScenario.launch<MainActivity>(widgetIntent(openDetail = true))

        scenario.use { scenario ->
            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodesWithTag(TestTags.DETAIL_SCREEN)
                    .fetchSemanticsNodes(atLeastOneRootRequired = false)
                    .isNotEmpty()
            }
            composeRule.onNodeWithTag(TestTags.DETAIL_SCREEN).assertExists()
            composeRule.onNodeWithTag(TestTags.DETAIL_BACK).assertDoesNotExist()
        }
    }

    @Test
    fun widgetDetailSystemBackFinishesActivity() {
        val scenario = ActivityScenario.launch<MainActivity>(widgetIntent(openDetail = true))

        scenario.use { scenario ->
            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodesWithTag(TestTags.DETAIL_SCREEN)
                    .fetchSemanticsNodes(atLeastOneRootRequired = false)
                    .isNotEmpty()
            }
            composeRule.onNodeWithTag(TestTags.DETAIL_BACK).assertDoesNotExist()

            scenario.onActivity { activity ->
                activity.onBackPressedDispatcher.onBackPressed()
            }
            composeRule.waitUntil(timeoutMillis = 5_000) {
                scenario.state == Lifecycle.State.DESTROYED
            }
        }
    }

    @Test
    fun systemBackClosesPairSheetBeforeFinishingWidgetDetail() {
        val scenario = ActivityScenario.launch<MainActivity>(widgetIntent(openDetail = true))

        scenario.use { scenario ->
            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodesWithTag(TestTags.DETAIL_SCREEN)
                    .fetchSemanticsNodes(atLeastOneRootRequired = false)
                    .isNotEmpty()
            }
            composeRule.onNodeWithTag(TestTags.DETAIL_PAIR).performClick()
            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodesWithTag(TestTags.SHEET)
                    .fetchSemanticsNodes(atLeastOneRootRequired = false)
                    .isNotEmpty()
            }

            scenario.onActivity { activity ->
                activity.onBackPressedDispatcher.onBackPressed()
                assertFalse(activity.isFinishing)
            }

            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodesWithTag(TestTags.SHEET)
                    .fetchSemanticsNodes(atLeastOneRootRequired = false)
                    .isEmpty()
            }
            composeRule.onNodeWithTag(TestTags.DETAIL_SCREEN).assertExists()
            composeRule.onNodeWithTag(TestTags.DETAIL_BACK).assertDoesNotExist()

            scenario.onActivity { activity ->
                activity.onBackPressedDispatcher.onBackPressed()
            }
            composeRule.waitUntil(timeoutMillis = 5_000) {
                scenario.state == Lifecycle.State.DESTROYED
            }
        }
    }

    @Test
    fun widgetIntentWithoutDetailFlagStaysOnTheBoard() {
        val scenario = ActivityScenario.launch<MainActivity>(widgetIntent(openDetail = false))

        scenario.use { scenario ->
            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodesWithTag(TestTags.RATES_SCREEN)
                    .fetchSemanticsNodes(atLeastOneRootRequired = false)
                    .isNotEmpty()
            }
            composeRule.onNodeWithTag(TestTags.RATES_SCREEN).assertExists()
            composeRule.onNodeWithTag(TestTags.DETAIL_SCREEN).assertDoesNotExist()
        }
    }

    @Test
    fun newWidgetIntentWhileRunningOpensDetail() {
        val scenario = ActivityScenario.launch<MainActivity>(launchIntent())

        scenario.use { scenario ->
            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodesWithTag(TestTags.RATES_SCREEN)
                    .fetchSemanticsNodes(atLeastOneRootRequired = false)
                    .isNotEmpty()
            }

            scenario.onActivity { activity ->
                // MainActivity is singleTop, so this is delivered through onNewIntent.
                activity.startActivity(
                    widgetIntent(openDetail = true)
                        .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                )
            }

            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodesWithTag(TestTags.DETAIL_SCREEN)
                    .fetchSemanticsNodes(atLeastOneRootRequired = false)
                    .isNotEmpty()
            }
            composeRule.onNodeWithTag(TestTags.DETAIL_SCREEN).assertExists()
        }
    }

    private fun launchIntent(): Intent = Intent(context, MainActivity::class.java)

    private fun widgetIntent(openDetail: Boolean): Intent =
        launchIntent().apply {
            putExtra(WidgetDeepLink.EXTRA_BASE, "GBP")
            putExtra(WidgetDeepLink.EXTRA_QUOTE, "CHF")
            putExtra(WidgetDeepLink.EXTRA_OPEN_DETAIL, openDetail)
        }
}
