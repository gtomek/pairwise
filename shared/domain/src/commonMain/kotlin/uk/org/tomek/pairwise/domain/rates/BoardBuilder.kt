package uk.org.tomek.pairwise.domain.rates

import uk.org.tomek.pairwise.domain.model.BoardRate
import uk.org.tomek.pairwise.domain.model.PairRate

/**
 * Turns the raw nine-day rate window into one row per quote.
 *
 * The first and last observations of the window give the seven-day change; the latest
 * observation is what the list displays as the current rate.
 */
object BoardBuilder {

    fun build(rows: List<PairRate>): List<BoardRate> =
        rows.filter { it.quote.isNotBlank() && it.rate.isFinite() }
            .groupBy { it.quote }
            .mapNotNull { (code, points) ->
                val sorted = points.sortedBy { it.date }
                val first = sorted.first()
                val last = sorted.last()
                if (!last.rate.isFinite()) return@mapNotNull null

                val delta = first.rate.takeIf { it.isFinite() && it != 0.0 }
                    ?.let { ((last.rate - it) / it) * 100.0 }

                BoardRate(
                    code = code,
                    rate = last.rate,
                    date = last.date,
                    deltaPct = delta?.takeIf { it.isFinite() },
                )
            }
            .sortedWith { left, right -> CurrencyPriority.compare(left.code, right.code) }
}
