package uk.org.tomek.pairwise.ui.selection

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.persistence.PairPreferences

/**
 * The pair selected across the app.
 *
 * The rates board writes the selection; the detail screen observes the same value. Observers
 * are notified synchronously so both view models update before the UI composes the next frame.
 */
@Inject
@SingleIn(AppScope::class)
class SelectedPair(private val preferences: PairPreferences) {

    var current: CurrencyPair = preferences.load() ?: CurrencyPair.Default
        private set

    private val listeners = mutableSetOf<(CurrencyPair) -> Unit>()

    /** Persists [pair] and notifies observers when it differs from the current selection. */
    fun select(pair: CurrencyPair) {
        if (pair == current) return
        preferences.save(pair)
        current = pair
        listeners.toList().forEach { listener -> listener(pair) }
    }

    /** Registers a synchronous observer and returns a handle that unregisters it. */
    fun observe(listener: (CurrencyPair) -> Unit): () -> Unit {
        listeners += listener
        return { listeners -= listener }
    }
}
