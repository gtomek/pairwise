package uk.org.tomek.talary.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import uk.org.tomek.talary.ui.format.AppLocale
import uk.org.tomek.talary.ui.format.formatDelta
import uk.org.tomek.talary.ui.theme.LocalTalaryColors
import uk.org.tomek.talary.ui.theme.TalaryType

enum class DeltaTone { Up, Down, Flat }

fun deltaTone(pct: Double?): DeltaTone = when {
    pct == null || !pct.isFinite() -> DeltaTone.Flat
    pct > 0.0005 -> DeltaTone.Up
    pct < -0.0005 -> DeltaTone.Down
    else -> DeltaTone.Flat
}

@Composable
fun deltaColor(tone: DeltaTone, onHero: Boolean = false) = LocalTalaryColors.current.let { colors ->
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
    style: TextStyle = TalaryType.Delta,
    onHero: Boolean = false,
) {
    Text(
        text = formatDelta(pct, locale),
        style = style,
        color = deltaColor(deltaTone(pct), onHero),
        modifier = modifier,
    )
}
