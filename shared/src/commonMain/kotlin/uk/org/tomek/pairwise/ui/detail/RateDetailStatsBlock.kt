package uk.org.tomek.pairwise.ui.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.pairwise.domain.rates.SeriesStats
import uk.org.tomek.pairwise.resources.Res
import uk.org.tomek.pairwise.resources.stats_average
import uk.org.tomek.pairwise.resources.stats_high
import uk.org.tomek.pairwise.resources.stats_low
import uk.org.tomek.pairwise.resources.stats_spread
import uk.org.tomek.pairwise.resources.stats_spread_note
import uk.org.tomek.pairwise.ui.components.StatCell
import uk.org.tomek.pairwise.ui.format.AppLocale
import uk.org.tomek.pairwise.ui.format.MonthNames
import uk.org.tomek.pairwise.ui.format.formatDateLong
import uk.org.tomek.pairwise.ui.format.formatDecimal
import uk.org.tomek.pairwise.ui.format.formatRate
import uk.org.tomek.pairwise.ui.format.rememberAppLocale
import uk.org.tomek.pairwise.ui.format.rememberMonthNames
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors

@Composable
internal fun StatsBlock(
    stats: SeriesStats?,
    periodTitle: String,
    locale: AppLocale,
    months: MonthNames,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPairwiseColors.current

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(color = colors.line)
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            StatCell(
                label = stringResource(Res.string.stats_high),
                value = stats?.high?.let { formatRate(it.rate, locale) } ?: "—",
                note = stats?.high?.let { formatDateLong(it.date, months, locale) } ?: "",
                modifier = Modifier.weight(1f).padding(end = 14.dp),
            )
            VerticalDivider(color = colors.line, modifier = Modifier.fillMaxHeight())
            StatCell(
                label = stringResource(Res.string.stats_low),
                value = stats?.low?.let { formatRate(it.rate, locale) } ?: "—",
                note = stats?.low?.let { formatDateLong(it.date, months, locale) } ?: "",
                modifier = Modifier.weight(1f).padding(start = 14.dp),
            )
        }
        HorizontalDivider(color = colors.line)
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            StatCell(
                label = stringResource(Res.string.stats_average),
                value = stats?.average?.let { formatRate(it, locale) } ?: "—",
                note = if (stats != null) periodTitle else "",
                modifier = Modifier.weight(1f).padding(end = 14.dp),
            )
            VerticalDivider(color = colors.line, modifier = Modifier.fillMaxHeight())
            StatCell(
                label = stringResource(Res.string.stats_spread),
                value = stats?.spread?.let { formatRate(it, locale) } ?: "—",
                note = stats?.let {
                    stringResource(
                        Res.string.stats_spread_note,
                        formatDecimal(it.spreadPctOfLow, 2, 2, locale),
                    )
                } ?: "",
                modifier = Modifier.weight(1f).padding(start = 14.dp),
            )
        }
        HorizontalDivider(color = colors.line)
    }
}

@Preview(name = "Stats Block", widthDp = 420)
@PreviewFontScale(1f)
@Composable
private fun StatsBlockPreview() {
    DetailPreviewScaffold {
        StatsBlock(
            stats = previewDetailState().stats,
            periodTitle = "past month",
            locale = rememberAppLocale(),
            months = rememberMonthNames(),
        )
    }
}
