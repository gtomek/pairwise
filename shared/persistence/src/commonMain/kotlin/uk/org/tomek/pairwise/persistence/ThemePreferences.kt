package uk.org.tomek.pairwise.persistence

import co.touchlab.kermit.Logger
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

/** The user's explicit light or dark choice; absent means follow the system setting. */
enum class ThemePreference(val storedValue: String) {
    Light("light"),
    Dark("dark"),
    ;

    companion object {
        fun fromStored(value: String?): ThemePreference? = entries.firstOrNull { it.storedValue == value }
    }
}

/** A manual theme override that survives process death. */
interface ThemePreferences {

    /** The saved choice, or `null` while the app should follow the system theme. */
    fun load(): ThemePreference?

    /** Remembers [theme] immediately; storage failures leave the in-memory choice usable. */
    fun save(theme: ThemePreference)
}

private const val KEY_THEME = "pairwise-theme"

/**
 * Stores the same `"pairwise-theme"` key and `light`/`dark` values as the browser prototype,
 * so the web launch bootstrap can paint the right background before Compose starts.
 */
@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class StoredThemePreferences(private val store: KeyValueStore) : ThemePreferences {

    override fun load(): ThemePreference? = runCatching {
        ThemePreference.fromStored(store.getString(KEY_THEME))
    }.onFailure { error ->
        Logger.w(error) { "Could not read the saved theme" }
    }.getOrNull()

    override fun save(theme: ThemePreference) {
        runCatching {
            store.putString(KEY_THEME, theme.storedValue)
        }.onFailure { error ->
            Logger.w(error) { "Could not persist the selected theme" }
        }
    }
}
