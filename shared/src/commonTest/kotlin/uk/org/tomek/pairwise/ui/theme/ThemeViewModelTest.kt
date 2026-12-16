package uk.org.tomek.pairwise.ui.theme

import uk.org.tomek.pairwise.persistence.ThemePreference
import uk.org.tomek.pairwise.testing.FakeThemePreferences
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ThemeViewModelTest {

    @Test
    fun startsWithTheSavedManualOverride() {
        val viewModel = ThemeViewModel(FakeThemePreferences(ThemePreference.Dark))

        assertEquals(ThemePreference.Dark, viewModel.preference.value)
    }

    @Test
    fun startsWithoutAnOverrideToFollowTheSystem() {
        val viewModel = ThemeViewModel(FakeThemePreferences())

        assertNull(viewModel.preference.value)
    }

    @Test
    fun toggleFromEffectiveDarkSavesLight() {
        val preferences = FakeThemePreferences()
        val viewModel = ThemeViewModel(preferences)

        viewModel.toggle(currentlyDark = true)

        assertEquals(ThemePreference.Light, preferences.saved)
        assertEquals(ThemePreference.Light, viewModel.preference.value)
    }

    @Test
    fun toggleFromEffectiveLightSavesDark() {
        val preferences = FakeThemePreferences(ThemePreference.Light)
        val viewModel = ThemeViewModel(preferences)

        viewModel.toggle(currentlyDark = false)

        assertEquals(ThemePreference.Dark, preferences.saved)
        assertEquals(ThemePreference.Dark, viewModel.preference.value)
    }
}
