package uk.org.tomek.pairwise.domain.rates

/**
 * Puts the currencies people actually look at first, then falls back to alphabetical.
 *
 * This is the ordering used by both the rates board and the currency picker.
 */
object CurrencyPriority {

    private val order = listOf(
        "USD", "EUR", "GBP", "JPY", "CHF", "CAD", "AUD", "NZD", "CNY", "HKD", "SGD",
        "INR", "SEK", "NOK", "DKK", "PLN", "CZK", "HUF", "TRY", "ZAR", "BRL",
        "MXN", "AED", "SAR", "KRW", "THB", "IDR", "MYR", "PHP", "VND", "ILS",
        "EGP", "NGN", "ARS", "CLP", "COP", "PEN", "TWD", "RON", "BGN", "ISK",
        "RUB", "UAH", "PKR", "BDT", "LKR", "KES", "GHS", "MAD", "TND", "QAR",
    )

    private val ranks: Map<String, Int> = order.withIndex().associate { (index, code) -> code to index }

    fun rank(code: String): Int = ranks[code] ?: order.size

    fun compare(left: String, right: String): Int {
        val byRank = rank(left).compareTo(rank(right))
        return if (byRank != 0) byRank else left.compareTo(right)
    }
}
