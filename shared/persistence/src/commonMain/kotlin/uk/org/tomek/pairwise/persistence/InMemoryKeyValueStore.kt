package uk.org.tomek.pairwise.persistence

/**
 * A [KeyValueStore] that keeps its values in memory only.
 *
 * Used as the fallback when a platform store is unavailable (a browser with storage blocked,
 * for instance) and as a fake in tests.
 */
class InMemoryKeyValueStore(
    initial: Map<String, String> = emptyMap(),
) : KeyValueStore {

    private val values = initial.toMutableMap()

    override fun getString(key: String): String? = values[key]

    override fun putString(key: String, value: String) {
        values[key] = value
    }

    override fun remove(key: String) {
        values.remove(key)
    }
}
