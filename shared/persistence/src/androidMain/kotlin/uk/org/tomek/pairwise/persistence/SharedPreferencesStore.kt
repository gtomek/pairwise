package uk.org.tomek.pairwise.persistence

import android.content.Context

/**
 * [KeyValueStore] backed by Android's shared preferences.
 *
 * Created by the application before the dependency graph exists, so the XML file is already
 * loaded (or loading) by the time anything reads from it.
 */
class SharedPreferencesStore(context: Context) : KeyValueStore {

    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun getString(key: String): String? = preferences.getString(key, null)

    // `apply()` updates the in-memory cache immediately and writes the file in the background,
    // so a read straight after a write already sees the new value.
    override fun putString(key: String, value: String) {
        preferences.edit().putString(key, value).apply()
    }

    override fun remove(key: String) {
        preferences.edit().remove(key).apply()
    }

    /** The keys currently stored, as a snapshot of the in-memory preferences. */
    fun keys(): Set<String> = preferences.all.keys.toSet()

    private companion object {
        const val FILE_NAME = "pairwise.settings"
    }
}
