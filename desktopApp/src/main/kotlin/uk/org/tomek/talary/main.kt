package uk.org.tomek.talary

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import dev.zacsweers.metro.createGraph
import uk.org.tomek.talary.di.AppGraph

fun main() {
    val appGraph = createGraph<AppGraph>()

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Talary",
        ) {
            App(appGraph)
        }
    }
}
