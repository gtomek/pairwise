package uk.org.tomek.pairwise.domain.model

import kotlinx.datetime.LocalDate

/**
 * The latest rate for one pair plus the changes and history widgets need.
 *
 * [deltaPct] is the day-over-day change shown by default. [weekDeltaPct] compares the latest
 * observation with the first one in the weekly window, and [series] carries that window for
 * the widget sparkline. Keeping the pair together with the values means a widget can never
 * render a rate under a pair it was not fetched for.
 */
data class PairSnapshot(
    val base: String,
    val quote: String,
    val rate: Double,
    val deltaPct: Double?,
    val date: LocalDate,
    val weekDeltaPct: Double? = null,
    val series: List<RatePoint> = emptyList(),
)
