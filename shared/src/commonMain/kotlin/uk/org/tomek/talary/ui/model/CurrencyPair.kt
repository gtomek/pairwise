package uk.org.tomek.talary.ui.model

import androidx.compose.runtime.Immutable

/** The pair the whole app is currently quoting. Base and quote may be the same code. */
@Immutable
data class CurrencyPair(
    val base: String = "EUR",
    val quote: String = "USD",
) {
    val swapped: CurrencyPair get() = CurrencyPair(quote, base)

    override fun toString(): String = "$base/$quote"
}
