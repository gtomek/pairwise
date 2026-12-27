package uk.org.tomek.pairwise.ui.testing

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextEquals

internal fun SemanticsNodeInteraction.assertLiveStatus(mode: LiveRegionMode, text: String): SemanticsNodeInteraction =
    assert(
        SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, mode),
    ).assertTextEquals(text)

internal fun SemanticsNodeInteraction.assertNotLiveStatus(): SemanticsNodeInteraction = assert(
    SemanticsMatcher.keyNotDefined(SemanticsProperties.LiveRegion),
)

internal fun ComposeUiTest.assertSingleLiveStatus(mode: LiveRegionMode, text: String): SemanticsNodeInteraction {
    val onlyLive = onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion))
    onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion))
        .assertCountEquals(1)
    return onlyLive.assertLiveStatus(mode, text)
}

internal fun ComposeUiTest.assertNoLiveStatuses() {
    onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion))
        .assertCountEquals(0)
}

internal fun ComposeUiTest.advanceFrames(count: Int = 3) {
    repeat(count) { mainClock.advanceTimeByFrame() }
    waitForIdle()
}
