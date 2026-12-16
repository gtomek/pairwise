package uk.org.tomek.pairwise.ui

import androidx.compose.runtime.Composable

/** Synchronizes host chrome (system bars, browser theme metadata) with the resolved app theme. */
@Composable
expect fun PlatformThemeChrome(darkTheme: Boolean)
