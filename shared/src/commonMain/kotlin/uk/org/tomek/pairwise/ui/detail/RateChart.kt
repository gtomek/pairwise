package uk.org.tomek.pairwise.ui.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.RatePoint
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.resources.Res
import uk.org.tomek.pairwise.resources.chart_tooltip_rate
import uk.org.tomek.pairwise.ui.format.AppLocale
import uk.org.tomek.pairwise.ui.format.MonthNames
import uk.org.tomek.pairwise.ui.format.formatAxisDate
import uk.org.tomek.pairwise.ui.format.formatAxisValue
import uk.org.tomek.pairwise.ui.format.formatDateLong
import uk.org.tomek.pairwise.ui.format.formatRate
import uk.org.tomek.pairwise.ui.format.rememberAppLocale
import uk.org.tomek.pairwise.ui.format.rememberMonthNames
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * A hand-drawn rate chart.
 *
 * The prototype's geometry is reproduced directly: four horizontal grid lines padded by 8%
 * of the series span, a filled area under the line, and a crosshair that follows a drag,
 * a tap or the arrow keys. The tooltip is painted into the same canvas so it can be
 * clamped to the card without a second layout pass.
 */
@Composable
fun RateChart(
    points: List<RatePoint>,
    pair: CurrencyPair,
    period: ChartPeriod,
    locale: AppLocale,
    months: MonthNames,
    helpText: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPairwiseColors.current
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val focusRequester = remember { FocusRequester() }

    var hoverIndex by remember(points) { mutableIntStateOf(-1) }

    val hovered = points.getOrNull(hoverIndex)
    val tooltipDate = hovered?.let { formatDateLong(it.date, months, locale) } ?: ""
    val tooltipRate = if (hovered != null) {
        stringResource(
            Res.string.chart_tooltip_rate,
            pair.base,
            formatRate(hovered.rate, locale),
            pair.quote,
        )
    } else {
        ""
    }

    val axisStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 9.5.sp,
        color = colors.chartAxis,
    )
    val tooltipDateStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 10.sp,
        color = colors.tooltipMuted,
    )
    val tooltipRateStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 12.sp,
        color = colors.tooltipText,
    )

    Box(
        modifier = modifier
            .height(222.dp)
            .semantics {
                contentDescription = helpText
                if (tooltipRate.isNotEmpty()) {
                    stateDescription = "$tooltipRate, $tooltipDate"
                }
            }
            .focusRequester(focusRequester)
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown || points.size < 2) {
                    return@onKeyEvent false
                }
                when (event.key) {
                    Key.DirectionLeft -> {
                        hoverIndex = when {
                            hoverIndex < 0 -> points.lastIndex
                            hoverIndex == 0 -> 0
                            else -> hoverIndex - 1
                        }
                        true
                    }

                    Key.DirectionRight -> {
                        hoverIndex = when {
                            hoverIndex < 0 -> 0
                            hoverIndex == points.lastIndex -> points.lastIndex
                            else -> hoverIndex + 1
                        }
                        true
                    }

                    else -> false
                }
            }
            .focusable()
            .pointerInput(points) {
                detectTapGestures { offset ->
                    val geometry = buildGeometry(points, size, density) ?: return@detectTapGestures
                    focusRequester.requestFocus()
                    hoverIndex = geometry.indexAt(offset.x)
                }
            }
            .pointerInput(points) {
                detectDragGestures(
                    onDragStart = { offset ->
                        buildGeometry(points, size, density)?.let { hoverIndex = it.indexAt(offset.x) }
                    },
                    onDrag = { change, _ ->
                        buildGeometry(points, size, density)?.let {
                            change.consume()
                            hoverIndex = it.indexAt(change.position.x)
                        }
                    },
                )
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val geometry = buildGeometry(
                points = points,
                size = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                density = density,
            ) ?: return@Canvas
            val gridStroke = 1.dp.toPx()
            val innerRight = geometry.width - geometry.padRight

            // Horizontal grid and value labels.
            for (tick in 0 until TICK_COUNT) {
                val value = geometry.min + geometry.tickStep * tick
                val y = geometry.yAt(value)
                drawLine(
                    color = colors.chartGrid,
                    start = Offset(geometry.padLeft, y),
                    end = Offset(innerRight, y),
                    strokeWidth = gridStroke,
                )

                val label = formatAxisValue(value, geometry.tickStep, locale)
                val measured = textMeasurer.measure(label, axisStyle)
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(
                        x = geometry.padLeft - 7.dp.toPx() - measured.size.width,
                        y = y - measured.size.height / 2f,
                    ),
                )
            }

            // Date labels: first and last observation only.
            val firstLabel = formatAxisDate(points.first().date, period.months, months, locale)
            val firstMeasured = textMeasurer.measure(firstLabel, axisStyle)
            drawText(
                textLayoutResult = firstMeasured,
                topLeft = Offset(
                    x = geometry.padLeft,
                    y = geometry.height - 6.dp.toPx() - firstMeasured.size.height,
                ),
            )

            val lastLabel = formatAxisDate(points.last().date, period.months, months, locale)
            val lastMeasured = textMeasurer.measure(lastLabel, axisStyle)
            drawText(
                textLayoutResult = lastMeasured,
                topLeft = Offset(
                    x = innerRight - lastMeasured.size.width,
                    y = geometry.height - 6.dp.toPx() - lastMeasured.size.height,
                ),
            )

            // Area and line.
            val line = Path()
            val area = Path()
            points.forEachIndexed { index, point ->
                val x = geometry.xs[index]
                val y = geometry.ys[index]
                if (index == 0) {
                    line.moveTo(x, y)
                    area.moveTo(x, geometry.height - geometry.padBottom)
                    area.lineTo(x, y)
                } else {
                    line.lineTo(x, y)
                    area.lineTo(x, y)
                }
            }
            area.lineTo(geometry.xs.last(), geometry.height - geometry.padBottom)
            area.close()

            drawPath(area, color = colors.chartFill)
            drawPath(
                path = line,
                color = colors.accent,
                style = Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )

            // Crosshair and dot.
            if (hovered != null) {
                val x = geometry.xs[hoverIndex]
                val y = geometry.ys[hoverIndex]

                drawLine(
                    color = colors.inkSecondary.copy(alpha = 0.7f),
                    start = Offset(x, geometry.padTop),
                    end = Offset(x, geometry.height - geometry.padBottom),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(3.dp.toPx(), 3.dp.toPx()),
                    ),
                )
                drawCircle(color = colors.surface, radius = 6.dp.toPx(), center = Offset(x, y))
                drawCircle(color = colors.accent, radius = 4.dp.toPx(), center = Offset(x, y))

                // Tooltip card, drawn last so it sits above the line.
                val dateLayout = textMeasurer.measure(tooltipDate, tooltipDateStyle)
                val rateLayout = textMeasurer.measure(tooltipRate, tooltipRateStyle)
                val padH = 9.dp.toPx()
                val padV = 7.dp.toPx()
                val gap = 1.dp.toPx()
                val width = max(dateLayout.size.width, rateLayout.size.width) + padH * 2
                val height = dateLayout.size.height + gap + rateLayout.size.height + padV * 2

                val left = (x - width / 2f).coerceIn(4.dp.toPx(), geometry.width - width - 4.dp.toPx())
                var top = y - height - 10.dp.toPx()
                if (top < 2.dp.toPx()) top = y + 12.dp.toPx()

                drawRoundRect(
                    color = colors.tooltipBackground,
                    topLeft = Offset(left, top),
                    size = Size(width, height),
                    cornerRadius = CornerRadius(7.dp.toPx()),
                )
                drawText(
                    textLayoutResult = dateLayout,
                    topLeft = Offset(left + padH, top + padV),
                )
                drawText(
                    textLayoutResult = rateLayout,
                    topLeft = Offset(left + padH, top + padV + dateLayout.size.height + gap),
                )
            }
        }
    }
}

private const val TICK_COUNT = 4

/** Vertical padding added to the value range so the line never touches the chart edges. */
private const val RANGE_PADDING_RATIO = 0.08

/** Fallback padding for a perfectly flat series, where the span is zero. */
private const val FLAT_RANGE_PADDING_RATIO = 0.01

private data class ChartGeometry(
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

private fun buildGeometry(
    points: List<RatePoint>,
    size: IntSize,
    density: androidx.compose.ui.unit.Density,
): ChartGeometry? {
    if (size.width <= 0 || size.height <= 0 || points.size < 2) return null

    val width = size.width.toFloat()
    val height = size.height.toFloat()
    val padLeft = with(density) { 44.dp.toPx() }
    val padRight = with(density) { 10.dp.toPx() }
    val padTop = with(density) { 12.dp.toPx() }
    val padBottom = with(density) { 22.dp.toPx() }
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

@Preview(name = "Rate Chart", heightDp = 260)
@Composable
private fun RateChartPreview() {
    val months = rememberMonthNames()
    val locale = rememberAppLocale()
    val points = listOf(
        RatePoint(LocalDate(2026, 10, 6), 0.9180),
        RatePoint(LocalDate(2026, 10, 10), 0.9215),
        RatePoint(LocalDate(2026, 10, 14), 0.9162),
        RatePoint(LocalDate(2026, 10, 18), 0.9240),
        RatePoint(LocalDate(2026, 10, 22), 0.9291),
        RatePoint(LocalDate(2026, 10, 26), 0.9255),
        RatePoint(LocalDate(2026, 10, 30), 0.9308),
        RatePoint(LocalDate(2026, 11, 3), 0.9344),
        RatePoint(LocalDate(2026, 11, 6), 0.9231),
    )

    PairwiseTheme {
        RateChart(
            points = points,
            pair = CurrencyPair("EUR", "CHF"),
            period = ChartPeriod.M1,
            locale = locale,
            months = months,
            helpText = "Interactive chart.",
            modifier = Modifier,
        )
    }
}
