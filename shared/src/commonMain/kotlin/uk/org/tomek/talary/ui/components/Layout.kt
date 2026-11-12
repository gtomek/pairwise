package uk.org.tomek.talary.ui.components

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
import uk.org.tomek.talary.ui.theme.LocalTalaryColors
import uk.org.tomek.talary.ui.theme.TalaryTheme

/**
 * How much horizontal room the window has, using the Material 3 window size class cut-offs.
 *
 * The thresholds match `WindowWidthSizeClass` so the app can switch to
 * `androidx.compose.material3.adaptive` later without re-measuring anything.
 */
enum class TalaryWidthClass { Compact, Medium, Expanded }

private val CompactMaxWidth = 520.dp
private val MediumMaxWidth = 720.dp
private val MediumMinWidth = 600.dp
private val ExpandedMinWidth = 840.dp
private val WideMaxWidth = 1080.dp

/**
 * The width class of the window hosting this composition.
 *
 * Provided by [TalaryAppFrame]. Defaults to [TalaryWidthClass.Compact] so previews and
 * tests render the phone layout unless they say otherwise.
 */
val LocalTalaryWidthClass = staticCompositionLocalOf { TalaryWidthClass.Compact }

/**
 * Centres the app content and caps its width, widening the cap as the window grows so
 * tablets, foldables and desktop windows are not stuck in a phone-width strip.
 *
 * Compact windows keep the design's 520dp phone column, medium windows get a 720dp column,
 * and expanded windows open up to 1080dp, which is where the rates screen switches to its
 * two-pane layout.
 */
@Composable
fun TalaryAppFrame(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = LocalTalaryColors.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        val widthClass = when {
            maxWidth >= ExpandedMinWidth -> TalaryWidthClass.Expanded
            maxWidth >= MediumMinWidth -> TalaryWidthClass.Medium
            else -> TalaryWidthClass.Compact
        }
        val maxContentWidth = when (widthClass) {
            TalaryWidthClass.Compact -> CompactMaxWidth
            TalaryWidthClass.Medium -> MediumMaxWidth
            TalaryWidthClass.Expanded -> WideMaxWidth
        }

        CompositionLocalProvider(LocalTalaryWidthClass provides widthClass) {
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

@Preview(name = "Talary App Frame")
@Composable
private fun TalaryAppFramePreview() {
    TalaryTheme {
        TalaryAppFrame {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "App Frame (${LocalTalaryWidthClass.current})",
                    color = LocalTalaryColors.current.ink,
                )
            }
        }
    }
}
