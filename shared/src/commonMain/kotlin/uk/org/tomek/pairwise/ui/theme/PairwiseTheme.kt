package uk.org.tomek.pairwise.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalPairwiseColors = staticCompositionLocalOf { LightPairwiseColors }

@Composable
fun PairwiseTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkPairwiseColors else LightPairwiseColors

    CompositionLocalProvider(LocalPairwiseColors provides colors) {
        MaterialTheme(
            colorScheme = colors.toMaterialScheme(darkTheme),
            content = content,
        )
    }
}

private fun PairwiseColors.toMaterialScheme(dark: Boolean) = if (dark) {
    darkColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accentSoft,
        onPrimaryContainer = ink,
        secondary = muted,
        onSecondary = onAccent,
        background = background,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = surfaceElevated,
        onSurfaceVariant = muted,
        outline = controlBorder,
        outlineVariant = line,
        error = down,
        onError = onAccent,
        scrim = Color.Black,
    )
} else {
    lightColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accentSoft,
        onPrimaryContainer = ink,
        secondary = muted,
        onSecondary = onAccent,
        background = background,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = surfaceElevated,
        onSurfaceVariant = muted,
        outline = controlBorder,
        outlineVariant = line,
        error = down,
        onError = onAccent,
        scrim = Color.Black,
    )
}
