package uk.org.tomek.pairwise.persistence

/**
 * The smallest storage contract the app needs.
 *
 * Keys and values are plain strings so the platform implementations stay trivial: every
 * supported platform already ships a small key-value preference store, and none of them needs
 * to know what is being stored. Typed accessors live on top of this interface (see
 * [PairPreferences]).
 */
interface KeyValueStore {

    /** The value stored under [key], or `null` when nothing is stored. */
    fun getString(key: String): String?

    /** Stores [value] under [key], replacing any previous value. */
    fun putString(key: String, value: String)

    /** Removes [key] and its value, if present. */
    fun remove(key: String)
}
