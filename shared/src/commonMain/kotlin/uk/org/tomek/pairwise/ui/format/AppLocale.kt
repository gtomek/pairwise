package uk.org.tomek.pairwise.ui.format

/**
 * Number separators for the app's supported languages.
 *
 * The prototype formats everything as en-US; we keep that output for English but follow
 * French, German, and Italian conventions for the translations.
 */
data class AppLocale(val language: String, val decimalSeparator: Char, val groupingSeparator: Char?) {
    companion object {
        val English = AppLocale("en", '.', ',')
        val French = AppLocale("fr", ',', '\u202F')
        val German = AppLocale("de", ',', '.')
        val Italian = AppLocale("it", ',', '.')

        fun of(language: String): AppLocale = when {
            language.lowercase().startsWith("fr") -> French
            language.lowercase().startsWith("de") -> German
            language.lowercase().startsWith("it") -> Italian
            else -> English
        }
    }
}
