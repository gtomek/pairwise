package uk.org.tomek.pairwise.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import uk.org.tomek.pairwise.ui.theme.PairwiseType

private val CompactMaxWidth = 520.dp
private val MediumMaxWidth = 720.dp
private val MediumMinWidth = 600.dp
private val ExpandedMinWidth = 840.dp
private val WideMaxWidth = 1080.dp

/**
 * The width class of the window hosting this composition.
 *
 * Provided by [PairwiseAppFrame]. Defaults to [PairwiseWidthClass.Compact] so previews and
 * tests render the phone layout unless they say otherwise.
 */
val LocalPairwiseWidthClass = staticCompositionLocalOf { PairwiseWidthClass.Compact }

/**
 * Centres the app content and caps its width, widening the cap as the window grows so
 * tablets, foldables and desktop windows are not stuck in a phone-width strip.
 *
 * Compact windows keep the design's 520dp phone column, medium windows get a 720dp column,
 * and expanded windows open up to 1080dp, which is where the rates screen switches to its
 * two-pane layout.
 */
@Composable
fun PairwiseAppFrame(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = LocalPairwiseColors.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        val widthClass = when {
            maxWidth >= ExpandedMinWidth -> PairwiseWidthClass.Expanded
            maxWidth >= MediumMinWidth -> PairwiseWidthClass.Medium
            else -> PairwiseWidthClass.Compact
        }
        val maxContentWidth = when (widthClass) {
            PairwiseWidthClass.Compact -> CompactMaxWidth
            PairwiseWidthClass.Medium -> MediumMaxWidth
            PairwiseWidthClass.Expanded -> WideMaxWidth
        }

        CompositionLocalProvider(LocalPairwiseWidthClass provides widthClass) {
            Box(
                modifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .fillMaxSize(),
            ) {
                content()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SectionHeader(title: String, note: String?, modifier: Modifier = Modifier) {
    val colors = LocalPairwiseColors.current

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.Bottom,
    ) {
        Text(text = title, style = PairwiseType.ChartTitle, color = colors.ink)
        if (note != null) {
            Text(
                text = note.uppercase(),
                style = PairwiseType.SectionNote,
                color = colors.muted,
            )
        }
    }
}

/** One quarter of the 2×2 statistics block. */
@Composable
fun StatCell(
    label: String,
    value: String,
    note: String,
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
) {
    val colors = LocalPairwiseColors.current

    Column(
        modifier = modifier.padding(vertical = 12.dp),
        horizontalAlignment = horizontalAlignment,
    ) {
        Text(text = label.uppercase(), style = PairwiseType.StatLabel, color = colors.muted)
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = PairwiseType.StatValue,
            color = colors.ink,
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(
                minFontSize = 9.sp,
                maxFontSize = 14.sp,
                stepSize = 0.5.sp,
            ),
        )
        Spacer(Modifier.height(1.dp))
        Text(
            text = note,
            style = PairwiseType.StatNote,
            color = colors.muted,
        )
    }
}

@Preview(name = "Pairwise App Frame")
@PreviewFontScale(1f)
@Composable
private fun PairwiseAppFramePreview() {
    PairwiseTheme {
        PairwiseAppFrame {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "App Frame (${LocalPairwiseWidthClass.current})",
                    color = LocalPairwiseColors.current.ink,
                )
            }
        }
    }
}

@Preview(name = "Section Header")
@PreviewFontScale(1f)
@Composable
private fun SectionHeaderPreview() {
    PairwiseTheme {
        Box(modifier = Modifier.background(LocalPairwiseColors.current.background).padding(16.dp)) {
            SectionHeader(title = "Convert", note = "Latest rate")
        }
    }
}

@Preview(name = "Stat Cell")
@PreviewFontScale(1f)
@Composable
private fun StatCellPreview() {
    PairwiseTheme {
        Box(modifier = Modifier.background(LocalPairwiseColors.current.background).padding(16.dp)) {
            StatCell(label = "High", value = "1.1234", note = "6 Nov 2026")
        }
    }
}
