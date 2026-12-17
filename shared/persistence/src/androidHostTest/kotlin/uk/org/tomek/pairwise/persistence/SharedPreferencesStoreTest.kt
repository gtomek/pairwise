package uk.org.tomek.pairwise.persistence

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.assertEquals
import kotlin.test.assertNull

@RunWith(RobolectricTestRunner::class)
class SharedPreferencesStoreTest {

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
    fun writtenValueIsVisibleImmediatelyAndAcrossStoreInstances() {
        val store = SharedPreferencesStore(context)

        store.putString("pair", "EUR/CHF")

        assertEquals("EUR/CHF", store.getString("pair"))
        assertEquals("EUR/CHF", SharedPreferencesStore(context).getString("pair"))
    }

    @Test
    fun removalIsVisibleImmediately() {
        val store = SharedPreferencesStore(context)
        store.putString("pair", "GBP/JPY")

        store.remove("pair")

        assertNull(store.getString("pair"))
    }

    @Test
    fun unknownKeyIsNull() {
        assertNull(SharedPreferencesStore(context).getString("missing"))
    }

    @Test
    fun keysListsStoredKeysAfterRemoval() {
        val store = SharedPreferencesStore(context)
        store.putString("pair", "EUR/CHF")
        store.putString("theme", "dark")

        assertEquals(setOf("pair", "theme"), store.keys())

        store.remove("pair")
        assertEquals(setOf("theme"), store.keys())
    }

    private fun preferences() = context.getSharedPreferences("pairwise.settings", Context.MODE_PRIVATE)
}
