package uk.org.tomek.pairwise.ui.format

import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

/** Short month names resolved from Compose resources for the current locale. */
data class MonthNames(val short: List<String>) {
    init {
        require(short.size == 12) { "Expected twelve month names" }
    }

    fun of(monthNumber: Int): String = short[monthNumber - 1]
}

/** `6 Nov 2026` / `6 nov. 2026` / `6. Nov. 2026`. */
fun formatDateLong(date: LocalDate, months: MonthNames, locale: AppLocale): String {
    val month = months.of(date.month.number)
    return when (locale.language) {
        "de" -> "${date.day}. $month ${date.year}"
        else -> "${date.day} $month ${date.year}"
    }
}
