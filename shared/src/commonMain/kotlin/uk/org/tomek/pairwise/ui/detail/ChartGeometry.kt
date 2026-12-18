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

internal fun buildChartGeometry(points: List<RatePoint>, width: Float, height: Float, density: Float): ChartGeometry? {
    if (width <= 0f || height <= 0f || points.size < 2) return null

    val padLeft = PAD_LEFT_DP * density
    val padRight = PAD_RIGHT_DP * density
    val padTop = PAD_TOP_DP * density
    val padBottom = PAD_BOTTOM_DP * density
    val innerW = max(1f, width - padLeft - padRight)
    val innerH = max(1f, height - padTop - padBottom)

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

    val xs = points.mapIndexed { index, _ ->
        padLeft + (index.toFloat() / (points.size - 1)) * innerW
    }
    val ys = points.map { point ->
        padTop + (1 - (point.rate - min) / (maxValue - min)).toFloat() * innerH
    }

    return ChartGeometry(
        width = width,
        height = height,
        padLeft = padLeft,
        padRight = padRight,
        padTop = padTop,
        padBottom = padBottom,
        min = min,
        max = maxValue,
        tickStep = (maxValue - min) / (TICK_COUNT - 1),
        xs = xs,
        ys = ys,
    )
}
