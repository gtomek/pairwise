package uk.org.tomek.pairwise

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import dev.zacsweers.metro.createGraphFactory
import uk.org.tomek.pairwise.di.AppGraph
import uk.org.tomek.pairwise.persistence.JavaPreferencesStore
import java.awt.Dimension

/** Phone-sized floor so the app bar and rate rows keep their design width. */
private const val MIN_WINDOW_WIDTH = 360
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
