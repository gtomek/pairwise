package uk.org.tomek.pairwise.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class PairwiseThemeTest {

    @Test
    fun darkThemeUsesTheAuthoredPaletteAndMatchingMaterialRoles() = runComposeUiTest {
        var colors: PairwiseColors? = null
        var scheme: ColorScheme? = null

        setContent {
            PairwiseTheme(darkTheme = true) {
                colors = LocalPairwiseColors.current
                scheme = MaterialTheme.colorScheme
            }
        }

        runOnIdle {
            assertEquals(DarkPairwiseColors, colors)
            assertEquals(Color(0xFF0B0F10), colors?.background)
            assertEquals(Color(0xFFEEF2EE), colors?.heroText)
            assertEquals(Color(0xFF8D9CFF), scheme?.primary)
            assertEquals(Color(0xFF0B0F10), scheme?.onPrimary)
            assertEquals(Color(0xFF151C1E), scheme?.surface)
            assertEquals(Color(0xFFEEF2EE), scheme?.onSurface)
            assertEquals(DarkPairwiseColors.controlBorder, scheme?.outline)
            assertEquals(DarkPairwiseColors.line, scheme?.outlineVariant)
        }
    }

    @Test
    fun recomposesWhenTheResolvedDarkThemeChanges() = runComposeUiTest {
        var dark by mutableStateOf(false)
        var colors: PairwiseColors? = null

        setContent {
            PairwiseTheme(darkTheme = dark) {
                colors = LocalPairwiseColors.current
            }
        }

        runOnIdle {
            assertEquals(LightPairwiseColors, colors)
        }

        runOnIdle {
            dark = true
        }

        runOnIdle {
            assertEquals(DarkPairwiseColors, colors)
        }
    }
}
