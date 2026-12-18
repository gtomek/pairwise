package uk.org.tomek.pairwise.ui.selection

import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.testing.FakePairPreferences
import kotlin.test.Test
import kotlin.test.assertEquals

class SelectedPairTest {

    @Test
    fun startsFromTheStoredPairOrTheDefault() {
        assertEquals(
            CurrencyPair("GBP", "JPY"),
            SelectedPair(FakePairPreferences(stored = CurrencyPair("GBP", "JPY"))).current,
        )
        assertEquals(CurrencyPair.Default, SelectedPair(FakePairPreferences()).current)
    }

    @Test
    fun selectPersistsAndNotifiesObservers() {
        val preferences = FakePairPreferences()
        val selectedPair = SelectedPair(preferences)
        val observed = mutableListOf<CurrencyPair>()
        selectedPair.observe { pair -> observed += pair }
        val next = CurrencyPair("GBP", "CHF")

        selectedPair.select(next)
        selectedPair.select(next)

        assertEquals(next, selectedPair.current)
        assertEquals(next, preferences.saved)
        assertEquals(listOf(next), observed)
    }
}
