package uk.org.tomek.pairwise.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.pairwise.resources.Res
import uk.org.tomek.pairwise.resources.chart_unavailable
import uk.org.tomek.pairwise.resources.detail_direct
import uk.org.tomek.pairwise.resources.detail_inverse
import uk.org.tomek.pairwise.resources.detail_pair_names
import uk.org.tomek.pairwise.resources.detail_pair_title
import uk.org.tomek.pairwise.resources.detail_period
import uk.org.tomek.pairwise.resources.rates_loading_latest
import uk.org.tomek.pairwise.ui.components.DeltaLabel
import uk.org.tomek.pairwise.ui.format.AppLocale
import uk.org.tomek.pairwise.ui.format.MonthNames
import uk.org.tomek.pairwise.ui.format.formatDateLong
import uk.org.tomek.pairwise.ui.format.formatRate
import uk.org.tomek.pairwise.ui.format.rememberAppLocale
import uk.org.tomek.pairwise.ui.format.rememberMonthNames
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseType

@Composable
internal fun DetailHero(
    state: RateDetailUiState,
    deltaPct: Double?,
    baseName: String,
    quoteName: String,
    locale: AppLocale,
    months: MonthNames,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPairwiseColors.current
    val rate = state.rate
    val rateText = rate?.let { formatRate(it, locale) } ?: "—"
    val compact = rateText.length >= 9
    val inverse = rate?.takeIf { it != 0.0 && it.isFinite() }?.let { 1.0 / it }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.hero)
            .padding(start = 18.dp, end = 18.dp, top = 15.dp, bottom = 17.dp),
    ) {
        Text(
            text = stringResource(Res.string.detail_pair_title, state.pair.base, state.pair.quote),
            style = PairwiseType.HeroPair,
            color = colors.heroMuted,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = stringResource(Res.string.detail_pair_names, baseName, quoteName),
            style = PairwiseType.HeroNames,
            color = colors.heroMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = rateText,
                style = if (compact) PairwiseType.HeroValueCompact else PairwiseType.HeroValue,
                color = colors.heroText,
                maxLines = 1,
                softWrap = false,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = state.pair.quote,
                style = PairwiseType.HeroUnit,
                color = colors.heroMuted,
            )
        }

        if (rate != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(
                    Res.string.detail_direct,
                    state.pair.base,
                    formatRate(rate, locale),
                    state.pair.quote,
                ),
                style = PairwiseType.Meta,
                color = colors.heroText.copy(alpha = 0.78f),
            )
            if (inverse != null) {
                Spacer(Modifier.height(1.dp))
                Text(
                    text = stringResource(
                        Res.string.detail_inverse,
                        state.pair.quote,
                        formatRate(inverse, locale),
                        state.pair.base,
                    ),
                    style = PairwiseType.Meta,
                    color = colors.heroMuted,
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = colors.heroLine)
        Spacer(Modifier.height(11.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            DeltaLabel(
                pct = deltaPct,
                locale = locale,
                style = PairwiseType.Meta,
                onHero = true,
            )
            if (state.latestStatus == DetailLoad.Loaded) {
                Text(
                    text = stringResource(Res.string.detail_period),
                    style = PairwiseType.Meta,
                    color = colors.heroMuted,
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = state.latest?.date?.let { formatDateLong(it, months, locale) }
                    ?: stringResource(
                        if (state.latestStatus is DetailLoad.Failed) {
                            Res.string.chart_unavailable
                        } else {
                            Res.string.rates_loading_latest
                        },
                    ),
                style = PairwiseType.Meta,
                color = colors.heroMuted,
                textAlign = TextAlign.End,
                maxLines = 1,
            )
        }
    }
}

@Preview(name = "Detail Hero", widthDp = 420)
@Composable
private fun DetailHeroPreview() {
    DetailPreviewScaffold {
        DetailHero(
            state = previewDetailState(),
            deltaPct = -0.55,
            baseName = "Euro",
            quoteName = "Swiss Franc",
            locale = rememberAppLocale(),
            months = rememberMonthNames(),
        )
    }
}
