package uk.org.tomek.talary

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController
import uk.org.tomek.talary.di.initKoin

fun MainViewController(): UIViewController {
    initKoin()

    return ComposeUIViewController { App() }
}
