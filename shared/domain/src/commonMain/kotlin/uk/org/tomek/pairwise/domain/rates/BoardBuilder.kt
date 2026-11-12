package uk.org.tomek.pairwise.domain.rates

import uk.org.tomek.pairwise.domain.model.BoardRate
import uk.org.tomek.pairwise.domain.model.PairRate

/**
 * Turns the raw rate window into one row per quote.
 *
 * The latest observation is what the list displays as the current rate, and the change is
 * measured against the previous observation in the window: the previous trading day, or the
 * last close before a weekend or holiday. A quote with a single observation has no change.
 */
object BoardBuilder {

    fun build(rows: List<PairRate>): List<BoardRate> =
        rows.filter { it.quote.isNotBlank() && it.rate.isFinite() }
            .groupBy { it.quote }
            .map { (code, points) ->
                // One observation per date, oldest first. A duplicated date keeps the last
                // value, so a repeated day cannot masquerade as the previous observation.
                val observations = points.associateBy { it.date }.values.sortedBy { it.date }
                val last = observations.last()
                val previous = observations.getOrNull(observations.lastIndex - 1)

                val delta = previous?.rate
                    ?.takeIf { it.isFinite() && it != 0.0 }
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
