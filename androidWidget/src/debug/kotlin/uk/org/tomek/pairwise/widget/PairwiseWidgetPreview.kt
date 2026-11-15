package uk.org.tomek.pairwise.widget

import androidx.compose.runtime.Composable
import androidx.glance.LocalContext
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.ui.format.AppLocale

private val PreviewPair = CurrencyPair(base = "EUR", quote = "CHF")
private val PreviewPair2 = CurrencyPair(base = "PLN", quote = "EUR")

private val PreviewSnapshot = PairSnapshot(
    base = PreviewPair.base,
    quote = PreviewPair.quote,
    rate = 0.9412,
    deltaPct = -0.32,
    date = LocalDate(2026, 11, 13),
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
        pair = PreviewPair,
        snapshot = PreviewSnapshot,
        locale = AppLocale.English,
        launchIntent = null,
    )
}

/**
 * The 1x1 cell, where the regular flag and rate sizes do not fit and the compact step is used.
 */
@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 60, heightDp = 100)
@Composable
private fun PairwiseWidgetContentCompactPreview() {
    PairwiseWidgetContent(
        context = LocalContext.current,
        pair = PreviewPair2,
        snapshot = PreviewSnapshot,
        locale = AppLocale.English,
        launchIntent = null,
    )
}

/**
 * A cell wide enough for the horizontal arrangement, with the flags beside the rate.
 */
@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 250, heightDp = 160)
@Composable
private fun PairwiseWidgetContentMediumPreview() {
    PairwiseWidgetContent(
        context = LocalContext.current,
        pair = PreviewPair,
        snapshot = PreviewSnapshot,
        locale = AppLocale.English,
        launchIntent = null,
    )
}

/**
 * The state before the first snapshot arrives, where the rate and delta fall back to a dash.
 */
@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 160, heightDp = 160)
@Composable
private fun PairwiseWidgetContentNoSnapshotPreview() {
    PairwiseWidgetContent(
        context = LocalContext.current,
        pair = PreviewPair,
        snapshot = null,
        locale = AppLocale.English,
        launchIntent = null,
    )
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 100, heightDp = 100)
@Composable
private fun CompactContentPreview() {
    CompactContent(
        pair = CurrencyPair(base = "EUR", quote = "CHF"),
        rate = "0.9412",
        delta = "-0.32%",
        rateFontSize = 14,
    )
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 160, heightDp = 160)
@Composable
private fun SmallContentPreview() {
    SmallContent(
        pair = CurrencyPair(base = "EUR", quote = "CHF"),
        rate = "0.9412",
        delta = "-0.32%",
        rateFontSize = 27,
        deltaFontSize = 13,
    )
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 250, heightDp = 160)
@Composable
private fun MediumContentPreview() {
    MediumContent(
        pair = CurrencyPair(base = "EUR", quote = "CHF"),
        rate = "0.9412",
        delta = "-0.32%",
        rateFontSize = 31,
        deltaFontSize = 13,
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
    RateText(rate = "0.9412", fontSize = 24)
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 120, heightDp = 40)
@Composable
private fun DeltaTextPreview() {
    DeltaText(delta = "-0.32%", fontSize = 13)
}
