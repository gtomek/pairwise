package uk.org.tomek.pairwise.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import uk.org.tomek.pairwise.ui.format.AppLocale
import uk.org.tomek.pairwise.ui.format.formatDelta
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseType

/** Changes below this percentage are treated as flat, matching the formatter's threshold. */
internal const val DELTA_THRESHOLD = 0.0005

fun deltaTone(pct: Double?): DeltaTone = when {
    pct == null || !pct.isFinite() -> DeltaTone.Flat
    pct > DELTA_THRESHOLD -> DeltaTone.Up
    pct < -DELTA_THRESHOLD -> DeltaTone.Down
    else -> DeltaTone.Flat
}

@Composable
fun deltaColor(tone: DeltaTone, onHero: Boolean = false) = LocalPairwiseColors.current.let { colors ->
    if (onHero) {
        when (tone) {
            DeltaTone.Up -> colors.upOnHero
            DeltaTone.Down -> colors.downOnHero
            DeltaTone.Flat -> colors.heroMuted
        }
    } else {
        when (tone) {
            DeltaTone.Up -> colors.up
            DeltaTone.Down -> colors.down
            DeltaTone.Flat -> colors.muted
        }
    }
}

/** A signed percentage, with the typographic minus (`−`) the design uses. */
@Composable
fun DeltaLabel(
    pct: Double?,
    locale: AppLocale,
    modifier: Modifier = Modifier,
    style: TextStyle = PairwiseType.Delta,
    onHero: Boolean = false,
) {
    Text(
        text = formatDelta(pct, locale),
        style = style,
        color = deltaColor(deltaTone(pct), onHero),
        modifier = modifier,
    )
}
