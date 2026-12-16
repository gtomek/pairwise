package uk.org.tomek.pairwise.ui

/**
 * The resolved app theme, read by the iOS status-bar delegate.
 *
 * Kept outside the composable file so the delegate can observe changes without changing
 * the Compose host's interface style (which would stop system-theme following).
 */
internal object IosStatusBarTheme {
    var dark: Boolean = false
}
