package uk.org.tomek.pairwise.persistence

import co.touchlab.kermit.Logger
import java.util.prefs.BackingStoreException
import java.util.prefs.Preferences

/**
 * [KeyValueStore] for the desktop app, backed by the JVM's per-user preferences tree
 * (`~/Library/Preferences` on macOS, the registry on Windows, `~/.java/.userPrefs` elsewhere).
 */
class JavaPreferencesStore(
    node: String = NODE,
) : KeyValueStore {

    private val preferences = Preferences.userRoot().node(node)

    override fun getString(key: String): String? = preferences.get(key, null)

    override fun putString(key: String, value: String) {
        preferences.put(key, value)
        flush()
    }

    override fun remove(key: String) {
        preferences.remove(key)
        flush()
    }

    /**
     * `put` only changes an in-memory node, and the JVM's periodic write-back is too lazy to
     * survive a crash. Callers write off the main thread, so flushing eagerly is cheap.
     */
    private fun flush() {
        try {
            preferences.flush()
        } catch (error: BackingStoreException) {
            Logger.w(error) { "Could not flush the settings store" }
        }
    }

    private companion object {
        const val NODE = "uk/org/tomek/pairwise"
    }
}
