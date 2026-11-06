package uk.org.tomek.talary.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BrandGreen = Color(0xFF2F6B4F)
private val BrandGreenDark = Color(0xFF9AD5B4)

private val LightColors = lightColorScheme(
    primary = BrandGreen,
    secondary = Color(0xFF4F6354),
    tertiary = Color(0xFF3D6473),
)

private val DarkColors = darkColorScheme(
    primary = BrandGreenDark,
    secondary = Color(0xFFB7CCB9),
    tertiary = Color(0xFFA5CDDD),
)

@Composable
fun TalaryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
