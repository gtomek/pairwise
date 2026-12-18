package uk.org.tomek.pairwise

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import dev.zacsweers.metro.createGraphFactory
import uk.org.tomek.pairwise.di.AppGraph
import uk.org.tomek.pairwise.persistence.JavaPreferencesStore
import java.awt.Dimension

/** Narrow floor that still supports the 320dp reflow target with adaptive app bars. */
private const val MIN_WINDOW_WIDTH = 320
private const val MIN_WINDOW_HEIGHT = 480

fun main() {
    val appGraph = createGraphFactory<AppGraph.Factory>().create(JavaPreferencesStore())

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Pairwise",
        ) {
            // Keep the window at least phone-sized so the app bar and the rates rows
            // never get squeezed below their design width.
            LaunchedEffect(Unit) {
                window.minimumSize = Dimension(MIN_WINDOW_WIDTH, MIN_WINDOW_HEIGHT)
            }
            App(appGraph)
        }
    }
}
