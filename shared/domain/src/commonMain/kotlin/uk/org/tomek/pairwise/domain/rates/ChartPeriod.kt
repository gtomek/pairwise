package uk.org.tomek.pairwise.domain.rates

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/** The chart ranges offered on the detail screen. */
enum class ChartPeriod {
    W1,
    M1,
    M3,
    Y1,
    Y5,
}

/** Server-side downsampling applied to long ranges. */
enum class RateGroup(val apiValue: String) {
    Week("week"),
    Month("month"),
}

data class SeriesWindow(
    val start: LocalDate,
    val end: LocalDate,
    val group: RateGroup?,
)

/**
 * Computes the date window for [this] period ending at [end].
 *
 * Longer ranges are grouped by the service: a year of daily points is ~260 rows and five
 * years is ~1,300, while the chart only draws a handful of pixels per point.
 */
fun ChartPeriod.windowEndingAt(end: LocalDate): SeriesWindow = when (this) {
    ChartPeriod.W1 -> SeriesWindow(end.minus(8, DateTimeUnit.DAY), end, null)
    ChartPeriod.M1 -> SeriesWindow(end.minus(1, DateTimeUnit.MONTH), end, null)
    ChartPeriod.M3 -> SeriesWindow(end.minus(3, DateTimeUnit.MONTH), end, null)
    ChartPeriod.Y1 -> SeriesWindow(end.minus(1, DateTimeUnit.YEAR), end, RateGroup.Week)
    ChartPeriod.Y5 -> SeriesWindow(end.minus(5, DateTimeUnit.YEAR), end, RateGroup.Month)
}
