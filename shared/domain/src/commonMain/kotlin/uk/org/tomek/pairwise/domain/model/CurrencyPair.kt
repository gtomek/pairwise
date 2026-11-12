package uk.org.tomek.pairwise.domain.model

/** The base currency a fresh install quotes. */
const val DEFAULT_BASE_CURRENCY: String = "EUR"

/** The quote currency a fresh install compares against. */
const val DEFAULT_QUOTE_CURRENCY: String = "CHF"

/** The pair the whole app is currently quoting. Base and quote may be the same code. */
data class CurrencyPair(
    val base: String = DEFAULT_BASE_CURRENCY,
    val quote: String = DEFAULT_QUOTE_CURRENCY,
) {
    override fun toString(): String = "$base/$quote"

    companion object {
        /** The pair a fresh install starts on, before the user picks their own. */
        val Default: CurrencyPair = CurrencyPair()
    }
}
