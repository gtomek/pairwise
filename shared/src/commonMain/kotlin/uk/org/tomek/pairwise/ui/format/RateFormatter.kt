package uk.org.tomek.pairwise.ui.format

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.intl.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.log10
import kotlin.math.round

/**
 * Number separators for the app's supported languages.
 *
 * The prototype formats everything as en-US; we keep that output for English but follow
 * French and German conventions for the translations.
 */
data class AppLocale(
    val language: String,
    val decimalSeparator: Char,
    val groupingSeparator: Char?,
) {
    companion object {
        val English = AppLocale("en", '.', ',')
        val French = AppLocale("fr", ',', '\u202F')
        val German = AppLocale("de", ',', '.')

        fun of(language: String): AppLocale = when {
            language.lowercase().startsWith("fr") -> French
            language.lowercase().startsWith("de") -> German
            else -> English
        }
    }
}

@Composable
fun rememberAppLocale(): AppLocale = AppLocale.of(Locale.current.language)

fun formatRate(value: Double, locale: AppLocale = AppLocale.English): String {
    if (!value.isFinite()) return "—"
    val absolute = abs(value)

    val (min, max) = when {
        absolute >= 1000 -> 0 to 2
        absolute >= 100 -> 2 to 3
        absolute >= 1 -> 2 to 4
        absolute >= 0.01 -> 3 to 6
        absolute >= 0.0001 -> 4 to 8
        else -> 6 to 10
    }
    return formatDecimal(value, min, max, locale)
}

fun formatConverted(value: Double, locale: AppLocale = AppLocale.English): String {
    if (!value.isFinite()) return "—"
    val absolute = abs(value)

    val (min, max) = when {
        absolute >= 1 -> 2 to 2
        absolute >= 0.01 -> 2 to 4
        absolute >= 0.0001 -> 4 to 6
        else -> 6 to 10
    }
    return formatDecimal(value, min, max, locale)
}

fun formatAxisValue(value: Double, step: Double, locale: AppLocale = AppLocale.English): String {
    if (!value.isFinite()) return "—"
    if (value == 0.0) return "0"

    val absolute = abs(value)
    var decimals = if (absolute >= 100) 1 else 2
    if (step.isFinite() && step > 0) {
        decimals = ceil(-log10(step)).toInt().coerceIn(0, 6)
    }
    return formatDecimal(value, decimals, decimals, locale, grouping = absolute >= 1000)
}

fun formatDelta(pct: Double?, locale: AppLocale = AppLocale.English): String {
    if (pct == null || !pct.isFinite()) return "—"

    val sign = when {
        pct > 0.0005 -> "+"
        pct < -0.0005 -> "\u2212"
        else -> ""
    }
    val body = if (abs(pct) < 0.005) {
        formatDecimal(0.0, 2, 2, locale)
    } else {
        formatDecimal(abs(pct), 2, 2, locale)
    }
    return "$sign$body%"
}

fun formatDecimal(
    value: Double,
    minDecimals: Int,
    maxDecimals: Int,
    locale: AppLocale = AppLocale.English,
    grouping: Boolean = true,
): String {
    if (!value.isFinite()) return "—"
    require(maxDecimals >= minDecimals) { "maxDecimals must be >= minDecimals" }
    require(minDecimals >= 0) { "minDecimals must not be negative" }

    var factor = 1.0
    repeat(maxDecimals) { factor *= 10.0 }
    val scaled = round(value * factor).toLong()
    val sign = if (scaled < 0) "-" else ""
    val absolute = abs(scaled)
    val whole = absolute / factor.toLong()
    val remainder = absolute % factor.toLong()

    var fraction = if (maxDecimals == 0) {
        ""
    } else {
        remainder.toString().padStart(maxDecimals, '0')
    }

    while (fraction.length > minDecimals && fraction.endsWith('0')) {
        fraction = fraction.dropLast(1)
    }

    val wholeText = if (grouping) groupDigits(whole.toString(), locale.groupingSeparator) else whole.toString()
    val fractionText = if (fraction.isEmpty()) "" else "${locale.decimalSeparator}$fraction"
    return "$sign$wholeText$fractionText"
}

private fun groupDigits(digits: String, separator: Char?): String {
    if (separator == null || digits.length <= 3) return digits

    return buildString {
        for ((index, char) in digits.withIndex()) {
            if (index > 0 && (digits.length - index) % 3 == 0) append(separator)
            append(char)
        }
    }
}
