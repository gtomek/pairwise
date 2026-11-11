package uk.org.tomek.talary.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalTalaryColors = staticCompositionLocalOf { LightTalaryColors }

@Composable
fun TalaryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkTalaryColors else LightTalaryColors

    CompositionLocalProvider(LocalTalaryColors provides colors) {
        MaterialTheme(
            colorScheme = colors.toMaterialScheme(darkTheme),
            content = content,
        )
    }
}

private fun TalaryColors.toMaterialScheme(dark: Boolean) =
    if (dark) {
        darkColorScheme(
            primary = accent,
            onPrimary = background,
            primaryContainer = accentSoft,
            onPrimaryContainer = ink,
            secondary = muted,
            onSecondary = background,
            background = background,
            onBackground = ink,
            surface = surface,
            onSurface = ink,
            surfaceVariant = surfaceElevated,
            onSurfaceVariant = muted,
            outline = lineStrong,
            outlineVariant = line,
            error = down,
            onError = background,
            scrim = Color.Black,
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accentSoft,
            onPrimaryContainer = ink,
            secondary = muted,
            onSecondary = Color.White,
            background = background,
            onBackground = ink,
            surface = surface,
            onSurface = ink,
            surfaceVariant = surfaceElevated,
            onSurfaceVariant = muted,
            outline = lineStrong,
            outlineVariant = line,
            error = down,
            onError = Color.White,
            scrim = Color.Black,
        )
    }
