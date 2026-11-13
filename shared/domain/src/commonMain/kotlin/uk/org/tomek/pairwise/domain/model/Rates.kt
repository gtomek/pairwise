package uk.org.tomek.pairwise.domain.model

import kotlinx.datetime.LocalDate

/** One quote of [base] in [quote] on a single date. */
data class PairRate(
    val base: String,
    val quote: String,
    val date: LocalDate,
    val rate: Double,
)

/**
 * A row on the rates board: the latest known rate for [code] in the current base,
 * plus the change since the previous observation.
 */
data class BoardRate(
    val code: String,
    val rate: Double,
    val date: LocalDate,
    val deltaPct: Double?,
)

/** One point on the rate history chart. */
data class RatePoint(
    val date: LocalDate,
    val rate: Double,
)
