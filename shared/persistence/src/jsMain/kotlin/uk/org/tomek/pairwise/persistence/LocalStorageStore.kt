package uk.org.tomek.pairwise.persistence

import kotlinx.browser.localStorage
import org.w3c.dom.Storage

/**
 * [KeyValueStore] backed by the browser's `localStorage`, scoped to the app's origin.
 *
 * Storage can be unavailable (private browsing, disabled cookies, embedded webviews), so every
 * access is guarded and falls back to memory for the rest of the session.
 */
class LocalStorageStore : KeyValueStore {

    private val fallback = InMemoryKeyValueStore()

    private val storage: Storage?
        get() = runCatching { localStorage }.getOrNull()

    override fun getString(key: String): String? {
        val stored = storage?.let { runCatching { it.getItem(key) }.getOrNull() }
        return stored ?: fallback.getString(key)
    }

    override fun putString(key: String, value: String) {
        val stored = storage?.let { runCatching { it.setItem(key, value) }.isSuccess } ?: false
        if (!stored) fallback.putString(key, value)
    }

    override fun remove(key: String) {
        val removed = storage?.let { runCatching { it.removeItem(key) }.isSuccess } ?: false
        if (!removed) fallback.remove(key)
    }
}
