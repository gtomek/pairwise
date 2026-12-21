package uk.org.tomek.pairwise.ui.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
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
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.RatePoint
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.resources.Res
import uk.org.tomek.pairwise.resources.chart_action_next
import uk.org.tomek.pairwise.resources.chart_action_previous
import uk.org.tomek.pairwise.resources.chart_point_a11y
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
    summaryText: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPairwiseColors.current
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val focusRequester = remember { FocusRequester() }

    var hoverIndex by remember(points) { mutableIntStateOf(-1) }
    var focused by remember { mutableStateOf(false) }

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
    val selectedPointDescription = hovered?.let {
        stringResource(
            Res.string.chart_point_a11y,
            formatDateLong(it.date, months, locale),
            tooltipRate,
        )
    }
    val previousActionLabel = stringResource(Res.string.chart_action_previous)
    val nextActionLabel = stringResource(Res.string.chart_action_next)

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

    val tickLabels = remember(points, locale) {
        val range = chartValueRange(points) ?: return@remember emptyList()
        List(TICK_COUNT) { tick ->
            formatAxisValue(range.min + range.tickStep * tick, range.tickStep, locale)
        }
    }
    val firstDateLabel = points.firstOrNull()
        ?.let { formatAxisDate(it.date, period.months, months, locale) }
        ?: ""
    val lastDateLabel = points.lastOrNull()
        ?.let { formatAxisDate(it.date, period.months, months, locale) }
        ?: ""

    val tickLayouts = remember(tickLabels, axisStyle, textMeasurer) {
        tickLabels.map { textMeasurer.measure(it, axisStyle) }
    }
    val firstDateLayout = remember(firstDateLabel, axisStyle, textMeasurer) {
        textMeasurer.measure(firstDateLabel, axisStyle)
    }
    val lastDateLayout = remember(lastDateLabel, axisStyle, textMeasurer) {
        textMeasurer.measure(lastDateLabel, axisStyle)
    }

    val maxTickWidth = tickLayouts.maxOfOrNull { it.size.width.toFloat() } ?: 0f
    val maxTickHeight = tickLayouts.maxOfOrNull { it.size.height.toFloat() } ?: 0f
    val maxDateHeight = max(firstDateLayout.size.height, lastDateLayout.size.height).toFloat()
    val insets = calculateChartInsets(
        maxTickLabelWidth = maxTickWidth,
        maxTickLabelHeight = maxTickHeight,
        maxDateLabelHeight = maxDateHeight,
        density = density.density,
    )
    val chartHeight = with(density) {
        (MIN_PLOT_HEIGHT_DP * density.density + insets.top + insets.bottom).toDp()
    }

    Box(
        modifier = modifier
            .height(chartHeight)
            .then(
                if (focused) {
                    Modifier.border(2.dp, colors.accent, RoundedCornerShape(12.dp))
                } else {
                    Modifier
                },
            )
            .semantics {
                contentDescription = summaryText
                stateDescription = selectedPointDescription ?: helpText
                liveRegion = LiveRegionMode.Polite
                if (points.size >= 2) {
                    customActions = listOf(
                        CustomAccessibilityAction(previousActionLabel) {
                            hoverIndex = previousPointIndex(hoverIndex, points.lastIndex)
                            true
                        },
                        CustomAccessibilityAction(nextActionLabel) {
                            hoverIndex = nextPointIndex(hoverIndex, points.lastIndex)
                            true
                        },
                    )
                }
            }
            .focusRequester(focusRequester)
            .onFocusChanged { focused = it.isFocused }
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown || points.size < 2) {
                    return@onKeyEvent false
                }
                when (event.key) {
                    Key.DirectionLeft -> {
                        hoverIndex = previousPointIndex(hoverIndex, points.lastIndex)
                        true
                    }

                    Key.DirectionRight -> {
                        hoverIndex = nextPointIndex(hoverIndex, points.lastIndex)
                        true
                    }

                    else -> false
                }
            }
            .focusable()
            .pointerInput(points, insets) {
                detectTapGestures { offset ->
                    val geometry = buildChartGeometry(
                        points = points,
                        width = size.width.toFloat(),
                        height = size.height.toFloat(),
                        density = density.density,
                        padLeft = insets.left,
                        padTop = insets.top,
                        padBottom = insets.bottom,
                    ) ?: return@detectTapGestures
                    focusRequester.requestFocus()
                    hoverIndex = geometry.indexAt(offset.x)
                }
            }
            .pointerInput(points, insets) {
                detectDragGestures(
                    onDragStart = { offset ->
                        buildChartGeometry(
                            points = points,
                            width = size.width.toFloat(),
                            height = size.height.toFloat(),
                            density = density.density,
                            padLeft = insets.left,
                            padTop = insets.top,
                            padBottom = insets.bottom,
                        )?.let { hoverIndex = it.indexAt(offset.x) }
                    },
                    onDrag = { change, _ ->
                        buildChartGeometry(
                            points = points,
                            width = size.width.toFloat(),
                            height = size.height.toFloat(),
                            density = density.density,
                            padLeft = insets.left,
                            padTop = insets.top,
                            padBottom = insets.bottom,
                        )?.let {
                            change.consume()
                            hoverIndex = it.indexAt(change.position.x)
                        }
                    },
                )
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val geometry = buildChartGeometry(
                points = points,
                width = size.width.roundToInt().toFloat(),
                height = size.height.roundToInt().toFloat(),
                density = density.density,
                padLeft = insets.left,
                padTop = insets.top,
                padBottom = insets.bottom,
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

                val measured = tickLayouts[tick]
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(
                        x = geometry.padLeft - TICK_LABEL_GAP_DP.dp.toPx() - measured.size.width,
                        y = y - measured.size.height / 2f,
                    ),
                )
            }

            // Date labels: first and last observation only.
            drawText(
                textLayoutResult = firstDateLayout,
                topLeft = Offset(
                    x = geometry.padLeft,
                    y = geometry.height - DATE_LABEL_BOTTOM_GAP_DP.dp.toPx() - firstDateLayout.size.height,
                ),
            )
            drawText(
                textLayoutResult = lastDateLayout,
                topLeft = Offset(
                    x = innerRight - lastDateLayout.size.width,
                    y = geometry.height - DATE_LABEL_BOTTOM_GAP_DP.dp.toPx() - lastDateLayout.size.height,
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
                val padH = 9.dp.toPx()
                val padV = 7.dp.toPx()
                val gap = 1.dp.toPx()
                val horizontalMargin = 4.dp.toPx()
                val maxTextWidth = tooltipContentMaxWidth(
                    chartWidth = geometry.width,
                    horizontalMargin = horizontalMargin,
                    horizontalPadding = padH,
                )
                val textConstraints = Constraints(maxWidth = maxTextWidth.roundToInt().coerceAtLeast(1))
                val dateLayout = textMeasurer.measure(
                    text = tooltipDate,
                    style = tooltipDateStyle,
                    constraints = textConstraints,
                )
                val rateLayout = textMeasurer.measure(
                    text = tooltipRate,
                    style = tooltipRateStyle,
                    constraints = textConstraints,
                )
                val width = minOf(
                    max(dateLayout.size.width, rateLayout.size.width) + padH * 2,
                    geometry.width - horizontalMargin * 2,
                ).coerceAtLeast(padH * 2 + 1f)
                val height = dateLayout.size.height + gap + rateLayout.size.height + padV * 2

                val maxLeft = max(horizontalMargin, geometry.width - width - horizontalMargin)
                val left = (x - width / 2f).coerceIn(horizontalMargin, maxLeft)

                val verticalMargin = 2.dp.toPx()
                val preferredAbove = y - height - 10.dp.toPx()
                val preferredBelow = y + 12.dp.toPx()
                val top = when {
                    preferredAbove >= verticalMargin -> preferredAbove
                    preferredBelow + height <= geometry.height - verticalMargin -> preferredBelow
                    else -> max(verticalMargin, geometry.height - height - verticalMargin)
                }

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

private fun previousPointIndex(current: Int, lastIndex: Int): Int = when {
    current < 0 -> lastIndex
    current == 0 -> 0
    else -> current - 1
}

private fun nextPointIndex(current: Int, lastIndex: Int): Int = when {
    current < 0 -> 0
    current >= lastIndex -> lastIndex
    else -> current + 1
}

@Preview(name = "Rate Chart", heightDp = 260)
@PreviewFontScale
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
            summaryText = "Rate chart for EUR/CHF, past month.",
            modifier = Modifier,
        )
    }
}
