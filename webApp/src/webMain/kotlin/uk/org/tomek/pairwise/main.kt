package uk.org.tomek.pairwise

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import dev.zacsweers.metro.createGraphFactory
import uk.org.tomek.pairwise.di.AppGraph
import uk.org.tomek.pairwise.persistence.LocalStorageStore

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val appGraph = createGraphFactory<AppGraph.Factory>().create(LocalStorageStore())

    ComposeViewport {
        App(appGraph)
    }
}
