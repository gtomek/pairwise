@file:Suppress("TooGenericExceptionCaught") // Browser storage failures have no common typed exception.

package uk.org.tomek.pairwise.persistence

/**
 * The three browser storage operations the app needs, with platform exceptions left to the
 * caller.
 */
internal interface WebStorage {
    fun getItem(key: String): String?

    fun setItem(key: String, value: String)

    fun removeItem(key: String)
}

/**
 * [KeyValueStore] behaviour shared by the JS and Wasm browser stores.
 *
 * Browser storage can work for reads while rejecting writes (quota, private browsing, embedded
 * webviews). Reads therefore always consult the session cache after an earlier failure, and every
 * successful read is mirrored into it. Once storage fails, the instance stays on the in-memory
 * path for the rest of the session so a newer value can never be shadowed by older persisted data.
 */
internal class WebStorageKeyValueStore(private val storage: WebStorage) : KeyValueStore {

    private val session = InMemoryKeyValueStore()
    private var storageAvailable = true

    override fun getString(key: String): String? {
        if (storageAvailable) {
            try {
                val stored = storage.getItem(key)
                if (stored != null) session.putString(key, stored)
                return stored ?: session.getString(key)
            } catch (_: Exception) {
                storageAvailable = false
            }
        }
        return session.getString(key)
    }

    override fun putString(key: String, value: String) {
        session.putString(key, value)
        if (!storageAvailable) return

        try {
            storage.setItem(key, value)
        } catch (_: Exception) {
            storageAvailable = false
        }
    }

    override fun remove(key: String) {
        session.remove(key)
        if (!storageAvailable) return

        try {
            storage.removeItem(key)
        } catch (_: Exception) {
            storageAvailable = false
        }
    }
}
