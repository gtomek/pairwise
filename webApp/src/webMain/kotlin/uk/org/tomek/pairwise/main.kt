package uk.org.tomek.pairwise

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import dev.zacsweers.metro.createGraph
import uk.org.tomek.pairwise.di.AppGraph

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val appGraph = createGraph<AppGraph>()

    ComposeViewport {
        App(appGraph)
    }
}
