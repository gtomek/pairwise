package uk.org.tomek.pairwise.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseType

@Composable
internal fun PeriodControl(selected: ChartPeriod, onSelect: (ChartPeriod) -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalPairwiseColors.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Keep the short visual track while the selectable cells extend to a 48dp touch target.
        Box(
            modifier = Modifier
                .matchParentSize()
                .heightIn(min = 42.dp)
                .padding(vertical = 3.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.controlTrack)
                .border(1.dp, colors.controlBorder, RoundedCornerShape(12.dp)),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 3.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChartPeriod.entries.forEach { period ->
                val active = period == selected
                val shape = RoundedCornerShape(9.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(min = 48.dp)
                        .heightIn(min = 48.dp)
                        .testTag(TestTags.detailPeriod(period))
                        .selectable(
                            selected = active,
                            onClick = { onSelect(period) },
                            role = Role.Tab,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 36.dp)
                            .then(
                                if (active) {
                                    Modifier.shadow(
                                        elevation = 1.dp,
                                        shape = shape,
                                        ambientColor = colors.controlShadow,
                                        spotColor = colors.controlShadow,
                                    )
                                } else {
                                    Modifier
                                },
                            )
                            .clip(shape)
                            .background(if (active) colors.controlSelected else colors.controlTrack)
                            .then(if (active) Modifier.border(1.dp, colors.accent, shape) else Modifier)
                            .padding(horizontal = 2.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = period.label(),
                            style = PairwiseType.Meta.copy(
                                fontSize = 11.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                            color = if (active) colors.ink else colors.muted,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

private fun ChartPeriod.label(): String = when (this) {
    ChartPeriod.W1 -> "1W"
    ChartPeriod.M1 -> "1M"
    ChartPeriod.M3 -> "3M"
    ChartPeriod.Y1 -> "1Y"
    ChartPeriod.Y5 -> "5Y"
}

@Preview(name = "Period Control", widthDp = 420)
@PreviewFontScale
@Composable
private fun PeriodControlPreview() {
    DetailPreviewScaffold {
        PeriodControl(selected = ChartPeriod.M1, onSelect = {})
    }
}
