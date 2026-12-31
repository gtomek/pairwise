package uk.org.tomek.pairwise.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.resources.Res
import uk.org.tomek.pairwise.resources.app_name
import uk.org.tomek.pairwise.resources.app_subtitle
import uk.org.tomek.pairwise.resources.common_back
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseIcons
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import uk.org.tomek.pairwise.ui.theme.PairwiseType

/** Brand mark, wordmark and subtitle shown on the rates screen. */
@Composable
fun PairwiseBrand(modifier: Modifier = Modifier) {
    val colors = LocalPairwiseColors.current

    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(colors.accent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = PairwiseIcons.Swap,
                contentDescription = null,
                tint = colors.onAccent,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f, fill = false)) {
            Text(
                text = stringResource(Res.string.app_name),
                style = PairwiseType.BrandName,
                color = colors.ink,
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = stringResource(Res.string.app_subtitle).uppercase(),
                style = PairwiseType.BrandSubtitle,
                color = colors.muted,
            )
        }
    }
}

/** Round 48dp icon action used in the app bars and sheet headers. */
@Composable
fun BarIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    toggleState: Boolean? = null,
    enabled: Boolean = true,
    busy: Boolean = false,
    stateDescription: String? = null,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPairwiseColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    var focused by remember { mutableStateOf(false) }
    val background = when {
        pressed -> colors.barButtonPressed
        hovered || focused -> colors.barButtonHover
        else -> Color.Transparent
    }
    val focusRing = if (focused) {
        Modifier.border(2.dp, colors.accent, CircleShape)
    } else {
        Modifier
    }
    val toggleSemantics = if (toggleState != null) {
        Modifier.semantics { toggleableState = ToggleableState(toggleState) }
    } else {
        Modifier
    }
    val stateSemantics = if (stateDescription != null) {
        Modifier.semantics { this.stateDescription = stateDescription }
    } else {
        Modifier
    }

    IconButton(
        onClick = onClick,
        modifier = modifier
            .onFocusChanged { focused = it.isFocused }
            .background(background, CircleShape)
            .then(focusRing)
            .then(toggleSemantics)
            .then(stateSemantics)
            .semantics { this.contentDescription = contentDescription },
        enabled = enabled,
        interactionSource = interactionSource,
    ) {
        if (busy) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp).clearAndSetSemantics {},
                color = if (enabled) colors.inkSecondary else colors.muted,
                strokeWidth = 2.dp,
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) colors.inkSecondary else colors.muted,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/** Dark pill showing `EUR → CHF`; opens the pair sheet. */
@Composable
fun PairPill(pair: CurrencyPair, onClick: () -> Unit, contentDescription: String, modifier: Modifier = Modifier) {
    val colors = LocalPairwiseColors.current
    val shape = RoundedCornerShape(999.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val background = when {
        pressed -> colors.pairPillPressed
        hovered -> colors.pairPillHover
        else -> colors.pairPillBackground
    }
    val pairText = "${pair.base} \u2192 ${pair.quote}"

    Box(
        // The design draws a 36dp pill; the tap target is the 48dp box around it.
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { this.contentDescription = "$pairText, $contentDescription" }
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 36.dp)
                .clip(shape)
                .scale(if (pressed) 0.97f else 1f)
                .background(background)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = pairText,
                style = PairwiseType.Meta.copy(fontSize = 12.sp, letterSpacing = 0.03.em),
                color = colors.pairPillText,
                maxLines = 1,
            )
            Icon(
                imageVector = PairwiseIcons.ChevronDown,
                contentDescription = null,
                tint = colors.pairPillChevron,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

/** Shared app bar for the rates screen. */
@Composable
fun RatesAppBar(
    pair: CurrencyPair,
    onSwap: () -> Unit,
    onOpenPair: () -> Unit,
    onRefresh: () -> Unit,
    swapLabel: String,
    pairLabel: String,
    refreshLabel: String,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    themeLabel: String,
    isBusy: Boolean,
    refreshStateLabel: String?,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp),
    ) {
        val compact = maxWidth < 380.dp || LocalDensity.current.fontScale > 1.3f
        if (compact) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
            ) {
                PairwiseBrand(modifier = Modifier.fillMaxWidth())
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.End),
                ) {
                    BarIconButton(
                        icon = PairwiseIcons.Refresh,
                        contentDescription = refreshLabel,
                        onClick = onRefresh,
                        enabled = !isBusy,
                        busy = isBusy,
                        stateDescription = refreshStateLabel,
                        modifier = Modifier.testTag(TestTags.RATES_REFRESH),
                    )
                    BarIconButton(
                        icon = PairwiseIcons.Moon,
                        contentDescription = themeLabel,
                        onClick = onToggleTheme,
                        toggleState = darkTheme,
                        modifier = Modifier.testTag(TestTags.RATES_THEME),
                    )
                    BarIconButton(
                        icon = PairwiseIcons.Swap,
                        contentDescription = swapLabel,
                        onClick = onSwap,
                        modifier = Modifier.testTag(TestTags.RATES_SWAP),
                    )
                    PairPill(
                        pair = pair,
                        onClick = onOpenPair,
                        contentDescription = pairLabel,
                        modifier = Modifier.testTag(TestTags.RATES_PAIR),
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .padding(start = 16.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PairwiseBrand(modifier = Modifier.weight(1f))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    BarIconButton(
                        icon = PairwiseIcons.Refresh,
                        contentDescription = refreshLabel,
                        onClick = onRefresh,
                        enabled = !isBusy,
                        busy = isBusy,
                        stateDescription = refreshStateLabel,
                        modifier = Modifier.testTag(TestTags.RATES_REFRESH),
                    )
                    BarIconButton(
                        icon = PairwiseIcons.Moon,
                        contentDescription = themeLabel,
                        onClick = onToggleTheme,
                        toggleState = darkTheme,
                        modifier = Modifier.testTag(TestTags.RATES_THEME),
                    )
                    BarIconButton(
                        icon = PairwiseIcons.Swap,
                        contentDescription = swapLabel,
                        onClick = onSwap,
                        modifier = Modifier.testTag(TestTags.RATES_SWAP),
                    )
                    PairPill(
                        pair = pair,
                        onClick = onOpenPair,
                        contentDescription = pairLabel,
                        modifier = Modifier.testTag(TestTags.RATES_PAIR),
                    )
                }
            }
        }
    }
}

/** Back affordance for the detail screen: chevron plus the screen it returns to. */
@Composable
fun BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = stringResource(Res.string.common_back),
) {
    val colors = LocalPairwiseColors.current

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(999.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = PairwiseIcons.ChevronLeft,
            contentDescription = null,
            tint = colors.ink,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(2.dp))
        Text(text = label, style = PairwiseType.Button, color = colors.ink)
    }
}

/** App bar for the detail screen: back on the left, swap and pair pill on the right. */
@Composable
fun DetailAppBar(
    pair: CurrencyPair,
    onBack: (() -> Unit)?,
    onSwap: () -> Unit,
    onOpenPair: () -> Unit,
    backLabel: String,
    swapLabel: String,
    pairLabel: String,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp),
    ) {
        val compact = maxWidth < 380.dp || LocalDensity.current.fontScale > 1.3f
        if (compact) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 4.dp),
            ) {
                if (onBack != null) {
                    BackButton(
                        onClick = onBack,
                        label = backLabel,
                        modifier = Modifier.testTag(TestTags.DETAIL_BACK),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = if (onBack != null) 4.dp else 0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.End),
                ) {
                    BarIconButton(
                        icon = PairwiseIcons.Swap,
                        contentDescription = swapLabel,
                        onClick = onSwap,
                        modifier = Modifier.testTag(TestTags.DETAIL_SWAP),
                    )
                    PairPill(
                        pair = pair,
                        onClick = onOpenPair,
                        contentDescription = pairLabel,
                        modifier = Modifier.testTag(TestTags.DETAIL_PAIR),
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .padding(start = 8.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (onBack != null) {
                    Arrangement.SpaceBetween
                } else {
                    Arrangement.End
                },
            ) {
                if (onBack != null) {
                    BackButton(
                        onClick = onBack,
                        label = backLabel,
                        modifier = Modifier.testTag(TestTags.DETAIL_BACK),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    BarIconButton(
                        icon = PairwiseIcons.Swap,
                        contentDescription = swapLabel,
                        onClick = onSwap,
                        modifier = Modifier.testTag(TestTags.DETAIL_SWAP),
                    )
                    PairPill(
                        pair = pair,
                        onClick = onOpenPair,
                        contentDescription = pairLabel,
                        modifier = Modifier.testTag(TestTags.DETAIL_PAIR),
                    )
                }
            }
        }
    }
}

@Preview(name = "Pair Pill")
@PreviewFontScale
@Composable
private fun PairPillPreview() {
    PairwiseTheme {
        Surface(color = LocalPairwiseColors.current.background) {
            Box(modifier = Modifier.padding(16.dp)) {
                PairPill(
                    pair = CurrencyPair("EUR", "CHF"),
                    onClick = {},
                    contentDescription = "Change currency pair",
                )
            }
        }
    }
}

@Preview(name = "Pairwise Brand")
@Composable
private fun PairwiseBrandPreview() {
    PairwiseTheme {
        Surface(color = LocalPairwiseColors.current.background) {
            Box(modifier = Modifier.padding(16.dp)) {
                PairwiseBrand()
            }
        }
    }
}

@Preview(name = "Back Button")
@Composable
private fun BackButtonPreview() {
    PairwiseTheme {
        Surface(color = LocalPairwiseColors.current.background) {
            Box(modifier = Modifier.padding(16.dp)) {
                BackButton(onClick = {})
            }
        }
    }
}

@Preview(name = "Detail App Bar")
@Composable
private fun DetailAppBarPreview() {
    PairwiseTheme {
        Surface(color = LocalPairwiseColors.current.background) {
            DetailAppBar(
                pair = CurrencyPair("EUR", "CHF"),
                onBack = {},
                onSwap = {},
                onOpenPair = {},
                backLabel = "Rates",
                swapLabel = "Swap from and to currencies",
                pairLabel = "Open currency pair",
            )
        }
    }
}
