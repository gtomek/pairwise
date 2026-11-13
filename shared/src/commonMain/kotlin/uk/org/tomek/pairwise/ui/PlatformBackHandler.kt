package uk.org.tomek.pairwise.ui

import androidx.compose.runtime.Composable

/**
 * Routes the platform's own back affordance (the Android system back gesture) into the
 * app's hand-rolled navigation. Other platforms leave this as a no-op; desktop and web
 * use the Escape key instead.
 */
@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)
