package uk.org.tomek.pairwise.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * The design's colour tokens.
 *
 * Light values come straight from the prototype. The dark set is derived from the same
 * tokens (see [deriveDark]) so there is one source of truth, with a few contrast-sensitive
 * values pinned to the prototype's own dark variants.
 */
@Immutable
data class PairwiseColors(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val ink: Color,
    val inkSecondary: Color,
    val muted: Color,
    val faint: Color,
    val line: Color,
    val lineStrong: Color,
    val accent: Color,
    val onAccent: Color,
    val accentStrong: Color,
    val accentSoft: Color,
    val hero: Color,
    val heroLine: Color,
    val heroText: Color,
    val heroMuted: Color,
    val up: Color,
    val down: Color,
    val upOnHero: Color,
    val downOnHero: Color,
    val chartGrid: Color,
    val chartAxis: Color,
    val chartFill: Color,
    val skeleton: Color,
    val controlTrack: Color,
    val tooltipBackground: Color,
    val tooltipText: Color,
    val tooltipMuted: Color,
)

val LightPairwiseColors = PairwiseColors(
    background = Color(0xFFF3F5F2),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFFAFBF9),
    ink = Color(0xFF121715),
    inkSecondary = Color(0xFF3D4642),
    muted = Color(0xFF5F6963),
    faint = Color(0xFF8B958F),
    line = Color(0xFFE2E6E0),
    lineStrong = Color(0xFFD2D8D1),
    accent = Color(0xFF2B41D8),
    onAccent = Color(0xFFFFFFFF),
    accentStrong = Color(0xFF1F31B4),
    accentSoft = Color(0xFFE9ECFB),
    hero = Color(0xFF0C1113),
    heroLine = Color(0xFF2A3436),
    heroText = Color(0xFFEEF2EE),
    heroMuted = Color(0xFF9AA6A0),
    up = Color(0xFF0A6B4A),
    down = Color(0xFFA3231D),
    upOnHero = Color(0xFF63DCAA),
    downOnHero = Color(0xFFFFA096),
    chartGrid = Color(0xFFE6E9E3),
    chartAxis = Color(0xFF6A746D),
    chartFill = Color(0x172B41D8),
    skeleton = Color(0xFFEDF0EB),
    controlTrack = Color(0xFFE5E9E3),
    tooltipBackground = Color(0xFF121715),
    tooltipText = Color(0xFFFFFFFF),
    tooltipMuted = Color(0xFFB9C4BE),
)

/** Derives the dark palette from the light tokens instead of duplicating every value. */
// Blend ratios are design tokens; naming each one would not add clarity.
@Suppress("MagicNumber")
fun PairwiseColors.deriveDark(): PairwiseColors {
    val darkBackground = hero
    val darkAccent = lerp(accent, Color.White, 0.38f)
    val darkHero = lerp(hero, Color.White, 0.09f)

    return copy(
        background = darkBackground,
        surface = lerp(hero, Color.White, 0.05f),
        surfaceElevated = darkHero,
        ink = heroText,
        inkSecondary = lerp(heroText, hero, 0.22f),
        muted = heroMuted,
        faint = lerp(heroMuted, hero, 0.22f),
        line = heroLine,
        lineStrong = lerp(heroLine, Color.White, 0.10f),
        accent = darkAccent,
        accentStrong = lerp(accent, Color.White, 0.55f),
        accentSoft = lerp(hero, accent, 0.16f),
        // In dark mode the hero card lifts off the page instead of sitting on it.
        hero = darkHero,
        heroLine = lerp(heroLine, Color.White, 0.10f),
        heroText = lerp(upOnHero, Color.White, 0.10f),
        heroMuted = heroMuted,
        up = upOnHero,
        down = downOnHero,
        chartGrid = heroLine,
        chartAxis = heroMuted,
        chartFill = darkAccent.copy(alpha = 0.14f),
        skeleton = lerp(hero, Color.White, 0.07f),
        // Keep the track darker than the page so the active period reads as a raised tab.
        controlTrack = lerp(hero, Color.White, 0.02f),
        tooltipBackground = lerp(hero, Color.White, 0.16f),
        tooltipText = heroText,
        tooltipMuted = heroMuted,
    )
}

val DarkPairwiseColors: PairwiseColors = LightPairwiseColors.deriveDark()
