package uk.org.tomek.pairwise.widget

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.datetime.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.persistence.SharedPreferencesStore

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WidgetDeletionCleanupTest {

    private val eurChf = CurrencyPair("EUR", "CHF")
    private val gbpJpy = CurrencyPair("GBP", "JPY")
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        preferences().edit().clear().commit()
    }

    @After
    fun tearDown() {
        preferences().edit().clear().commit()
    }

    @Test
    fun deletingLastWidgetClearsSettingsAndSnapshot() {
        WidgetPreferences.save(context, 1, WidgetSettings(pair = eurChf))
        WidgetSnapshotCache.store(context, snapshot(eurChf), fetchedAtMillis = 100L)

        WidgetDeletionCleanup.clear(context, intArrayOf(1))

        val store = SharedPreferencesStore(context)
        assertNull(store.getString("widget.settings.1"))
        assertNull(store.getString("widget.pair.1"))
        assertNull(WidgetSnapshotCache.loadCached(context, eurChf))
    }

    @Test
    fun deletingOneOfTwoWidgetsOnSamePairKeepsSharedSnapshot() {
        WidgetPreferences.save(context, 1, WidgetSettings(pair = eurChf))
        WidgetPreferences.save(context, 2, WidgetSettings(pair = eurChf))
        WidgetPreferences.save(context, 3, WidgetSettings(pair = gbpJpy))
        WidgetSnapshotCache.store(context, snapshot(eurChf), fetchedAtMillis = 100L)
        WidgetSnapshotCache.store(context, snapshot(gbpJpy), fetchedAtMillis = 100L)

        WidgetDeletionCleanup.clear(context, intArrayOf(1))

        val store = SharedPreferencesStore(context)
        assertNull(store.getString("widget.settings.1"))
        assertEquals(WidgetSettings(pair = eurChf), WidgetPreferences.loadSettings(context, 2))
        assertNotNull(WidgetSnapshotCache.loadCached(context, eurChf))
        assertNotNull(WidgetSnapshotCache.loadCached(context, gbpJpy))
    }

    @Test
    fun deletingSeveralWidgetsSharingPairInOneCallbackClearsSnapshot() {
        WidgetPreferences.save(context, 1, WidgetSettings(pair = eurChf))
        WidgetPreferences.save(context, 2, WidgetSettings(pair = eurChf))
        WidgetSnapshotCache.store(context, snapshot(eurChf), fetchedAtMillis = 100L)

        WidgetDeletionCleanup.clear(context, intArrayOf(1, 2))

        assertNull(WidgetSnapshotCache.loadCached(context, eurChf))
        assertEquals(WidgetSettings(), WidgetPreferences.loadSettings(context, 1))
        assertEquals(WidgetSettings(), WidgetPreferences.loadSettings(context, 2))
    }

    @Test
    fun legacyPairEntryKeepsSharedSnapshotUntilLastWidgetIsDeleted() {
        WidgetPreferences.save(context, 1, WidgetSettings(pair = eurChf))
        SharedPreferencesStore(context).putString("widget.pair.2", "EUR/CHF")
        WidgetSnapshotCache.store(context, snapshot(eurChf), fetchedAtMillis = 100L)

        WidgetDeletionCleanup.clear(context, intArrayOf(1))

        assertNotNull(WidgetSnapshotCache.loadCached(context, eurChf))

        WidgetDeletionCleanup.clear(context, intArrayOf(2))

        assertNull(SharedPreferencesStore(context).getString("widget.pair.2"))
        assertNull(WidgetSnapshotCache.loadCached(context, eurChf))
    }

    @Test
    fun deletingWidgetKeepsUnrelatedPairSnapshot() {
        WidgetPreferences.save(context, 1, WidgetSettings(pair = eurChf))
        WidgetPreferences.save(context, 2, WidgetSettings(pair = gbpJpy))
        WidgetSnapshotCache.store(context, snapshot(eurChf), fetchedAtMillis = 100L)
        WidgetSnapshotCache.store(context, snapshot(gbpJpy), fetchedAtMillis = 100L)

        WidgetDeletionCleanup.clear(context, intArrayOf(1))

        assertNull(WidgetSnapshotCache.loadCached(context, eurChf))
        assertEquals(snapshot(gbpJpy), WidgetSnapshotCache.loadCached(context, gbpJpy)?.snapshot)
    }

    private fun snapshot(pair: CurrencyPair) = PairSnapshot(
        base = pair.base,
        quote = pair.quote,
        rate = 1.25,
        deltaPct = 0.5,
        date = LocalDate(2026, 11, 13),
        weekDeltaPct = -0.25,
        series = emptyList(),
    )

    private fun preferences() = context.getSharedPreferences("pairwise.settings", Context.MODE_PRIVATE)
}
