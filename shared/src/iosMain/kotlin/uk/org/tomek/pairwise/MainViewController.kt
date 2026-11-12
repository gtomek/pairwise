package uk.org.tomek.pairwise

import androidx.compose.ui.window.ComposeUIViewController
import dev.zacsweers.metro.createGraph
import platform.UIKit.UIViewController
import uk.org.tomek.pairwise.di.AppGraph

private val appGraph: AppGraph by lazy { createGraph<AppGraph>() }

fun MainViewController(): UIViewController = ComposeUIViewController {
    App(appGraph)
}
