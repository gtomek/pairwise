package uk.org.tomek.pairwise.widget

import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.graphics.Color
import uk.org.tomek.pairwise.domain.model.CurrencyPair

/** The two surfaces the launcher widget can use. */
internal enum class WidgetSurface {
    Glass,
    Solid,
}

/** Follow the launcher's night mode or override it for this widget. */
internal enum class WidgetTheme {
    System,
    Dark,
    Light,
}

/**
 * Everything the launcher remembers for one widget instance.
 *
 * The pair stays first because the worker and the refresh scheduler still need it without
 * caring about appearance. The defaults preserve the previous widget behaviour: glass surface,
 * system theme, and previous-day change. Larger layouts always show pair codes; the 1×1 mini
 * layout never does.
 */
internal data class WidgetSettings(
    val pair: CurrencyPair = CurrencyPair.Default,
    val surface: WidgetSurface = WidgetSurface.Glass,
    val theme: WidgetTheme = WidgetTheme.System,
    val showWeekChange: Boolean = false,
)

/** Widget-specific colour tokens, shared by both layouts. */
internal data class WidgetPalette(
    val surface: Color,
    val line: Color,
    val ink: Color,
    val soft: Color,
    val up: Color,
    val down: Color,
    val sparkLine: Color,
    val sparkFill: Color,
)

private val DarkGlassPalette = WidgetPalette(
    surface = Color(0x75060A09),
    line = Color(0x29FFFFFF),
    ink = Color(0xFFF8FBF9),
    soft = Color(0xFFC6D0CA),
    up = Color(0xFF7EF0BD),
    down = Color(0xFFFFB3AA),
    sparkLine = Color(0xFFF8FBF9),
    sparkFill = Color(0x12F8FBF9),
)

private val DarkSolidPalette = DarkGlassPalette.copy(
    surface = Color(0xFF151C1E),
    line = Color(0xFF263032),
)

private val LightGlassPalette = WidgetPalette(
    surface = Color(0x9EFFFFFF),
    line = Color(0xC7FFFFFF),
    ink = Color(0xFF121715),
    soft = Color(0xFF2F3833),
    up = Color(0xFF05412D),
    down = Color(0xFF64120E),
    sparkLine = Color(0xFF121715),
    sparkFill = Color(0x12121715),
)

private val LightSolidPalette = LightGlassPalette.copy(
    surface = Color(0xFFFFFFFF),
    line = Color(0xFFE2E6E0),
)

internal fun WidgetSettings.palette(context: Context): WidgetPalette {
    val dark = when (theme) {
        WidgetTheme.Dark -> true

        WidgetTheme.Light -> false

        WidgetTheme.System -> {
            val mode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            mode == Configuration.UI_MODE_NIGHT_YES
        }
    }
    val glass = surface == WidgetSurface.Glass

    return when {
        dark && glass -> DarkGlassPalette
        dark -> DarkSolidPalette
        glass -> LightGlassPalette
        else -> LightSolidPalette
    }
}
