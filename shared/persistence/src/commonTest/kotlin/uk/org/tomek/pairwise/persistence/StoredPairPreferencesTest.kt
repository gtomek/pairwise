package uk.org.tomek.pairwise.persistence

import uk.org.tomek.pairwise.domain.model.CurrencyPair
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StoredPairPreferencesTest {

    @Test
    fun nothingIsRestoredOnAFreshInstall() {
        assertNull(StoredPairPreferences(InMemoryKeyValueStore()).load())
    }

    @Test
    fun savedPairIsRestoredByANewInstance() {
        val store = InMemoryKeyValueStore()

        StoredPairPreferences(store).save(CurrencyPair(base = "GBP", quote = "JPY"))

        assertEquals(
            CurrencyPair(base = "GBP", quote = "JPY"),
            StoredPairPreferences(store).load(),
        )
    }

    @Test
    fun aSavedPairIsVisibleThroughTheSameInstance() {
        val preferences = StoredPairPreferences(InMemoryKeyValueStore())

        preferences.save(CurrencyPair(base = "GBP", quote = "JPY"))

        // Writing and reading go through the same instance when the ViewModel persists a
        // choice, so the read must not be a snapshot taken at construction.
        assertEquals(CurrencyPair(base = "GBP", quote = "JPY"), preferences.load())
    }

    @Test
    fun savingOverwritesThePreviousPair() {
        val store = InMemoryKeyValueStore()
        val preferences = StoredPairPreferences(store)

        preferences.save(CurrencyPair(base = "GBP", quote = "JPY"))
        preferences.save(CurrencyPair(base = "USD", quote = "PLN"))

        assertEquals(
            CurrencyPair(base = "USD", quote = "PLN"),
            StoredPairPreferences(store).load(),
        )
    }

    @Test
    fun theSameCurrencyOnBothSidesIsRestoredAsIs() {
        val store = InMemoryKeyValueStore()

        StoredPairPreferences(store).save(CurrencyPair(base = "EUR", quote = "EUR"))

        assertEquals(
            CurrencyPair(base = "EUR", quote = "EUR"),
            StoredPairPreferences(store).load(),
        )
    }

    @Test
    fun malformedValuesAreIgnored() {
        listOf(
            "",
            "GBP",
            "GBP/",
            "/JPY",
            "GBP/JPY/EUR",
            "GB/JPY",
            "GBPJ/PY",
            "12B/JPY",
            "GBP/J1Y",
        ).forEach { stored ->
            val preferences = StoredPairPreferences(
                InMemoryKeyValueStore(
                    mapOf("schema" to "1", "pair" to stored),
                ),
            )

            assertNull(preferences.load(), "expected \"$stored\" to be rejected")
        }
    }

    @Test
    fun codesAreNormalisedToUpperCase() {
        val preferences = StoredPairPreferences(
            InMemoryKeyValueStore(mapOf("schema" to "1", "pair" to "gbp/jpy")),
        )

        assertEquals(CurrencyPair(base = "GBP", quote = "JPY"), preferences.load())
    }

    @Test
    fun valuesFromAnUnknownSchemaAreIgnored() {
        val preferences = StoredPairPreferences(
            InMemoryKeyValueStore(mapOf("schema" to "99", "pair" to "GBP/JPY")),
        )

        assertNull(preferences.load())
    }

    @Test
    fun aPairWithoutASchemaIsIgnored() {
        val preferences = StoredPairPreferences(
            InMemoryKeyValueStore(mapOf("pair" to "GBP/JPY")),
        )

        assertNull(preferences.load())
    }

    @Test
    fun writeFailuresDoNotEscape() {
        val preferences = StoredPairPreferences(FailingKeyValueStore())

        preferences.save(CurrencyPair(base = "GBP", quote = "JPY"))

        assertNull(preferences.load())
    }

    @Test
    fun readFailuresFallBackToTheDefaults() {
        assertNull(StoredPairPreferences(FailingKeyValueStore()).load())
    }

    private class FailingKeyValueStore : KeyValueStore {
        override fun getString(key: String): String = error("storage is unavailable")

        override fun putString(key: String, value: String) = error("storage is unavailable")

        override fun remove(key: String) = error("storage is unavailable")
    }
}
