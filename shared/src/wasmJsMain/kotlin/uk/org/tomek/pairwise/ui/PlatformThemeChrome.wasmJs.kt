package uk.org.tomek.pairwise.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import kotlin.JsFun
import kotlin.js.ExperimentalWasmJsInterop

@Composable
actual fun PlatformThemeChrome(darkTheme: Boolean) {
    SideEffect { applyThemeChrome(darkTheme) }
}

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun(
    """(dark) => {
        const root = globalThis.document.documentElement;
        const theme = dark ? "dark" : "light";
        root.setAttribute("data-theme", theme);
        root.style.colorScheme = theme;
        const meta = globalThis.document.querySelector("meta[name='theme-color']");
        if (meta) meta.setAttribute("content", dark ? "#0b0f10" : "#f4f6f3");
    }""",
)
private external fun applyThemeChrome(dark: Boolean)
