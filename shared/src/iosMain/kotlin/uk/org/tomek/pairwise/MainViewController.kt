package uk.org.tomek.pairwise

import androidx.compose.ui.window.ComposeUIViewController
import dev.zacsweers.metro.createGraphFactory
import platform.UIKit.UIViewController
import uk.org.tomek.pairwise.di.AppGraph
import uk.org.tomek.pairwise.persistence.UserDefaultsStore

private val appGraph: AppGraph by lazy {
    createGraphFactory<AppGraph.Factory>().create(UserDefaultsStore())
}

fun MainViewController(): UIViewController = ComposeUIViewController {
    App(appGraph)
}
