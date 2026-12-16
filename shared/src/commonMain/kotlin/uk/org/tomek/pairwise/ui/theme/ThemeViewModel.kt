package uk.org.tomek.pairwise.ui.theme

import androidx.lifecycle.ViewModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import uk.org.tomek.pairwise.persistence.ThemePreference
import uk.org.tomek.pairwise.persistence.ThemePreferences

/** Owns the nullable manual theme override; `null` keeps following the system setting. */
@Inject
@ContributesIntoMap(AppScope::class)
@ViewModelKey
class ThemeViewModel(private val preferences: ThemePreferences) : ViewModel() {

    private val _preference = MutableStateFlow(preferences.load())
    val preference: StateFlow<ThemePreference?> = _preference.asStateFlow()

    /**
     * Saves the opposite of the currently rendered theme, so the first tap works regardless
     * of whether that theme came from the system or from an earlier manual choice.
     */
    fun toggle(currentlyDark: Boolean) {
        val next = if (currentlyDark) ThemePreference.Light else ThemePreference.Dark
        preferences.save(next)
        _preference.value = next
    }
}
