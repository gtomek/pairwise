package uk.org.tomek.pairwise.ui.format

import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

private const val FIVE_YEARS_IN_MONTHS = 60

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
fun formatAxisDate(date: LocalDate, periodMonths: Int, months: MonthNames, locale: AppLocale): String = when {
    periodMonths >= FIVE_YEARS_IN_MONTHS -> date.year.toString()
    periodMonths >= MONTHS_PER_YEAR -> months.of(date.month.number)
    else -> formatDateShort(date, months, locale)
}
