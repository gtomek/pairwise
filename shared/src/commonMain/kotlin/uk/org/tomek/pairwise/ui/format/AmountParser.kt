package uk.org.tomek.pairwise.ui.format

sealed interface ParsedAmount {
    data class Valid(val value: Double) : ParsedAmount
    data object Invalid : ParsedAmount
}

private val AmountPattern = Regex("""^\d*\.?\d*$""")

/**
 * Accepts `100`, `100.50` and `100,50`. When both separators appear, the comma is treated
 * as a grouping separator (`1,234.50`), matching the conversion card's design.
 */
fun parseAmount(raw: String): ParsedAmount {
    val text = raw
        .trim()
        .replace(" ", "")
        .replace("\u00A0", "")
        .replace("\u202F", "")

    if (text.isEmpty()) return ParsedAmount.Invalid

    val hasComma = ',' in text
    val hasDot = '.' in text
    val normalized = when {
        hasComma && hasDot -> text.replace(",", "")
        hasComma -> text.replace(',', '.')
        else -> text
    }

    if (!AmountPattern.matches(normalized)) return ParsedAmount.Invalid
    if (normalized == "." || normalized.endsWith('.')) return ParsedAmount.Invalid

    val value = normalized.toDoubleOrNull() ?: return ParsedAmount.Invalid
    if (!value.isFinite()) return ParsedAmount.Invalid
    return ParsedAmount.Valid(value)
}
