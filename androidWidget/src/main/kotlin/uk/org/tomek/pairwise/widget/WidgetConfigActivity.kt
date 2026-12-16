package uk.org.tomek.pairwise.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme

/** Roughly the smallest 2×2 cell; anything smaller uses the mini widget layout. */
internal const val LARGE_WIDGET_DP = 120

/**
 * Launcher-hosted configuration for one widget instance.
 *
 * The activity must always return a result containing the original widget id; if the user backs
 * out the launcher uses the cancelled result to remove the half-added widget.
 */
class WidgetConfigActivity : ComponentActivity() {

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appWidgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        // Cancel first, then overwrite with OK only after the selection is saved.
        setResult(Activity.RESULT_CANCELED, resultIntent())

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val initialSettings = WidgetPreferences.loadSettings(this, appWidgetId)
        val allowWeekChange = isLargeWidget(appWidgetId)

        setContent {
            PairwiseTheme {
                WidgetConfigScreen(
                    initialSettings = initialSettings,
                    currencies = uk.org.tomek.pairwise.domain.model.WidgetCurrencies.all,
                    allowWeekChange = allowWeekChange,
                    onCancel = { finish() },
                    onSave = ::saveSettings,
                )
            }
        }
    }

    /**
     * A widget configured narrow (the mini layout) must not offer the seven-day option.
     * Launchers that report the cell size in the configuration options let us hide it; when
     * no size is reported we keep the option available because the widget can still be
     * resized to a wider cell.
     *
     * The width bound depends on orientation: in portrait the widget width is the lower
     * width bound, in landscape it is the upper one. AppWidgetManager reports dimensions
     * in dp, not pixels.
     */
    private fun isLargeWidget(appWidgetId: Int): Boolean {
        val options = intent?.getBundleExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS)
            ?: AppWidgetManager.getInstance(this).getAppWidgetOptions(appWidgetId)
            ?: return true
        return allowsWeekChangeForOptions(
            portrait = resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT,
            minWidthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0),
            maxWidthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0),
        )
    }

    /**
     * Saving is intentionally synchronous. The widget module updates Glance state and the
     * widget itself in a process-scoped coroutine, while WorkManager owns the network refresh.
     */
    private fun saveSettings(settings: WidgetSettings) {
        WidgetPreferences.save(this, appWidgetId, settings)
        WidgetRefreshScheduler.onWidgetConfigured(this, appWidgetId, settings)

        setResult(Activity.RESULT_OK, resultIntent())
        finish()
    }

    private fun resultIntent(): Intent = Intent().putExtra(
        AppWidgetManager.EXTRA_APPWIDGET_ID,
        appWidgetId,
    )
}

/**
 * The mini layout is selected by width alone (see `PairwiseWidgetContent`), so the
 * seven-day option is offered exactly when the widget is wide enough for the regular
 * layout. A missing width (0) keeps the option available because the widget is resizable.
 */
internal fun allowsWeekChange(widthDp: Int): Boolean {
    if (widthDp <= 0) return true
    return widthDp >= LARGE_WIDGET_DP
}

/** Picks the width bound that describes the widget in the current orientation. */
internal fun allowsWeekChangeForOptions(portrait: Boolean, minWidthDp: Int, maxWidthDp: Int): Boolean {
    val widthDp = if (portrait) minWidthDp else maxWidthDp
    return allowsWeekChange(widthDp)
}
