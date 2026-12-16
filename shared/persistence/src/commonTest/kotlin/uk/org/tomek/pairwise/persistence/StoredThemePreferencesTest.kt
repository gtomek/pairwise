package uk.org.tomek.pairwise.persistence

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StoredThemePreferencesTest {

    @Test
    fun nothingIsRestoredOnAFreshInstall() {
        assertNull(StoredThemePreferences(InMemoryKeyValueStore()).load())
    }

    @Test
    fun savedDarkThemeIsRestoredByANewInstance() {
        val store = InMemoryKeyValueStore()

        StoredThemePreferences(store).save(ThemePreference.Dark)

        assertEquals(ThemePreference.Dark, StoredThemePreferences(store).load())
    }

    @Test
    fun savedLightThemeUsesTheWebBootstrapKeyAndValue() {
        val store = InMemoryKeyValueStore()

        StoredThemePreferences(store).save(ThemePreference.Light)

        assertEquals("light", store.getString("pairwise-theme"))
    }

    @Test
    fun savingOverwritesThePreviousChoice() {
        val store = InMemoryKeyValueStore()
        val preferences = StoredThemePreferences(store)

        preferences.save(ThemePreference.Dark)
        preferences.save(ThemePreference.Light)

        assertEquals(ThemePreference.Light, StoredThemePreferences(store).load())
    }

    @Test
    fun malformedValuesAreIgnored() {
        listOf("", "system", "DARK", "Dark", "auto").forEach { stored ->
            val preferences = StoredThemePreferences(
                InMemoryKeyValueStore(mapOf("pairwise-theme" to stored)),
            )

            assertNull(preferences.load(), "expected \"$stored\" to be rejected")
        }
    }

    @Test
    fun writeFailuresDoNotEscape() {
        val preferences = StoredThemePreferences(FailingKeyValueStore())

        preferences.save(ThemePreference.Dark)

        assertNull(preferences.load())
    }

    @Test
    fun readFailuresFallBackToFollowingTheSystem() {
        assertNull(StoredThemePreferences(FailingKeyValueStore()).load())
    }

    private class FailingKeyValueStore : KeyValueStore {
        override fun getString(key: String): String = error("storage is unavailable")

        override fun putString(key: String, value: String) = error("storage is unavailable")

        override fun remove(key: String) = error("storage is unavailable")
    }
}
