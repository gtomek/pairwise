package uk.org.tomek.pairwise.ui.components

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow

/**
 * Adapts Compose's state-based text field API to the plain [String] state held by view models.
 *
 * User edits flow out through [onValueChange], and caller-driven changes to [value] (a reset, a
 * restored draft, …) are pushed back into the field. The comparison on both sides keeps the two
 * sources from echoing the same text back at each other, while external updates move the cursor
 * to the end of the replacement text.
 */
@Composable
internal fun rememberBridgedTextFieldState(value: String, onValueChange: (String) -> Unit): TextFieldState {
    val state = rememberTextFieldState(value)
    val latestValue by rememberUpdatedState(value)
    val latestOnValueChange by rememberUpdatedState(onValueChange)

    LaunchedEffect(state, value) {
        if (state.text.toString() != value) state.setTextAndPlaceCursorAtEnd(value)
    }

    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
            .collect { text ->
                if (text != latestValue) latestOnValueChange(text)
            }
    }

    return state
}
