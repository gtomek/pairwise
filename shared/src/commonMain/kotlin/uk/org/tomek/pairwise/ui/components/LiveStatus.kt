package uk.org.tomek.pairwise.ui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.delay

/** Delay before a changing search status is exposed to accessibility services. */
internal const val SEARCH_STATUS_SETTLE_MILLIS = 350L

/**
 * Displays [text] and, when [mode] and [announceText] are present, makes that same node the
 * live-region status.
 *
 * There is no hidden copy of the message: the visible text and the live-region semantics share
 * one node. The node is mounted with empty accessible text before the first announcement, giving
 * web's `aria-live` mapping an existing region to update. Recomposition with the same message
 * does not write the semantics again, so it is not announced repeatedly.
 */
@Composable
internal fun LiveStatusText(
    text: String,
    mode: LiveRegionMode?,
    modifier: Modifier = Modifier,
    announceText: String? = text,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    state: LiveStatusState? = null,
) {
    val announcement = announceText?.takeIf { mode != null }
    val exposedText = rememberExposedStatusText(announcement, state)
    val liveMode = mode.takeIf { announcement != null }
    val semanticsModifier = if (liveMode == null) {
        modifier
    } else {
        modifier.clearAndSetSemantics {
            liveRegion = liveMode
            this.text = AnnotatedString(exposedText)
        }
    }

    Text(
        text = text,
        modifier = semanticsModifier,
        style = style,
        color = color,
        textAlign = textAlign,
    )
}

/**
 * Holds the accessible announcement text already exposed for one status.
 *
 * Statuses inside lazy lists lose plain remembered state when their item scrolls out of
 * composition. Hoisting this holder above the list keeps the exposed text across scrolling,
 * while [rememberLiveStatusState] clears it when the logical status becomes absent so a later
 * return can announce again.
 */
@Stable
internal class LiveStatusState {
    internal var exposedText by mutableStateOf("")
        private set

    internal fun expose(text: String) {
        exposedText = text
    }

    internal fun reset() {
        exposedText = ""
    }
}

/**
 * Remembers a [LiveStatusState] above a lazy list and resets it whenever [announcement] is absent.
 *
 * Pass the returned holder to [LiveStatusText] so scrolling does not re-expose an unchanged
 * status. Clearing a status resets the holder even when its item is not composed, preserving a
 * fresh announcement when the status returns.
 */
@Composable
internal fun rememberLiveStatusState(announcement: String?): LiveStatusState {
    val state = remember { LiveStatusState() }
    SideEffect {
        if (announcement == null) state.reset()
    }
    return state
}

/**
 * Delays changes to the announced search status until the query has been stable for a moment.
 *
 * Clearing the message takes effect immediately so leaving the search state does not keep a
 * stale live region behind. A message that settles to the value already exposed does not
 * produce a new announcement.
 */
@Composable
internal fun rememberSettledAnnouncement(message: String?, delayMillis: Long = SEARCH_STATUS_SETTLE_MILLIS): String? {
    var settled by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(message, delayMillis) {
        when {
            message == null -> settled = null

            message == settled -> Unit

            else -> {
                delay(delayMillis)
                settled = message
            }
        }
    }

    return settled.takeIf { message != null }
}

@Composable
private fun rememberExposedStatusText(announcement: String?, state: LiveStatusState?): String {
    if (state != null) {
        LaunchedEffect(state, announcement) {
            if (announcement == null || announcement == state.exposedText) return@LaunchedEffect
            if (state.exposedText.isEmpty()) withFrameNanos { }
            state.expose(announcement)
        }
        return state.exposedText
    }

    // A disabled or cleared region starts fresh, so exposing the same message again is a new
    // event rather than a recomposition.
    var exposed by remember(announcement != null) { mutableStateOf("") }

    LaunchedEffect(announcement) {
        if (announcement == null || announcement == exposed) return@LaunchedEffect
        if (exposed.isEmpty()) withFrameNanos { }
        exposed = announcement
    }

    return exposed
}
