package uk.org.tomek.pairwise.persistence

import kotlinx.browser.localStorage
import org.w3c.dom.Storage

/**
 * [KeyValueStore] backed by the browser's `localStorage`, scoped to the app's origin.
 *
 * Storage can be unavailable (private browsing, disabled cookies, embedded webviews), so the
 * shared [WebStorageKeyValueStore] mirrors writes in memory and uses that copy after any failure.
 */
class LocalStorageStore : KeyValueStore by WebStorageKeyValueStore(JsWebStorage)

private object JsWebStorage : WebStorage {

    private val storage: Storage
        get() = localStorage

    override fun getItem(key: String): String? = storage.getItem(key)

    override fun setItem(key: String, value: String) {
        storage.setItem(key, value)
    }

    override fun removeItem(key: String) {
        storage.removeItem(key)
    }
}
