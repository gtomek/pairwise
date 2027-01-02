package uk.org.tomek.pairwise.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.pairwise.resources.Res
import uk.org.tomek.pairwise.resources.convert_amount_in
import uk.org.tomek.pairwise.resources.convert_empty
import uk.org.tomek.pairwise.resources.convert_invalid
import uk.org.tomek.pairwise.resources.convert_latest_rate
import uk.org.tomek.pairwise.resources.convert_title
import uk.org.tomek.pairwise.ui.components.LiveStatusState
import uk.org.tomek.pairwise.ui.components.LiveStatusText
import uk.org.tomek.pairwise.ui.components.SectionHeader
import uk.org.tomek.pairwise.ui.components.rememberBridgedTextFieldState
import uk.org.tomek.pairwise.ui.format.AppLocale
import uk.org.tomek.pairwise.ui.format.ParsedAmount
import uk.org.tomek.pairwise.ui.format.formatConverted
import uk.org.tomek.pairwise.ui.format.parseAmount
import uk.org.tomek.pairwise.ui.format.rememberAppLocale
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseType

/** Upper bound for the convert card; values above it are treated as a typo. */
private const val MAX_CONVERTIBLE_AMOUNT = 1e12

private fun convertibleAmount(amountText: String): Double? = (parseAmount(amountText) as? ParsedAmount.Valid)?.value
    ?.takeIf { it >= 0 && it <= MAX_CONVERTIBLE_AMOUNT }

@Composable
internal fun convertStatusMessage(amountText: String): String? = if (convertibleAmount(amountText) == null) {
    stringResource(
        if (amountText.isBlank()) Res.string.convert_empty else Res.string.convert_invalid,
    )
} else {
    null
}

@Composable
internal fun ConvertBlock(
    state: RateDetailUiState,
    locale: AppLocale,
    onAmountChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    statusState: LiveStatusState? = null,
) {
    val colors = LocalPairwiseColors.current
    val shape = RoundedCornerShape(16.dp)
    var focused by remember { mutableStateOf(false) }
    val amountFieldState = rememberBridgedTextFieldState(state.amount, onAmountChange)

    val amount = convertibleAmount(state.amount)
    val statusMessage = convertStatusMessage(state.amount)
    val valid = amount != null
    val amountLabel = stringResource(Res.string.convert_amount_in, state.pair.base)
    val rate = state.rate
    val converted = if (amount != null && rate != null) {
        amount * rate
    } else {
        null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.line, shape)
            .padding(start = 16.dp, end = 16.dp, top = 15.dp, bottom = 16.dp),
    ) {
        SectionHeader(
            title = stringResource(Res.string.convert_title),
            note = stringResource(Res.string.convert_latest_rate),
        )
        Spacer(Modifier.height(13.dp))
        Text(
            text = amountLabel.uppercase(),
            style = PairwiseType.FieldLabel,
            color = colors.muted,
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            BasicTextField(
                state = amountFieldState,
                lineLimits = TextFieldLineLimits.SingleLine,
                textStyle = PairwiseType.Amount.copy(
                    color = if (valid) colors.ink else colors.down,
                ),
                cursorBrush = SolidColor(colors.accent),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .weight(1f)
                    .testTag(TestTags.DETAIL_AMOUNT)
                    .semantics {
                        contentDescription = amountLabel
                        if (statusMessage != null) {
                            error(statusMessage)
                        }
                    }
                    .onFocusChanged { focused = it.isFocused },
            )
            Text(
                text = state.pair.base,
                style = PairwiseType.HeroUnit,
                color = colors.muted,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
        Spacer(Modifier.height(5.dp))
        HorizontalDivider(color = if (focused) colors.accent else colors.controlBorder)
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(text = "=", style = PairwiseType.Meta.copy(fontSize = 13.sp), color = colors.faint)
            Text(
                text = converted?.let { formatConverted(it, locale) } ?: "—",
                style = PairwiseType.Converted,
                color = colors.ink,
                maxLines = 1,
                softWrap = false,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 8.sp,
                    maxFontSize = 21.sp,
                    stepSize = 0.5.sp,
                ),
                modifier = Modifier.weight(1f, fill = false),
            )
            Text(
                text = state.pair.quote,
                style = PairwiseType.Meta.copy(fontSize = 10.5.sp),
                color = colors.muted,
            )
        }
        if (statusMessage != null) {
            Spacer(Modifier.height(7.dp))
            LiveStatusText(
                text = statusMessage,
                mode = LiveRegionMode.Assertive,
                state = statusState,
                style = PairwiseType.BodySmall,
                color = colors.down,
                modifier = Modifier.testTag(TestTags.DETAIL_CONVERT_STATUS),
            )
        }
    }
}

@Preview(name = "Convert Block", widthDp = 420)
@PreviewFontScale
@Composable
private fun ConvertBlockPreview() {
    DetailPreviewScaffold {
        ConvertBlock(
            state = previewDetailState(),
            locale = rememberAppLocale(),
            onAmountChange = {},
        )
    }
}

@Preview(name = "Convert Block – Invalid", widthDp = 420)
@PreviewFontScale
@Composable
private fun ConvertBlockInvalidPreview() {
    DetailPreviewScaffold {
        ConvertBlock(
            state = previewDetailState(amount = "1.2.3"),
            locale = rememberAppLocale(),
            onAmountChange = {},
        )
    }
}
