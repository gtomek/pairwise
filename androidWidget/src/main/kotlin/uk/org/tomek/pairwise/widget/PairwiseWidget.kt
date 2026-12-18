package uk.org.tomek.pairwise.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.domain.model.RatePoint
import uk.org.tomek.pairwise.ui.format.AppLocale
import uk.org.tomek.pairwise.ui.format.formatDelta
import uk.org.tomek.pairwise.ui.format.formatRate

/** Glance state written by the worker/configuration and observed by the composition. */
internal val WIDGET_SETTINGS_KEY = stringPreferencesKey("widget_settings")
internal val WIDGET_SNAPSHOT_KEY = stringPreferencesKey("widget_snapshot")

/** Pair-only state written before full widget settings existed; read as a fallback. */
internal val WIDGET_LEGACY_PAIR_KEY = stringPreferencesKey("widget_pair")

/**
 * Settings from Glance state, falling back to the legacy pair-only key so a session started
 * before the upgrade keeps its pair until the worker writes the new key.
 */
internal fun Preferences.settingsOrNull(): WidgetSettings? =
    this[WIDGET_SETTINGS_KEY]?.let(WidgetPreferences::parseSettings)
        ?: this[WIDGET_LEGACY_PAIR_KEY]?.let(WidgetPreferences::parseSettings)

/** Approximate top text block height in dp: flags/codes row, spacers, and a rate line. */
private const val REGULAR_TOP_BLOCK_BASE_DP = 34f
private const val RATE_LINE_HEIGHT_FACTOR = 1.25f
private const val REGULAR_HORIZONTAL_CHROME_DP = 22f
private const val REGULAR_VERTICAL_CHROME_DP = 22f
private const val SPARKLINE_TOP_GAP_DP = 4f
private const val MIN_SPARKLINE_WIDTH_DP = 24f
private const val MIN_SPARKLINE_HEIGHT_DP = 16f

internal class WidgetSparklineCache {
    private data class Key(
        val points: List<RatePoint>,
        val widthDp: Float,
        val heightDp: Float,
        val density: Float,
        val palette: WidgetPalette,
    )

    private var key: Key? = null
    private var bitmap: Bitmap? = null

    fun bitmap(
        points: List<RatePoint>,
        widthDp: Float,
        heightDp: Float,
        density: Float,
        palette: WidgetPalette,
    ): Bitmap? {
        val nextKey = Key(points, widthDp, heightDp, density, palette)
        if (nextKey != key) {
            key = nextKey
            bitmap = WidgetSparkline.render(points, widthDp, heightDp, density, palette)
        }
        return bitmap
    }
}

/**
 * Compose against the host's actual size so a 1x1 cell is not forced into a larger
 * pre-bundled bucket. Small cells use the mini layout; everything else uses the regular
 * layout with the optional seven-day sparkline.
 */
class PairwiseWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val initialSettings = WidgetPreferences.loadSettings(context, appWidgetId)
        val initialSnapshot = WidgetSnapshotCache.load(context, initialSettings.pair)
        // Read the app's locale outside the composition; the value is fixed for this render.
        val language = context.resources.configuration.locales[0].language
        val locale = AppLocale.of(language)
        val sparklineCache = WidgetSparklineCache()

        provideContent {
            // Settings and snapshot are both state so an active session follows a
            // reconfiguration even though Glance does not restart provideGlance.
            val state = currentState<Preferences>()
            val settings = state.settingsOrNull() ?: initialSettings
            val liveSnapshot = state[WIDGET_SNAPSHOT_KEY]
                ?.let { stored -> WidgetSnapshotCache.decode(settings.pair, stored) }
                ?: if (settings.pair == initialSettings.pair) {
                    initialSnapshot
                } else {
                    WidgetSnapshotCache.load(context, settings.pair)
                }
            // The widget module must not depend on the app module, so open the launcher activity
            // through the package manager instead of importing MainActivity.
            val launchIntent = WidgetDeepLink.launchIntent(context, settings.pair)
            PairwiseWidgetContent(
                context = context,
                settings = settings,
                snapshot = liveSnapshot,
                locale = locale,
                launchIntent = launchIntent,
                sparklineCache = sparklineCache,
            )
        }
    }

    override fun onCompositionError(context: Context, glanceId: GlanceId, appWidgetId: Int, throwable: Throwable) {
        // Composition must not leave the launcher with a blank cell.
        val fallback = RemoteViews(context.packageName, android.R.layout.simple_list_item_1).apply {
            setTextViewText(android.R.id.text1, context.getString(R.string.widget_fallback))
        }
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, fallback)
    }
}

@Composable
internal fun PairwiseWidgetContent(
    context: Context,
    settings: WidgetSettings,
    snapshot: PairSnapshot?,
    locale: AppLocale,
    launchIntent: Intent?,
    sparklineCache: WidgetSparklineCache = WidgetSparklineCache(),
) {
    val size = LocalSize.current
    val width = size.width
    val height = size.height
    // The mini layout is selected by width alone: a narrow cell (including a tall 1×2
    // placement) cannot fit the regular header and rate, while a short but wide cell can.
    val isMini = width < 120.dp
    val palette = settings.palette(context)
    val pair = settings.pair
    val rate = snapshot?.rate?.let { formatRate(it, locale) } ?: "—"
    val useWeekChange = !isMini && settings.showWeekChange
    val deltaPct = if (useWeekChange) snapshot?.weekDeltaPct else snapshot?.deltaPct
    val delta = formatDelta(deltaPct, locale)
    val compactRate = if (snapshot != null) {
        formatWidgetRate(
            value = snapshot.rate,
            locale = locale,
            maxChars = widgetRateMaxChars(width.value, isMini),
        )
    } else {
        rate
    }
    val cornerRadius = if (isMini) 12.dp else 18.dp
    val outerPadding = if (isMini) 1.dp else 2.dp
    val horizontalPadding = if (isMini) 2.dp else 8.dp
    val verticalPadding = if (isMini) 2.dp else 8.dp
    val deltaLabel = when {
        useWeekChange -> context.getString(R.string.widget_window_week)
        else -> context.getString(R.string.widget_window_day)
    }
    val accessibilityLabel = context.getString(
        if (useWeekChange) R.string.widget_a11y_week else R.string.widget_a11y,
        pair.base,
        rate,
        pair.quote,
        delta,
    )

    val cardModifier = GlanceModifier
        .fillMaxSize()
        .padding(outerPadding)
        .background(ColorProvider(palette.line))
        .cornerRadius(cornerRadius)
        .semantics { contentDescription = accessibilityLabel }
    val clickableModifier = launchIntent?.let {
        cardModifier.clickable(actionStartActivity(it))
    } ?: cardModifier

    Box(modifier = clickableModifier) {
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .padding(1.dp)
                .background(ColorProvider(palette.surface))
                .cornerRadius(cornerRadius - 1.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (isMini) {
                MiniContent(
                    pair = pair,
                    rate = compactRate,
                    delta = delta,
                    deltaPct = deltaPct,
                    palette = palette,
                    flagWidth = miniFlagWidthDp(width.value).dp,
                    flagHeight = miniFlagHeightDp(width.value).dp,
                    rateFontSize = miniRateFontSize(width.value, compactRate.length),
                    deltaFontSize = miniDeltaFontSize(width.value, delta.length),
                    horizontalPadding = horizontalPadding,
                    verticalPadding = verticalPadding,
                )
            } else {
                val rateFontSize = regularRateFontSize(width.value, compactRate.length)
                val sparkline = if (height >= 110.dp) {
                    val chartWidthDp = (width.value - REGULAR_HORIZONTAL_CHROME_DP)
                        .coerceAtLeast(MIN_SPARKLINE_WIDTH_DP)
                    val chartHeightDp = (
                        height.value -
                            REGULAR_VERTICAL_CHROME_DP -
                            SPARKLINE_TOP_GAP_DP -
                            REGULAR_TOP_BLOCK_BASE_DP -
                            rateFontSize * RATE_LINE_HEIGHT_FACTOR
                        ).coerceAtLeast(MIN_SPARKLINE_HEIGHT_DP)
                    sparklineCache.bitmap(
                        points = snapshot?.series.orEmpty(),
                        widthDp = chartWidthDp,
                        heightDp = chartHeightDp,
                        density = context.resources.displayMetrics.density,
                        palette = palette,
                    )
                } else {
                    null
                }
                RegularContent(
                    pair = pair,
                    rate = compactRate,
                    rateFontSize = rateFontSize,
                    delta = delta,
                    deltaPct = deltaPct,
                    deltaLabel = deltaLabel,
                    palette = palette,
                    sparkline = sparkline,
                    horizontalPadding = horizontalPadding,
                    verticalPadding = verticalPadding,
                )
            }
        }
    }
}

@Composable
internal fun MiniContent(
    pair: CurrencyPair,
    rate: String,
    delta: String,
    deltaPct: Double?,
    palette: WidgetPalette,
    flagWidth: Dp = 21.dp,
    flagHeight: Dp = 16.dp,
    rateFontSize: Float = 16f,
    deltaFontSize: Float = 11f,
    horizontalPadding: Dp = 2.dp,
    verticalPadding: Dp = 2.dp,
) {
    Column(
        modifier = GlanceModifier.padding(horizontal = horizontalPadding, vertical = verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlagRow(pair = pair, flagWidth = flagWidth, flagHeight = flagHeight, gap = 4.dp, flagRadius = 4.dp)
        Spacer(GlanceModifier.height(5.dp))
        RateText(rate = rate, fontSize = rateFontSize, color = ColorProvider(palette.ink))
        Spacer(GlanceModifier.height(2.dp))
        DeltaText(delta = delta, deltaPct = deltaPct, fontSize = deltaFontSize, palette = palette)
    }
}

@Composable
internal fun RegularContent(
    pair: CurrencyPair,
    rate: String,
    rateFontSize: Float,
    delta: String,
    deltaPct: Double?,
    deltaLabel: String,
    palette: WidgetPalette,
    sparkline: Bitmap?,
    horizontalPadding: Dp = 8.dp,
    verticalPadding: Dp = 8.dp,
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        verticalAlignment = Alignment.Top,
    ) {
        Column(verticalAlignment = Alignment.Top) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalAlignment = Alignment.Top,
                ) {
                    FlagRow(pair = pair)
                    Spacer(GlanceModifier.height(4.dp))
                    Text(
                        text = "${pair.base}/${pair.quote}",
                        style = TextStyle(
                            color = ColorProvider(palette.soft),
                            fontSize = 8.5f.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Start,
                        ),
                        maxLines = 1,
                    )
                }
                Spacer(GlanceModifier.defaultWeight())
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalAlignment = Alignment.Top,
                ) {
                    DeltaText(delta = delta, deltaPct = deltaPct, fontSize = 10.5f, palette = palette)
                    Spacer(GlanceModifier.height(1.dp))
                    Text(
                        text = deltaLabel,
                        style = TextStyle(
                            color = ColorProvider(palette.soft),
                            fontSize = 8.5f.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.End,
                        ),
                        maxLines = 1,
                    )
                }
            }
            Spacer(GlanceModifier.height(3.dp))
            RateText(
                rate = rate,
                fontSize = rateFontSize,
                color = ColorProvider(palette.ink),
                textAlign = TextAlign.Start,
            )
        }
        if (sparkline != null) {
            Spacer(GlanceModifier.height(4.dp))
            Image(
                provider = ImageProvider(sparkline),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
            )
        } else {
            Spacer(GlanceModifier.defaultWeight())
        }
    }
}

@Composable
internal fun FlagRow(
    pair: CurrencyPair,
    flagWidth: Dp = 21.dp,
    flagHeight: Dp = 16.dp,
    gap: Dp = 4.dp,
    flagRadius: Dp = 4.dp,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Flag(code = pair.base, width = flagWidth, height = flagHeight, radius = flagRadius)
        Spacer(GlanceModifier.width(gap))
        Flag(code = pair.quote, width = flagWidth, height = flagHeight, radius = flagRadius)
    }
}

@Composable
internal fun Flag(code: String, width: Dp, height: Dp, radius: Dp = 4.dp) {
    Image(
        provider = ImageProvider(WidgetFlags.resourceFor(code)),
        // The root card carries one complete description for accessibility.
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = GlanceModifier.width(width).height(height).cornerRadius(radius),
    )
}

@Composable
internal fun RateText(rate: String, fontSize: Float, color: ColorProvider, textAlign: TextAlign = TextAlign.Center) {
    Text(
        text = rate,
        style = TextStyle(
            color = color,
            fontSize = fontSize.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            textAlign = textAlign,
        ),
        maxLines = 1,
    )
}

@Composable
internal fun DeltaText(delta: String, deltaPct: Double?, fontSize: Float, palette: WidgetPalette) {
    val color = when {
        deltaPct == null -> palette.soft
        deltaPct > 0.0005 -> palette.up
        deltaPct < -0.0005 -> palette.down
        else -> palette.soft
    }
    Text(
        text = delta,
        style = TextStyle(
            color = ColorProvider(color),
            fontSize = fontSize.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        ),
        maxLines = 1,
    )
}
