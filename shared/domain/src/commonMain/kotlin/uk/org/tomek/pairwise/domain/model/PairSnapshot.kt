package uk.org.tomek.pairwise.domain.model

import kotlinx.datetime.LocalDate

/**
 * The latest rate for one pair plus its change since the previous observation.
 *
 * Widgets need exactly what the rates board shows for a single row: the newest published
 * rate and the day-over-day percentage. Keeping the pair together with the values means a
 * widget can never render a rate under a pair it was not fetched for.
 */
data class PairSnapshot(
    val base: String,
    val quote: String,
    val rate: Double,
    val deltaPct: Double?,
    val date: LocalDate,
)
