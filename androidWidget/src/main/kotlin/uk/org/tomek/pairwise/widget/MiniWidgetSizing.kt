package uk.org.tomek.pairwise.widget

private const val MINI_HORIZONTAL_CHROME_DP = 8f
private const val MINI_AVAILABLE_MIN_DP = 16f
private const val REGULAR_HORIZONTAL_CHROME_DP = 22f
internal const val MONOSPACE_CHAR_WIDTH_FACTOR = 0.62f
private const val MINI_RATE_FONT_MIN = 7f
private const val MINI_RATE_FONT_MAX = 16f
private const val MINI_DELTA_FONT_MIN = 7f
private const val MINI_DELTA_FONT_MAX = 11f
private const val REGULAR_RATE_FONT_MIN = 14f
private const val REGULAR_RATE_FONT_MAX = 26f
private const val MINI_FLAG_MIN_WIDTH_DP = 14f
private const val MINI_FLAG_MAX_WIDTH_DP = 21f
private const val MINI_FLAG_GAP_DP = 4f
private const val MINI_FLAG_HEIGHT_RATIO = 16f / 21f

/** Sizes the mini flags and text from the width the launcher actually gives the cell. */
internal fun miniFlagWidthDp(widgetWidthDp: Float): Float {
    val available = miniAvailableWidthDp(widgetWidthDp)
    return ((available - MINI_FLAG_GAP_DP) / 2f).coerceIn(MINI_FLAG_MIN_WIDTH_DP, MINI_FLAG_MAX_WIDTH_DP)
}

internal fun miniFlagHeightDp(widgetWidthDp: Float): Float = miniFlagWidthDp(widgetWidthDp) * MINI_FLAG_HEIGHT_RATIO

internal fun miniRateFontSize(widgetWidthDp: Float, rateLength: Int): Float =
    miniFontSize(widgetWidthDp, rateLength, MINI_RATE_FONT_MIN, MINI_RATE_FONT_MAX)

internal fun miniDeltaFontSize(widgetWidthDp: Float, deltaLength: Int): Float =
    miniFontSize(widgetWidthDp, deltaLength, MINI_DELTA_FONT_MIN, MINI_DELTA_FONT_MAX)

internal fun regularRateFontSize(widgetWidthDp: Float, rateLength: Int): Float =
    fontSizeFor(regularAvailableWidthDp(widgetWidthDp), rateLength, REGULAR_RATE_FONT_MIN, REGULAR_RATE_FONT_MAX)

internal fun widgetRateMaxChars(widgetWidthDp: Float, isMini: Boolean): Int {
    val available = if (isMini) miniAvailableWidthDp(widgetWidthDp) else regularAvailableWidthDp(widgetWidthDp)
    val minFont = if (isMini) MINI_RATE_FONT_MIN else REGULAR_RATE_FONT_MIN
    return (available / (minFont * MONOSPACE_CHAR_WIDTH_FACTOR))
        .toInt()
        .coerceAtLeast(MIN_WIDGET_RATE_CHARS)
}

internal fun miniAvailableWidthDp(widgetWidthDp: Float): Float =
    (widgetWidthDp - MINI_HORIZONTAL_CHROME_DP).coerceAtLeast(MINI_AVAILABLE_MIN_DP)

internal fun regularAvailableWidthDp(widgetWidthDp: Float): Float =
    (widgetWidthDp - REGULAR_HORIZONTAL_CHROME_DP).coerceAtLeast(MINI_AVAILABLE_MIN_DP)

private fun miniFontSize(widgetWidthDp: Float, textLength: Int, min: Float, max: Float): Float =
    fontSizeFor(miniAvailableWidthDp(widgetWidthDp), textLength, min, max)

private fun fontSizeFor(availableWidthDp: Float, textLength: Int, min: Float, max: Float): Float {
    val widthPerChar = availableWidthDp / textLength.coerceAtLeast(1)
    return (widthPerChar / MONOSPACE_CHAR_WIDTH_FACTOR).coerceIn(min, max)
}
