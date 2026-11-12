package uk.org.tomek.pairwise.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme

/**
 * How much horizontal room the window has, using the Material 3 window size class cut-offs.
 *
 * The thresholds match `WindowWidthSizeClass` so the app can switch to
 * `androidx.compose.material3.adaptive` later without re-measuring anything.
 */
enum class PairwiseWidthClass { Compact, Medium, Expanded }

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
fun PairwiseAppFrame(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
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

@Preview(name = "Pairwise App Frame")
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
