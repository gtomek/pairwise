package uk.org.tomek.pairwise.ui.components

/**
 * How much horizontal room the window has, using the Material 3 window size class cut-offs.
 *
 * The thresholds match `WindowWidthSizeClass` so the app can switch to
 * `androidx.compose.material3.adaptive` later without re-measuring anything.
 */
enum class PairwiseWidthClass { Compact, Medium, Expanded }
