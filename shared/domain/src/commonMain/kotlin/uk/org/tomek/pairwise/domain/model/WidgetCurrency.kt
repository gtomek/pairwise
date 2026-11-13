package uk.org.tomek.pairwise.domain.model

import uk.org.tomek.pairwise.domain.rates.CurrencyPriority

/**
 * A currency a widget can be configured with.
 *
 * Widget configuration happens outside the app, often before the rate service has ever been
 * contacted, so the picker needs a stable built-in list. [flagCode] is the ISO 3166-1 alpha-2
 * code used to find the bundled flag image; the euro uses the EU flag.
 */
data class WidgetCurrency(
    val code: String,
    val name: String,
    val flagCode: String,
)

/**
 * The currencies offered by the widget configuration screen.
 *
 * This is deliberately a curated subset rather than the full service catalogue: it covers the
 * currencies people commonly put on a home screen and every entry has a bundled flag. The
 * codes are ordered with [CurrencyPriority] so the picker matches the app's ordering.
 */
object WidgetCurrencies {

    val all: List<WidgetCurrency> = listOf(
        WidgetCurrency("USD", "United States Dollar", "us"),
        WidgetCurrency("EUR", "Euro", "eu"),
        WidgetCurrency("GBP", "British Pound", "gb"),
        WidgetCurrency("JPY", "Japanese Yen", "jp"),
        WidgetCurrency("CHF", "Swiss Franc", "ch"),
        WidgetCurrency("CAD", "Canadian Dollar", "ca"),
        WidgetCurrency("AUD", "Australian Dollar", "au"),
        WidgetCurrency("NZD", "New Zealand Dollar", "nz"),
        WidgetCurrency("CNY", "Chinese Renminbi Yuan", "cn"),
        WidgetCurrency("HKD", "Hong Kong Dollar", "hk"),
        WidgetCurrency("SGD", "Singapore Dollar", "sg"),
        WidgetCurrency("INR", "Indian Rupee", "in"),
        WidgetCurrency("SEK", "Swedish Krona", "se"),
        WidgetCurrency("NOK", "Norwegian Krone", "no"),
        WidgetCurrency("DKK", "Danish Krone", "dk"),
        WidgetCurrency("PLN", "Polish Złoty", "pl"),
        WidgetCurrency("CZK", "Czech Koruna", "cz"),
        WidgetCurrency("HUF", "Hungarian Forint", "hu"),
        WidgetCurrency("TRY", "Turkish Lira", "tr"),
        WidgetCurrency("ZAR", "South African Rand", "za"),
        WidgetCurrency("BRL", "Brazilian Real", "br"),
        WidgetCurrency("MXN", "Mexican Peso", "mx"),
        WidgetCurrency("AED", "United Arab Emirates Dirham", "ae"),
        WidgetCurrency("SAR", "Saudi Riyal", "sa"),
        WidgetCurrency("KRW", "South Korean Won", "kr"),
        WidgetCurrency("THB", "Thai Baht", "th"),
        WidgetCurrency("IDR", "Indonesian Rupiah", "id"),
        WidgetCurrency("MYR", "Malaysian Ringgit", "my"),
        WidgetCurrency("PHP", "Philippine Peso", "ph"),
        WidgetCurrency("ILS", "Israeli New Shekel", "il"),
        WidgetCurrency("RON", "Romanian Leu", "ro"),
        WidgetCurrency("BGN", "Bulgarian Lev", "bg"),
        WidgetCurrency("ISK", "Icelandic Króna", "is"),
    ).sortedWith { left, right -> CurrencyPriority.compare(left.code, right.code) }

    private val byCode: Map<String, WidgetCurrency> = all.associateBy { it.code }

    fun find(code: String): WidgetCurrency? = byCode[code.trim().uppercase()]

    /** Flag asset name for [code], or null when the code has no bundled flag. */
    fun flagCode(code: String): String? = find(code)?.flagCode

    fun name(code: String): String = find(code)?.name ?: code
}
