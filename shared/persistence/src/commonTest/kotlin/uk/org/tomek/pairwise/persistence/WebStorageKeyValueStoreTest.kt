package uk.org.tomek.pairwise.persistence

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WebStorageKeyValueStoreTest {

    @Test
    fun aFailedWriteWinsOverOlderPersistedData() {
        val storage = FakeWebStorage(mutableMapOf("pair" to "EUR/CHF"))
        val store = WebStorageKeyValueStore(storage)

        storage.failWrites = true
        store.putString("pair", "GBP/JPY")

        assertEquals("GBP/JPY", store.getString("pair"))
        assertEquals("EUR/CHF", storage.values["pair"])
    }

    @Test
    fun aFailedRemovalDoesNotResurrectThePersistedValue() {
        val storage = FakeWebStorage()
        val store = WebStorageKeyValueStore(storage)

        store.putString("pair", "EUR/CHF")
        storage.failRemovals = true
        store.remove("pair")

        assertNull(store.getString("pair"))
        assertEquals("EUR/CHF", storage.values["pair"])
    }

    @Test
    fun fallbackStaysInUseForTheRestOfTheSession() {
        val storage = FakeWebStorage(mutableMapOf("pair" to "EUR/CHF"))
        val store = WebStorageKeyValueStore(storage)

        storage.failWrites = true
        store.putString("pair", "GBP/JPY")
        storage.failWrites = false
        store.putString("pair", "USD/JPY")

        assertEquals("USD/JPY", store.getString("pair"))
        assertEquals("EUR/CHF", storage.values["pair"])
    }

    @Test
    fun aReadFailureKeepsTheLastObservedValue() {
        val storage = FakeWebStorage(mutableMapOf("pair" to "EUR/CHF"))
        val store = WebStorageKeyValueStore(storage)

        assertEquals("EUR/CHF", store.getString("pair"))
        storage.failReads = true

        assertEquals("EUR/CHF", store.getString("pair"))
    }

    @Test
    fun successfulOperationsUseBrowserStorage() {
        val storage = FakeWebStorage()
        val store = WebStorageKeyValueStore(storage)

        store.putString("pair", "GBP/JPY")
        assertEquals("GBP/JPY", store.getString("pair"))
        assertEquals("GBP/JPY", storage.values["pair"])

        store.remove("pair")
        assertNull(store.getString("pair"))
        assertNull(storage.values["pair"])
    }
}

private class FakeWebStorage(val values: MutableMap<String, String> = mutableMapOf()) : WebStorage {

    var failReads = false
    var failWrites = false
    var failRemovals = false

    override fun getItem(key: String): String? {
        if (failReads) error("storage read failed")
        return values[key]
    }

    override fun setItem(key: String, value: String) {
        if (failWrites) error("storage write failed")
        values[key] = value
    }

    override fun removeItem(key: String) {
        if (failRemovals) error("storage removal failed")
        values.remove(key)
    }
}
