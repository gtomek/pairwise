package uk.org.tomek.pairwise.domain.rates

import uk.org.tomek.pairwise.domain.model.RatePoint

data class SeriesStats(
    val high: RatePoint,
    val low: RatePoint,
    val average: Double,
    val spread: Double,
) {
    /** Spread as a percentage of the low, used as the caption under the spread value. */
    val spreadPctOfLow: Double
        get() = if (low.rate.isFinite() && low.rate != 0.0) (spread / low.rate) * 100.0 else 0.0
}

object SeriesStatsCalculator {

    fun calculate(points: List<RatePoint>): SeriesStats? {
        val usable = points.filter { it.rate.isFinite() }
        if (usable.isEmpty()) return null

        var high = usable.first()
        var low = usable.first()
        var sum = 0.0

        for (point in usable) {
            if (point.rate > high.rate) high = point
            if (point.rate < low.rate) low = point
            sum += point.rate
        }

        return SeriesStats(
            high = high,
            low = low,
            average = sum / usable.size,
            spread = high.rate - low.rate,
        )
    }
}
