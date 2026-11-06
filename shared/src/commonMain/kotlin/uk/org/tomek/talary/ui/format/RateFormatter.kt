package uk.org.tomek.talary.ui.format

import kotlin.math.abs
import kotlin.math.round

/**
 * Formats a rate without relying on platform number formatting (which is not available
 * in common code). Trailing zeros are trimmed, e.g. `4.3100` -> `4.31`, `1.0` -> `1`.
 */
fun formatRate(value: Double, decimals: Int = 4): String {
    if (!value.isFinite()) return "—"
    require(decimals >= 0) { "decimals must not be negative" }

    var factor = 1L
    repeat(decimals) { factor *= 10 }

    val scaled = round(value * factor).toLong()
    val sign = if (scaled < 0) "-" else ""
    val absolute = abs(scaled)
    val whole = absolute / factor
    if (decimals == 0) return "$sign$whole"

    val fraction = (absolute % factor).toString().padStart(decimals, '0').trimEnd('0')
    return if (fraction.isEmpty()) "$sign$whole" else "$sign$whole.$fraction"
}
