package uk.org.tomek.pairwise

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import uk.org.tomek.pairwise.ui.testing.TestTags

@RunWith(AndroidJUnit4::class)
class MainActivityDeepLinkTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun urlOpensDetailForThePair() {
        val scenario = ActivityScenario.launch<MainActivity>(deepLinkIntent(openDetail = true))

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
    fun urlDetailSystemBackFinishesActivity() {
        val scenario = ActivityScenario.launch<MainActivity>(deepLinkIntent(openDetail = true))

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
    fun urlWithoutDetailStaysOnTheBoard() {
        val scenario = ActivityScenario.launch<MainActivity>(deepLinkIntent(openDetail = false))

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
    fun newUrlWhileRunningOpensDetail() {
        val scenario = ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java))

        scenario.use { scenario ->
            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodesWithTag(TestTags.RATES_SCREEN)
                    .fetchSemanticsNodes(atLeastOneRootRequired = false)
                    .isNotEmpty()
            }

            scenario.onActivity { activity ->
                // MainActivity is singleTop, so this is delivered through onNewIntent.
                activity.startActivity(
                    deepLinkIntent(openDetail = true)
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

    @Test
    fun manifestResolvesThePairwiseSchemeToMainActivity() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("pairwise://pair/GBP/CHF"))
            .setPackage(context.packageName)

        val resolved = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)

        assertEquals(MainActivity::class.java.name, resolved?.activityInfo?.name)
    }

    private fun deepLinkIntent(openDetail: Boolean): Intent =
        Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse(
                "pairwise://pair/GBP/CHF" + if (openDetail) "?screen=detail" else "",
            )
        }
}
