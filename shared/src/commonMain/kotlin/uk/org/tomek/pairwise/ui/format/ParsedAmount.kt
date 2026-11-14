package uk.org.tomek.pairwise.ui.format

sealed interface ParsedAmount {
    data class Valid(val value: Double) : ParsedAmount
    data object Invalid : ParsedAmount
}
