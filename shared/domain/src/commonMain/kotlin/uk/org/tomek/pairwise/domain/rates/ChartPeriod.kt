package uk.org.tomek.pairwise.domain.rates

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/** A weekly chart shows seven days plus the anchor day. */
private const val W1_LOOKBACK_DAYS = 8

/** A five-year chart shows five calendar years. */
private const val Y5_LOOKBACK_YEARS = 5

/** The chart ranges offered on the detail screen, with their length in months (0 = weekly). */
enum class ChartPeriod(val months: Int) {
    W1(0),
    M1(1),
    M3(3),
    Y1(12),
    Y5(60),
}

/** Server-side downsampling applied to long ranges. */
enum class RateGroup(val apiValue: String) {
    Week("week"),
    Month("month"),
}

data class SeriesWindow(val start: LocalDate, val end: LocalDate, val group: RateGroup?)

/**
 * Computes the date window for [this] period ending at [end].
 *
 * Longer ranges are grouped by the service: a year of daily points is ~260 rows and five
 * years is ~1,300, while the chart only draws a handful of pixels per point.
 */
fun ChartPeriod.windowEndingAt(end: LocalDate): SeriesWindow = when (this) {
    ChartPeriod.W1 -> SeriesWindow(end.minus(W1_LOOKBACK_DAYS, DateTimeUnit.DAY), end, null)
    ChartPeriod.M1 -> SeriesWindow(end.minus(months, DateTimeUnit.MONTH), end, null)
    ChartPeriod.M3 -> SeriesWindow(end.minus(months, DateTimeUnit.MONTH), end, null)
    ChartPeriod.Y1 -> SeriesWindow(end.minus(1, DateTimeUnit.YEAR), end, RateGroup.Week)
    ChartPeriod.Y5 -> SeriesWindow(end.minus(Y5_LOOKBACK_YEARS, DateTimeUnit.YEAR), end, RateGroup.Month)
}
