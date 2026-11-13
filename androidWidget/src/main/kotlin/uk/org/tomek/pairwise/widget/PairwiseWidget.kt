package uk.org.tomek.pairwise.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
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
import androidx.glance.currentState
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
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
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.ui.format.AppLocale
import uk.org.tomek.pairwise.ui.format.formatDelta
import uk.org.tomek.pairwise.ui.format.formatRate

private val WIDGET_BACKGROUND = ColorProvider(androidx.compose.ui.graphics.Color(0x5C000000))
private val WIDGET_TEXT = ColorProvider(androidx.compose.ui.graphics.Color.White)

/** Glance state key written by the worker and observed by the composition. */
internal val WIDGET_SNAPSHOT_KEY = stringPreferencesKey("widget_snapshot")

/**
 * Compose against the host's actual size so a 1x1 cell is not forced into a larger
 * pre-bundled bucket. The layout switches between compact, square, and wide arrangements.
 */
class PairwiseWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val pair = WidgetPreferences.load(context, appWidgetId)
        val snapshot = WidgetSnapshotCache.load(context, pair)
        // Read the app's locale outside the composition; the value is fixed for this render.
        val language = context.resources.configuration.locales[0].language
        val locale = AppLocale.of(language)
        // The widget module must not depend on the app module, so open the launcher activity
        // through the package manager instead of importing MainActivity.
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)

        provideContent {
            // The worker writes this state after a fetch. Reading it here lets an active
            // composition advance without waiting for the next provideGlance session.
            val liveSnapshot = currentState<Preferences>()[WIDGET_SNAPSHOT_KEY]
                ?.let { stored -> WidgetSnapshotCache.decode(pair, stored) }
            PairwiseWidgetContent(
                pair = pair,
                snapshot = liveSnapshot ?: snapshot,
                locale = locale,
                launchIntent = launchIntent,
            )
        }
    }

    override fun onCompositionError(
        context: Context,
        glanceId: GlanceId,
        appWidgetId: Int,
        throwable: Throwable,
    ) {
        // Composition must not leave the launcher with a blank cell.
        val fallback = RemoteViews(context.packageName, android.R.layout.simple_list_item_1).apply {
            setTextViewText(android.R.id.text1, context.getString(R.string.widget_fallback))
        }
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, fallback)
    }
}

@Composable
private fun PairwiseWidgetContent(
    pair: CurrencyPair,
    snapshot: PairSnapshot?,
    locale: AppLocale,
    launchIntent: Intent?,
) {
    val width = LocalSize.current.width
    val isMedium = width >= 200.dp
    // A 1x1 cell is roughly 80dp wide on a phone grid. It needs its own compact step:
    // the regular 30dp flags and 24sp rate do not fit there.
    val isCompact = width < 120.dp
    val rate = snapshot?.rate?.let { formatRate(it, locale) } ?: "—"
    val delta = snapshot?.deltaPct?.let { formatDelta(it, locale) } ?: "—"
    val rateFontSize = when {
        isMedium -> 31
        isCompact -> 14
        width < 160.dp -> 24
        else -> 27
    }
    val deltaFontSize = if (isCompact) 9 else 13
    // The compact cell has room for about seven monospace characters at 14sp.
    val compactRateFontSize = when {
        rate.length >= 10 -> 10
        rate.length >= 9 -> 11
        rate.length >= 8 -> 12
        else -> 14
    }
    val outerPadding = if (isCompact) 3.dp else 6.dp
    val horizontalPadding = if (isCompact) 4.dp else 10.dp
    val verticalPadding = if (isCompact) 3.dp else 8.dp
    val cornerRadius = if (isCompact) 12.dp else 20.dp

    val cardModifier = GlanceModifier
        .fillMaxSize()
        .padding(outerPadding)
        .background(WIDGET_BACKGROUND)
        .cornerRadius(cornerRadius)
    val clickableModifier = launchIntent?.let {
        cardModifier.clickable(actionStartActivity(it))
    } ?: cardModifier

    Box(
        modifier = clickableModifier.padding(
            horizontal = horizontalPadding,
            vertical = verticalPadding,
        ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            when {
                isMedium -> MediumContent(
                    pair = pair,
                    rate = rate,
                    delta = delta,
                    rateFontSize = rateFontSize,
                    deltaFontSize = deltaFontSize,
                )

                isCompact -> CompactContent(
                    pair = pair,
                    rate = rate,
                    delta = delta,
                    rateFontSize = compactRateFontSize,
                )
                else -> SmallContent(
                    pair = pair,
                    rate = rate,
                    delta = delta,
                    rateFontSize = rateFontSize,
                    deltaFontSize = deltaFontSize,
                )
            }
        }
    }
}

@Composable
private fun CompactContent(
    pair: CurrencyPair,
    rate: String,
    delta: String,
    rateFontSize: Int,
) {
    FlagRow(
        pair = pair,
        flagWidth = 24.dp,
        flagHeight = 16.dp,
        gap = 4.dp,
    )
    Spacer(GlanceModifier.height(4.dp))
    RateText(rate = rate, fontSize = rateFontSize)
    Spacer(GlanceModifier.height(1.dp))
    DeltaText(delta = delta, fontSize = 9)
}

@Composable
private fun SmallContent(
    pair: CurrencyPair,
    rate: String,
    delta: String,
    rateFontSize: Int,
    deltaFontSize: Int,
) {
    FlagRow(pair)
    Spacer(GlanceModifier.height(7.dp))
    RateText(rate = rate, fontSize = rateFontSize)
    Spacer(GlanceModifier.height(1.dp))
    DeltaText(delta = delta, fontSize = deltaFontSize)
}

@Composable
private fun MediumContent(
    pair: CurrencyPair,
    rate: String,
    delta: String,
    rateFontSize: Int,
    deltaFontSize: Int,
) {
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlagRow(pair)
        Spacer(GlanceModifier.width(14.dp))
        Column(
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.Start,
        ) {
            RateText(rate = rate, fontSize = rateFontSize)
            Spacer(GlanceModifier.height(1.dp))
            DeltaText(delta = delta, fontSize = deltaFontSize)
        }
    }
}

@Composable
private fun FlagRow(
    pair: CurrencyPair,
    flagWidth: Dp = 30.dp,
    flagHeight: Dp = 20.dp,
    gap: Dp = 6.dp,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Flag(code = pair.base, width = flagWidth, height = flagHeight)
        Spacer(GlanceModifier.width(gap))
        Flag(code = pair.quote, width = flagWidth, height = flagHeight)
    }
}

@Composable
private fun Flag(code: String, width: Dp, height: Dp) {
    Image(
        provider = ImageProvider(WidgetFlags.resourceFor(code)),
        contentDescription = code,
        contentScale = ContentScale.Fit,
        modifier = GlanceModifier.width(width).height(height).cornerRadius(3.dp),
    )
}

@Composable
private fun RateText(rate: String, fontSize: Int) {
    Text(
        text = rate,
        style = TextStyle(
            color = WIDGET_TEXT,
            fontSize = fontSize.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        ),
        maxLines = 1,
    )
}

@Composable
private fun DeltaText(delta: String, fontSize: Int) {
    Text(
        text = delta,
        style = TextStyle(
            color = WIDGET_TEXT,
            fontSize = fontSize.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        ),
        maxLines = 1,
    )
}
