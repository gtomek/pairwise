package uk.org.tomek.pairwise.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import uk.org.tomek.pairwise.ui.testing.assertLiveStatus
import uk.org.tomek.pairwise.ui.testing.assertNoLiveStatuses
import uk.org.tomek.pairwise.ui.testing.assertNotLiveStatus
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class LiveStatusAccessibilityTest {

    private val statusTag = "status"

    @Test
    fun liveRegionIsExposedBeforeTheFirstMessageArrives() = runComposeUiTest {
        mainClock.autoAdvance = false

        setContent {
            PairwiseTheme {
                LiveStatusText(
                    text = "Loading latest rates…",
                    mode = LiveRegionMode.Polite,
                    modifier = Modifier.testTag(statusTag),
                )
            }
        }

        onNodeWithTag(statusTag)
            .assertLiveStatus(LiveRegionMode.Polite, "")
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeByFrame()
        waitForIdle()
        onNodeWithTag(statusTag)
            .assertLiveStatus(LiveRegionMode.Polite, "Loading latest rates…")
    }

    @Test
    fun changingTheMessageUpdatesTheSameLiveRegion() = runComposeUiTest {
        var message by mutableStateOf("Loading latest rates…")

        setContent {
            PairwiseTheme {
                LiveStatusText(
                    text = message,
                    mode = LiveRegionMode.Polite,
                    modifier = Modifier.testTag(statusTag),
                )
            }
        }
        waitForIdle()
        onNodeWithTag(statusTag)
            .assertLiveStatus(LiveRegionMode.Polite, "Loading latest rates…")

        message = "Couldn’t refresh rates."
        waitForIdle()

        onNodeWithTag(statusTag)
            .assertLiveStatus(LiveRegionMode.Polite, "Couldn’t refresh rates.")
    }

    @Test
    fun assertiveFailuresUseTheSameVisibleNode() = runComposeUiTest {
        setContent {
            PairwiseTheme {
                LiveStatusText(
                    text = "Could not reach the rates service.",
                    mode = LiveRegionMode.Assertive,
                    modifier = Modifier.testTag(statusTag),
                )
            }
        }
        waitForIdle()

        onNodeWithTag(statusTag)
            .assertLiveStatus(LiveRegionMode.Assertive, "Could not reach the rates service.")
    }

    @Test
    fun disabledAnnouncementKeepsVisibleTextWithoutALiveRegion() = runComposeUiTest {
        setContent {
            PairwiseTheme {
                LiveStatusText(
                    text = "12 currencies",
                    mode = LiveRegionMode.Polite,
                    announceText = null,
                    modifier = Modifier.testTag(statusTag),
                )
            }
        }

        onNodeWithTag(statusTag)
            .assertNotLiveStatus()
            .assertTextEquals("12 currencies")
        assertNoLiveStatuses()
    }

    @Test
    fun removedAndRemountedMessageIsExposedAgain() = runComposeUiTest {
        var show by mutableStateOf(true)

        setContent {
            PairwiseTheme {
                if (show) {
                    LiveStatusText(
                        text = "No currencies match.",
                        mode = LiveRegionMode.Polite,
                        modifier = Modifier.testTag(statusTag),
                    )
                } else {
                    Text("Results")
                }
            }
        }
        waitForIdle()
        onNodeWithTag(statusTag)
            .assertLiveStatus(LiveRegionMode.Polite, "No currencies match.")

        show = false
        waitForIdle()
        assertNoLiveStatuses()

        mainClock.autoAdvance = false
        show = true
        mainClock.advanceTimeByFrame()
        waitForIdle()
        onNodeWithTag(statusTag)
            .assertLiveStatus(LiveRegionMode.Polite, "")
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeByFrame()
        waitForIdle()
        onNodeWithTag(statusTag)
            .assertLiveStatus(LiveRegionMode.Polite, "No currencies match.")
    }
}
