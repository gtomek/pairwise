@file:Suppress("MagicNumber") // Decimal precision thresholds mirror the app rate formatter.

package uk.org.tomek.pairwise.widget

import uk.org.tomek.pairwise.ui.format.AppLocale
import uk.org.tomek.pairwise.ui.format.formatDecimal
import uk.org.tomek.pairwise.ui.format.formatRate
import kotlin.math.abs

internal const val MIN_WIDGET_RATE_CHARS = 7

/**
 * Formats a widget rate so it fits the available horizontal space.
 *
 * Normal rates keep the same formatting as the rest of the app. Long strings drop grouping or
 * decimals, and extreme values fall back to compact scientific notation. [maxChars] is derived
 * from the cell width and the minimum readable font size.
 */
internal fun formatWidgetRate(value: Double, locale: AppLocale, maxChars: Int): String {
    if (!value.isFinite()) return "—"
    val budget = maxChars.coerceAtLeast(MIN_WIDGET_RATE_CHARS)
    val full = formatRate(value, locale)
    if (full.length <= budget) return full

    val noGrouping = formatRateWithoutGrouping(value, locale)
    if (noGrouping.length <= budget) return noGrouping

    if (abs(value) >= 1.0) {
        for (decimals in 2 downTo 0) {
            val rounded = formatDecimal(
                value = value,
                minDecimals = 0,
                maxDecimals = decimals,
                locale = locale,
                grouping = false,
            )
            if (rounded.length <= budget) return rounded
        }
    }

    return formatScientific(value, locale, budget) ?: "—"
}

private fun formatRateWithoutGrouping(value: Double, locale: AppLocale): String {
    val absolute = abs(value)
    val (min, max) = when {
        absolute >= 1000 -> 0 to 2
        absolute >= 100 -> 2 to 3
        absolute >= 1 -> 2 to 4
        absolute >= 0.01 -> 3 to 6
        absolute >= 0.0001 -> 4 to 8
        else -> 6 to 10
    }
    return formatDecimal(value, min, max, locale, grouping = false)
}

private fun formatScientific(value: Double, locale: AppLocale, maxChars: Int): String? {
    val negative = value < 0
    val raw = abs(value).toString()
    val exponentIndex = raw.indexOfFirst { it == 'E' || it == 'e' }
    val mantissaText: String
    val exponent: Int
    if (exponentIndex >= 0) {
        mantissaText = raw.substring(0, exponentIndex)
        exponent = raw.substring(exponentIndex + 1).toIntOrNull() ?: return null
    } else {
        val parts = raw.split('.')
        val whole = parts[0]
        val fraction = parts.getOrElse(1) { "" }
        val firstWholeNonZero = whole.indexOfFirst { it != '0' }
        if (firstWholeNonZero >= 0) {
            exponent = whole.length - firstWholeNonZero - 1
            mantissaText = normalizeMantissa(whole.substring(firstWholeNonZero) + fraction)
        } else {
            val firstFractionNonZero = fraction.indexOfFirst { it != '0' }
            if (firstFractionNonZero < 0) return null
            exponent = -(firstFractionNonZero + 1)
            mantissaText = normalizeMantissa(fraction.substring(firstFractionNonZero))
        }
    }

    val mantissa = mantissaText.toDoubleOrNull() ?: return null
    val sign = if (negative) "-" else ""
    for (significantDigits in 2 downTo 1) {
        var rounded = formatDecimal(
            value = mantissa,
            minDecimals = 0,
            maxDecimals = significantDigits - 1,
            locale = locale,
            grouping = false,
        )
        var adjustedExponent = exponent
        val roundedValue = rounded.replace(locale.decimalSeparator, '.').toDoubleOrNull()
        if (roundedValue != null && roundedValue >= 10.0) {
            adjustedExponent += 1
            rounded = formatDecimal(1.0, 0, 0, locale, grouping = false)
        }
        val candidate = "$sign${rounded}e$adjustedExponent"
        if (candidate.length <= maxChars) return candidate
    }
    return null
}

private fun normalizeMantissa(digits: String): String =
    if (digits.length == 1) digits else "${digits.first()}.${digits.drop(1)}"
