package uk.org.tomek.pairwise.widget

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.preferencesOf
import androidx.glance.appwidget.testing.unit.runGlanceAppWidgetUnitTest
import androidx.glance.testing.unit.hasContentDescription
import androidx.glance.testing.unit.hasText
import androidx.test.core.app.ApplicationProvider
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.domain.model.RatePoint
import uk.org.tomek.pairwise.ui.format.AppLocale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PairwiseWidgetContentTest {

    private val pair = CurrencyPair(base = "GBP", quote = "CHF")
    private val snapshot = PairSnapshot(
        base = "GBP",
        quote = "CHF",
        rate = 1.2345,
        deltaPct = 0.25,
        date = LocalDate(2026, 11, 13),
        weekDeltaPct = 0.75,
        series = listOf(
            RatePoint(LocalDate(2026, 11, 6), 1.2250),
            RatePoint(LocalDate(2026, 11, 13), 1.2345),
        ),
    )

    @Test
    fun miniWidgetAlwaysShowsDailyChangeAndNoWeekOption() = runGlanceAppWidgetUnitTest {
        setContext(ApplicationProvider.getApplicationContext())
        setAppWidgetSize(DpSize(width = 80.dp, height = 80.dp))

        provideComposable {
            PairwiseWidgetContent(
                context = ApplicationProvider.getApplicationContext(),
                settings = WidgetSettings(
                    pair = pair,
                    showWeekChange = true,
                ),
                snapshot = snapshot,
                locale = AppLocale.English,
                launchIntent = null,
            )
        }

        onNode(hasText("1.2345")).assert(hasText("1.2345"))
        onNode(hasText("+0.25%")).assert(hasText("+0.25%"))
        onNode(hasText("+0.75%")).assertDoesNotExist()
        onNode(hasText("GBP/CHF")).assertDoesNotExist()
        onNode(hasText("7D")).assertDoesNotExist()
    }

    @Test
    fun narrowTallWidgetUsesMiniLayout() = runGlanceAppWidgetUnitTest {
        setContext(ApplicationProvider.getApplicationContext())
        setAppWidgetSize(DpSize(width = 80.dp, height = 160.dp))

        provideComposable {
            PairwiseWidgetContent(
                context = ApplicationProvider.getApplicationContext(),
                settings = WidgetSettings(
                    pair = pair,
                    showWeekChange = true,
                ),
                snapshot = snapshot,
                locale = AppLocale.English,
                launchIntent = null,
            )
        }

        onNode(hasText("1.2345")).assert(hasText("1.2345"))
        onNode(hasText("+0.25%")).assert(hasText("+0.25%"))
        onNode(hasText("+0.75%")).assertDoesNotExist()
        onNode(hasText("GBP/CHF")).assertDoesNotExist()
        onNode(hasText("7D")).assertDoesNotExist()
    }

    @Test
    fun legacyGlancePairKeyProvidesSettingsUntilNewKeyIsWritten() {
        val legacyOnly = preferencesOf(WIDGET_LEGACY_PAIR_KEY to "GBP/CHF")

        assertEquals(WidgetSettings(pair = pair), legacyOnly.settingsOrNull())

        val migrated = WidgetSettings(
            pair = CurrencyPair("EUR", "USD"),
            surface = WidgetSurface.Solid,
            showWeekChange = true,
        )
        val bothKeys = preferencesOf(
            WIDGET_LEGACY_PAIR_KEY to "GBP/CHF",
            WIDGET_SETTINGS_KEY to WidgetPreferences.encodeSettings(migrated),
        )

        assertEquals(migrated, bothKeys.settingsOrNull())
        assertNull(preferencesOf().settingsOrNull())
    }

    @Test
    fun regularWidgetShowsPreviousDayByDefault() = runGlanceAppWidgetUnitTest {
        setContext(ApplicationProvider.getApplicationContext())
        setAppWidgetSize(DpSize(width = 220.dp, height = 160.dp))

        provideComposable {
            PairwiseWidgetContent(
                context = ApplicationProvider.getApplicationContext(),
                settings = WidgetSettings(pair = pair),
                snapshot = snapshot,
                locale = AppLocale.English,
                launchIntent = null,
            )
        }

        onNode(hasText("1.2345")).assert(hasText("1.2345"))
        onNode(hasText("+0.25%")).assert(hasText("+0.25%"))
        onNode(hasText("1D")).assert(hasText("1D"))
        onNode(hasText("+0.75%")).assertDoesNotExist()
        onNode(hasText("7D")).assertDoesNotExist()
        onNode(hasText("GBP/CHF")).assert(hasText("GBP/CHF"))
    }

    @Test
    fun regularWidgetCanShowWeekChange() = runGlanceAppWidgetUnitTest {
        setContext(ApplicationProvider.getApplicationContext())
        setAppWidgetSize(DpSize(width = 250.dp, height = 160.dp))

        provideComposable {
            PairwiseWidgetContent(
                context = ApplicationProvider.getApplicationContext(),
                settings = WidgetSettings(
                    pair = pair,
                    showWeekChange = true,
                ),
                snapshot = snapshot,
                locale = AppLocale.English,
                launchIntent = null,
            )
        }

        onNode(hasText("+0.75%")).assert(hasText("+0.75%"))
        onNode(hasText("7D")).assert(hasText("7D"))
        onNode(hasText("GBP/CHF")).assert(hasText("GBP/CHF"))
        onNode(hasText("+0.25%")).assertDoesNotExist()
    }

    @Test
    fun regularShortWidgetStillUsesRegularLayout() = runGlanceAppWidgetUnitTest {
        setContext(ApplicationProvider.getApplicationContext())
        setAppWidgetSize(DpSize(width = 220.dp, height = 80.dp))

        provideComposable {
            PairwiseWidgetContent(
                context = ApplicationProvider.getApplicationContext(),
                settings = WidgetSettings(pair = pair),
                snapshot = snapshot,
                locale = AppLocale.English,
                launchIntent = null,
            )
        }

        onNode(hasText("1.2345")).assert(hasText("1.2345"))
        onNode(hasText("+0.25%")).assert(hasText("+0.25%"))
    }

    @Test
    fun narrowMiniWidgetCompactsTinyRatesWithoutClipping() = runGlanceAppWidgetUnitTest {
        val idrUsd = CurrencyPair(base = "IDR", quote = "USD")
        val extreme = snapshot.copy(base = "IDR", quote = "USD", rate = 0.000062)

        setContext(ApplicationProvider.getApplicationContext())
        setAppWidgetSize(DpSize(width = 40.dp, height = 40.dp))

        provideComposable {
            PairwiseWidgetContent(
                context = ApplicationProvider.getApplicationContext(),
                settings = WidgetSettings(pair = idrUsd),
                snapshot = extreme,
                locale = AppLocale.English,
                launchIntent = null,
            )
        }

        onNode(hasText("6.2e-5")).assert(hasText("6.2e-5"))
        onNode(hasText("0.000062")).assertDoesNotExist()
        onNode(hasContentDescription("0.000062")).assert(hasContentDescription("0.000062"))
    }

    @Test
    fun narrowRegularWidgetCompactsLargeRatesWithoutClipping() = runGlanceAppWidgetUnitTest {
        val extreme = snapshot.copy(base = "USD", quote = "IDR", rate = 12345678.9)

        setContext(ApplicationProvider.getApplicationContext())
        setAppWidgetSize(DpSize(width = 120.dp, height = 160.dp))

        provideComposable {
            PairwiseWidgetContent(
                context = ApplicationProvider.getApplicationContext(),
                settings = WidgetSettings(pair = CurrencyPair("USD", "IDR")),
                snapshot = extreme,
                locale = AppLocale.English,
                launchIntent = null,
            )
        }

        onNode(hasText("12345678.9")).assert(hasText("12345678.9"))
        onNode(hasText("12,345,678.9")).assertDoesNotExist()
        onNode(hasContentDescription("12,345,678.9")).assert(hasContentDescription("12,345,678.9"))
    }

    @Test
    fun miniContentShowsRateAndDelta() = runGlanceAppWidgetUnitTest {
        provideComposable {
            MiniContent(
                pair = pair,
                rate = "1.2345",
                delta = "+0.25%",
                deltaPct = 0.25,
                palette = testPalette(),
            )
        }

        onNode(hasText("1.2345")).assert(hasText("1.2345"))
        onNode(hasText("+0.25%")).assert(hasText("+0.25%"))
    }

    @Test
    fun regularContentShowsRateDeltaWindowAndCodes() = runGlanceAppWidgetUnitTest {
        provideComposable {
            RegularContent(
                pair = pair,
                rate = "1.2345",
                rateFontSize = 26f,
                delta = "−0.25%",
                deltaPct = -0.25,
                deltaLabel = "1D",
                palette = testPalette(),
                sparkline = null,
            )
        }

        onNode(hasText("1.2345")).assert(hasText("1.2345"))
        onNode(hasText("−0.25%")).assert(hasText("−0.25%"))
        onNode(hasText("1D")).assert(hasText("1D"))
        onNode(hasText("GBP/CHF")).assert(hasText("GBP/CHF"))
    }
}

private fun testPalette(): WidgetPalette = WidgetPalette(
    surface = androidx.compose.ui.graphics.Color.Black,
    line = androidx.compose.ui.graphics.Color.Gray,
    ink = androidx.compose.ui.graphics.Color.White,
    soft = androidx.compose.ui.graphics.Color.LightGray,
    up = androidx.compose.ui.graphics.Color.Green,
    down = androidx.compose.ui.graphics.Color.Red,
    sparkLine = androidx.compose.ui.graphics.Color.White,
    sparkFill = androidx.compose.ui.graphics.Color.Transparent,
)
