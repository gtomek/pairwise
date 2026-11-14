package uk.org.tomek.pairwise.ui.format

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.pairwise.resources.Res
import uk.org.tomek.pairwise.resources.month_1
import uk.org.tomek.pairwise.resources.month_10
import uk.org.tomek.pairwise.resources.month_11
import uk.org.tomek.pairwise.resources.month_12
import uk.org.tomek.pairwise.resources.month_2
import uk.org.tomek.pairwise.resources.month_3
import uk.org.tomek.pairwise.resources.month_4
import uk.org.tomek.pairwise.resources.month_5
import uk.org.tomek.pairwise.resources.month_6
import uk.org.tomek.pairwise.resources.month_7
import uk.org.tomek.pairwise.resources.month_8
import uk.org.tomek.pairwise.resources.month_9

internal const val MONTHS_PER_YEAR = 12

/** Short month names resolved from Compose resources for the current locale. */
data class MonthNames(val short: List<String>) {
    init {
        require(short.size == MONTHS_PER_YEAR) { "Expected twelve month names" }
    }

    fun of(monthNumber: Int): String = short[monthNumber - 1]
}

@Composable
fun rememberMonthNames(): MonthNames = MonthNames(
    short = listOf(
        stringResource(Res.string.month_1),
        stringResource(Res.string.month_2),
        stringResource(Res.string.month_3),
        stringResource(Res.string.month_4),
        stringResource(Res.string.month_5),
        stringResource(Res.string.month_6),
        stringResource(Res.string.month_7),
        stringResource(Res.string.month_8),
        stringResource(Res.string.month_9),
        stringResource(Res.string.month_10),
        stringResource(Res.string.month_11),
        stringResource(Res.string.month_12),
    ),
)
