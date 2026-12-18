package uk.org.tomek.pairwise.ui.detail

import uk.org.tomek.pairwise.domain.model.RatePoint
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

internal const val TICK_COUNT = 4

/** Vertical padding added to the value range so the line never touches the chart edges. */
private const val RANGE_PADDING_RATIO = 0.08

/** Fallback padding for a perfectly flat series, where the span is zero. */
private const val FLAT_RANGE_PADDING_RATIO = 0.01

private const val PAD_LEFT_DP = 44f
private const val PAD_RIGHT_DP = 10f
private const val PAD_TOP_DP = 12f
private const val PAD_BOTTOM_DP = 22f

/** Minimum height available to the plotted line and filled area, excluding axis insets. */
internal const val MIN_PLOT_HEIGHT_DP = 188f

/** Gap between a value tick label and the left edge of the plot. */
internal const val TICK_LABEL_GAP_DP = 7f

/** Breathing room above the top tick label. */
internal const val TOP_LABEL_GAP_DP = 2f

/** Gap between the bottom date labels and the canvas edge. */
internal const val DATE_LABEL_BOTTOM_GAP_DP = 6f

internal data class ChartInsets(val left: Float, val top: Float, val right: Float, val bottom: Float)

/** Maximum width available for tooltip text after margins and horizontal padding. */
internal fun tooltipContentMaxWidth(chartWidth: Float, horizontalMargin: Float, horizontalPadding: Float): Float =
    max(1f, chartWidth - 2f * horizontalMargin - 2f * horizontalPadding)

/**
 * Derives chart padding from measured axis label sizes and the minimum paddings.
 *
 * All sizes are in pixels. Label sizes grow with the user's font scale, so the insets grow
 * with them and keep every axis label inside the canvas.
 */
internal fun calculateChartInsets(
    maxTickLabelWidth: Float,
    maxTickLabelHeight: Float,
    maxDateLabelHeight: Float,
    density: Float,
): ChartInsets {
    val tickWidth = max(0f, maxTickLabelWidth)
    val tickHeight = max(0f, maxTickLabelHeight)
    val dateHeight = max(0f, maxDateLabelHeight)
    return ChartInsets(
        left = max(PAD_LEFT_DP * density, tickWidth + TICK_LABEL_GAP_DP * density),
        top = max(PAD_TOP_DP * density, tickHeight / 2f + TOP_LABEL_GAP_DP * density),
        right = PAD_RIGHT_DP * density,
        bottom = max(PAD_BOTTOM_DP * density, dateHeight + DATE_LABEL_BOTTOM_GAP_DP * density),
    )
}

internal data class ChartValueRange(val min: Double, val max: Double, val tickStep: Double)

/** Computes the padded value range shared by geometry and axis label formatting. */
internal fun chartValueRange(points: List<RatePoint>): ChartValueRange? {
    if (points.size < 2) return null

    var min = points.minOf { it.rate }
    var maxValue = points.maxOf { it.rate }

    if (min == maxValue) {
        val padding = abs(min) * FLAT_RANGE_PADDING_RATIO
        val usable = if (padding == 0.0) FLAT_RANGE_PADDING_RATIO else padding
        min -= usable
        maxValue += usable
    } else {
        val span = maxValue - min
        min -= span * RANGE_PADDING_RATIO
        maxValue += span * RANGE_PADDING_RATIO
    }

    return ChartValueRange(
        min = min,
        max = maxValue,
        tickStep = (maxValue - min) / (TICK_COUNT - 1),
    )
}

internal data class ChartGeometry(
    val width: Float,
    val height: Float,
    val padLeft: Float,
    val padRight: Float,
    val padTop: Float,
    val padBottom: Float,
    val min: Double,
    val max: Double,
    val tickStep: Double,
    val xs: List<Float>,
    val ys: List<Float>,
) {
    fun yAt(value: Double): Float = padTop + (1 - (value - min) / (max - min)).toFloat() * (height - padTop - padBottom)

    fun indexAt(x: Float): Int {
        val inner = max(1f, width - padLeft - padRight)
        val ratio = ((x - padLeft) / inner).coerceIn(0f, 1f)
        return (ratio * (xs.size - 1)).roundToInt().coerceIn(0, xs.lastIndex)
    }
}

internal fun buildChartGeometry(
    points: List<RatePoint>,
    width: Float,
    height: Float,
    density: Float,
    padLeft: Float = PAD_LEFT_DP * density,
    padRight: Float = PAD_RIGHT_DP * density,
    padTop: Float = PAD_TOP_DP * density,
    padBottom: Float = PAD_BOTTOM_DP * density,
): ChartGeometry? {
    if (width <= 0f || height <= 0f || points.size < 2) return null
    val range = chartValueRange(points) ?: return null

    val innerW = max(1f, width - padLeft - padRight)
    val innerH = max(1f, height - padTop - padBottom)

    val xs = points.mapIndexed { index, _ ->
        padLeft + (index.toFloat() / (points.size - 1)) * innerW
    }
    val ys = points.map { point ->
        padTop + (1 - (point.rate - range.min) / (range.max - range.min)).toFloat() * innerH
    }

    return ChartGeometry(
        width = width,
        height = height,
        padLeft = padLeft,
        padRight = padRight,
        padTop = padTop,
        padBottom = padBottom,
        min = range.min,
        max = range.max,
        tickStep = range.tickStep,
        xs = xs,
        ys = ys,
    )
}
