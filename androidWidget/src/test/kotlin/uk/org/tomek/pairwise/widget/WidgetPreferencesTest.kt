package uk.org.tomek.pairwise.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.persistence.SharedPreferencesStore

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WidgetPreferencesTest {

    @Test
    fun parsesAStoredPair() {
        assertEquals(CurrencyPair("EUR", "CHF"), WidgetPreferences.parsePair("EUR/CHF"))
    }

    @Test
    fun parsingIsCaseInsensitiveAndTrimsCodes() {
        assertEquals(CurrencyPair("GBP", "CHF"), WidgetPreferences.parsePair(" gbp / chf "))
    }

    @Test
    fun malformedOrUnknownPairsAreRejected() {
        assertNull(WidgetPreferences.parsePair("EUR"))
        assertNull(WidgetPreferences.parsePair("EUR/CHF/USD"))
        assertNull(WidgetPreferences.parsePair("XXX/CHF"))
        assertNull(WidgetPreferences.parsePair("EUR/YYY"))
    }

    @Test
    fun encodingNormalisesKnownCodes() {
        assertEquals("EUR/CHF", WidgetPreferences.encodePair(CurrencyPair("eur", "chf")))
    }

    @Test
    fun encodingFallsBackToDefaultsForUnknownCodes() {
        assertEquals(
            CurrencyPair.Default.let { "${it.base}/${it.quote}" },
            WidgetPreferences.encodePair(CurrencyPair("XXX", "YYY")),
        )
    }

    @Test
    fun settingsRoundTripAllOptions() {
        val settings = WidgetSettings(
            pair = CurrencyPair("GBP", "JPY"),
            surface = WidgetSurface.Solid,
            theme = WidgetTheme.Dark,
            showWeekChange = true,
        )

        assertEquals(settings, WidgetPreferences.parseSettings(WidgetPreferences.encodeSettings(settings)))
    }

    @Test
    fun legacySettingsWithPairCodesFieldAreReadable() {
        assertEquals(
            WidgetSettings(
                pair = CurrencyPair("EUR", "CHF"),
                surface = WidgetSurface.Solid,
                theme = WidgetTheme.Light,
                showWeekChange = true,
            ),
            WidgetPreferences.parseSettings("EUR/CHF|solid|light|1|1"),
        )
    }

    @Test
    fun legacyPairOnlyValueUsesDefaultAppearance() {
        assertEquals(
            WidgetSettings(pair = CurrencyPair("EUR", "CHF")),
            WidgetPreferences.parseSettings("EUR/CHF"),
        )
    }

    @Test
    fun invalidSettingsAreRejected() {
        assertNull(WidgetPreferences.parseSettings("EUREUR|glass|system|0|0"))
        assertNull(WidgetPreferences.parseSettings("EUR/CHF|glass|system"))
    }

    @Test
    fun preferencesRoundTripThroughStore() {
        val context = org.robolectric.RuntimeEnvironment.getApplication()
        val settings = WidgetSettings(
            pair = CurrencyPair("USD", "CAD"),
            surface = WidgetSurface.Solid,
            theme = WidgetTheme.Light,
            showWeekChange = true,
        )
        val id = 42

        WidgetPreferences.save(context, id, settings)
        assertEquals(settings, WidgetPreferences.loadSettings(context, id))
        assertEquals(settings.pair, WidgetPreferences.load(context, id))

        WidgetPreferences.clear(context, id)
        assertEquals(WidgetSettings(), WidgetPreferences.loadSettings(context, id))
    }

    @Test
    fun legacyStoredPairIsLoadedAndMigratedOnSave() {
        val context = org.robolectric.RuntimeEnvironment.getApplication()
        val id = 7
        val store = SharedPreferencesStore(context)
        store.putString("widget.pair.$id", "GBP/JPY")

        // The pre-redesign key holds only the pair; appearance falls back to the defaults
        // instead of resetting the widget to the default pair.
        assertEquals(
            WidgetSettings(pair = CurrencyPair("GBP", "JPY")),
            WidgetPreferences.loadSettings(context, id),
        )
        assertEquals(CurrencyPair("GBP", "JPY"), WidgetPreferences.load(context, id))

        val migrated = WidgetSettings(
            pair = CurrencyPair("EUR", "USD"),
            surface = WidgetSurface.Solid,
            theme = WidgetTheme.Light,
            showWeekChange = true,
        )
        WidgetPreferences.save(context, id, migrated)

        assertEquals(migrated, WidgetPreferences.loadSettings(context, id))
        assertNull(store.getString("widget.pair.$id"))

        store.putString("widget.pair.$id", "GBP/JPY")
        WidgetPreferences.clear(context, id)
        assertNull(store.getString("widget.settings.$id"))
        assertNull(store.getString("widget.pair.$id"))
        assertEquals(WidgetSettings(), WidgetPreferences.loadSettings(context, id))
    }

    @Test
    fun surfaceAndThemePalettesAreDistinct() {
        val context = org.robolectric.RuntimeEnvironment.getApplication()
        val glassDark = WidgetSettings(theme = WidgetTheme.Dark).palette(context)
        val solidDark = WidgetSettings(surface = WidgetSurface.Solid, theme = WidgetTheme.Dark).palette(context)
        val glassLight = WidgetSettings(theme = WidgetTheme.Light).palette(context)

        assertEquals(androidx.compose.ui.graphics.Color(0x75060A09), glassDark.surface)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF151C1E), solidDark.surface)
        assertEquals(androidx.compose.ui.graphics.Color(0x9EFFFFFF), glassLight.surface)
    }
}
