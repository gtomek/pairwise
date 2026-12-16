package uk.org.tomek.pairwise.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.LocalContext
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.preview.Preview
import androidx.glance.unit.ColorProvider
import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.domain.model.RatePoint
import uk.org.tomek.pairwise.ui.format.AppLocale

private val PreviewPair = CurrencyPair(base = "EUR", quote = "CHF")
private val PreviewPair2 = CurrencyPair(base = "PLN", quote = "EUR")

private val PreviewSeries = listOf(
    RatePoint(LocalDate(2026, 11, 6), 0.9450),
    RatePoint(LocalDate(2026, 11, 9), 0.9435),
    RatePoint(LocalDate(2026, 11, 10), 0.9480),
    RatePoint(LocalDate(2026, 11, 12), 0.9440),
    RatePoint(LocalDate(2026, 11, 13), 0.9412),
)

private val PreviewSnapshot = PairSnapshot(
    base = PreviewPair.base,
    quote = PreviewPair.quote,
    rate = 0.9412,
    deltaPct = -0.32,
    date = LocalDate(2026, 11, 13),
    weekDeltaPct = -0.40,
    series = PreviewSeries,
)

private val PreviewSnapshotPair2 = PreviewSnapshot.copy(
    base = PreviewPair2.base,
    quote = PreviewPair2.quote,
    rate = 4.31,
)

/**
 * Renders the widget against fixed sample data at the size of a single home-screen cell, so the
 * layout can be inspected without running the widget host.
 *
 * Tap handling is left out: the preview has no launcher activity to open.
 */
@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 160, heightDp = 160)
@Composable
private fun PairwiseWidgetContentPreview() {
    PairwiseWidgetContent(
        context = LocalContext.current,
        settings = WidgetSettings(pair = PreviewPair),
        snapshot = PreviewSnapshot,
        locale = AppLocale.English,
        launchIntent = null,
    )
}

/** The 1x1 cell, where the regular flag and rate sizes do not fit. */
@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 80, heightDp = 80)
@Composable
private fun PairwiseWidgetContentMiniPreview() {
    PairwiseWidgetContent(
        context = LocalContext.current,
        settings = WidgetSettings(pair = PreviewPair2),
        snapshot = PreviewSnapshotPair2,
        locale = AppLocale.English,
        launchIntent = null,
    )
}

/** The narrowest 1x1 launcher cell, where the mini sizes adapt to the width. */
@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 57, heightDp = 102)
@Composable
private fun PairwiseWidgetContentNarrowMiniPreview() {
    PairwiseWidgetContent(
        context = LocalContext.current,
        settings = WidgetSettings(pair = PreviewPair2),
        snapshot = PreviewSnapshotPair2,
        locale = AppLocale.English,
        launchIntent = null,
    )
}

/** The regular layout shows pair codes and the seven-day change option. */
@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 250, heightDp = 160)
@Composable
private fun PairwiseWidgetContentWeekPreview() {
    PairwiseWidgetContent(
        context = LocalContext.current,
        settings = WidgetSettings(
            pair = PreviewPair,
            surface = WidgetSurface.Solid,
            theme = WidgetTheme.Light,
            showWeekChange = true,
        ),
        snapshot = PreviewSnapshot,
        locale = AppLocale.English,
        launchIntent = null,
    )
}

/** The state before the first snapshot arrives, where the rate and delta fall back to a dash. */
@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 160, heightDp = 160)
@Composable
private fun PairwiseWidgetContentNoSnapshotPreview() {
    PairwiseWidgetContent(
        context = LocalContext.current,
        settings = WidgetSettings(pair = PreviewPair),
        snapshot = null,
        locale = AppLocale.English,
        launchIntent = null,
    )
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 100, heightDp = 100)
@Composable
private fun MiniContentPreview() {
    val palette = WidgetSettings().palette(LocalContext.current)
    MiniContent(
        pair = CurrencyPair(base = "EUR", quote = "CHF"),
        rate = "0.9412",
        delta = "-0.32%",
        deltaPct = -0.32,
        palette = palette,
    )
}


@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 160, heightDp = 160)
@Composable
private fun RegularContentPreview() {
    val context = LocalContext.current
    val palette = WidgetSettings().palette(context)
    RegularContent(
        pair = CurrencyPair(base = "EUR", quote = "CHF"),
        rate = "0.9412",
        rateFontSize = 26f,
        delta = "-0.32%",
        deltaPct = -0.32,
        deltaLabel = "1D",
        palette = palette,
        sparkline = WidgetSparkline.render(
            points = PreviewSeries,
            widthDp = 144f,
            heightDp = 72f,
            density = context.resources.displayMetrics.density,
            palette = palette,
        ),
    )
}

/** A tall regular widget stretches the sparkline through the available middle space. */
@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 250, heightDp = 240)
@Composable
private fun PairwiseWidgetContentTallPreview() {
    PairwiseWidgetContent(
        context = LocalContext.current,
        settings = WidgetSettings(pair = PreviewPair),
        snapshot = PreviewSnapshot,
        locale = AppLocale.English,
        launchIntent = null,
    )
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 60, heightDp = 40)
@Composable
private fun FlagRowPreview() {
    FlagRow(pair = CurrencyPair(base = "USD", quote = "EUR"))
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 40, heightDp = 30)
@Composable
private fun FlagPreview() {
    Flag(code = "EUR", width = 30.dp, height = 20.dp)
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 120, heightDp = 40)
@Composable
private fun RateTextPreview() {
    RateText(rate = "0.9412", fontSize = 24f, color = ColorProvider(PreviewSnapshot.let { androidx.compose.ui.graphics.Color.Black }))
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 120, heightDp = 40)
@Composable
private fun DeltaTextPreview() {
    val palette = WidgetSettings().palette(LocalContext.current)
    DeltaText(delta = "-0.32%", deltaPct = -0.32, fontSize = 13f, palette = palette)
}
