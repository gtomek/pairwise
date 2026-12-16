package uk.org.tomek.pairwise.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.uikit.LocalUIViewController

@Composable
actual fun PlatformThemeChrome(darkTheme: Boolean) {
    val controller = LocalUIViewController.current
    SideEffect {
        IosStatusBarTheme.dark = darkTheme
        controller.setNeedsStatusBarAppearanceUpdate()
        controller.parentViewController?.setNeedsStatusBarAppearanceUpdate()
    }
}
