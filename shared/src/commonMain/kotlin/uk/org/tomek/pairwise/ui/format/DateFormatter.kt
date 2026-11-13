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

/** `6 Nov` / `6 nov.` / `6. Nov.`. */
fun formatDateShort(date: LocalDate, months: MonthNames, locale: AppLocale): String {
    val month = months.of(date.month.number)
    return when (locale.language) {
        "de" -> "${date.day}. $month"
        else -> "${date.day} $month"
    }
}

/** Axis label: years for five-year ranges, months for one-year ranges, days otherwise. */
fun formatAxisDate(
    date: LocalDate,
    periodMonths: Int,
    months: MonthNames,
    locale: AppLocale,
): String = when {
    periodMonths >= 60 -> date.year.toString()
    periodMonths >= 12 -> months.of(date.month.number)
    else -> formatDateShort(date, months, locale)
}
