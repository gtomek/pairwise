package uk.org.tomek.talary

import androidx.compose.ui.window.ComposeUIViewController
import dev.zacsweers.metro.createGraph
import platform.UIKit.UIViewController
import uk.org.tomek.talary.di.AppGraph

private val appGraph: AppGraph by lazy { createGraph<AppGraph>() }

fun MainViewController(): UIViewController = ComposeUIViewController {
    App(appGraph)
}
