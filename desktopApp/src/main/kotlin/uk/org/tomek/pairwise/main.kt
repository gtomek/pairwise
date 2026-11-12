package uk.org.tomek.pairwise

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import dev.zacsweers.metro.createGraph
import java.awt.Dimension
import uk.org.tomek.pairwise.di.AppGraph

fun main() {
    val appGraph = createGraph<AppGraph>()

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Pairwise",
        ) {
            // Keep the window at least phone-sized so the app bar and the rates rows
            // never get squeezed below their design width.
            LaunchedEffect(Unit) {
                window.minimumSize = Dimension(360, 480)
            }
            App(appGraph)
        }
    }
}
