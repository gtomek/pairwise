package uk.org.tomek.pairwise.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import kotlinx.browser.document
import org.w3c.dom.HTMLElement

@Composable
actual fun PlatformThemeChrome(darkTheme: Boolean) {
    SideEffect {
        val root = document.documentElement as? HTMLElement ?: return@SideEffect
        val theme = if (darkTheme) "dark" else "light"
        root.setAttribute("data-theme", theme)
        root.style.setProperty("color-scheme", theme)
        document.querySelector("meta[name='theme-color']")?.setAttribute(
            "content",
            if (darkTheme) DARK_THEME_COLOR else LIGHT_THEME_COLOR,
        )
    }
}

private const val LIGHT_THEME_COLOR = "#f4f6f3"
private const val DARK_THEME_COLOR = "#0b0f10"
