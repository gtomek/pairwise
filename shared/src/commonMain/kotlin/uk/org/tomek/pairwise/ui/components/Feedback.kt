package uk.org.tomek.pairwise.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.pairwise.domain.rates.RatesError
import uk.org.tomek.pairwise.resources.Res
import uk.org.tomek.pairwise.resources.common_retry
import uk.org.tomek.pairwise.resources.rates_error_generic
import uk.org.tomek.pairwise.resources.rates_error_http
import uk.org.tomek.pairwise.resources.rates_error_network
import uk.org.tomek.pairwise.resources.rates_error_not_found
import uk.org.tomek.pairwise.resources.rates_source_prefix
import uk.org.tomek.pairwise.resources.rates_source_suffix
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseType

/** Localizes a typed rates failure; no display text is stored in the domain layer. */
@Composable
fun RatesError.message(): String = when (this) {
    RatesError.Network -> stringResource(Res.string.rates_error_network)
    RatesError.NotFound -> stringResource(Res.string.rates_error_not_found)
    is RatesError.Http -> stringResource(Res.string.rates_error_http, status)
    RatesError.Unknown -> stringResource(Res.string.rates_error_generic)
}

@Composable
fun InlineNote(
    text: String,
    modifier: Modifier = Modifier,
    mode: LiveRegionMode? = null,
    announceText: String? = text,
) {
    InlineNote(
        text = text,
        modifier = modifier,
        mode = mode,
        announceText = announceText,
        statusState = null,
    )
}

@Composable
internal fun InlineNote(
    text: String,
    modifier: Modifier,
    mode: LiveRegionMode?,
    announceText: String?,
    statusState: LiveStatusState?,
) {
    val colors = LocalPairwiseColors.current
    LiveStatusText(
        text = text,
        mode = mode,
        announceText = announceText,
        state = statusState,
        style = PairwiseType.Body,
        color = colors.muted,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 18.dp),
    )
}

@Composable
fun InlineError(
    title: String,
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    retryTestTag: String? = null,
    messageTestTag: String? = null,
) {
    InlineError(
        title = title,
        message = message,
        onRetry = onRetry,
        modifier = modifier,
        retryTestTag = retryTestTag,
        messageTestTag = messageTestTag,
        statusState = null,
    )
}

@Composable
internal fun InlineError(
    title: String,
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier,
    retryTestTag: String?,
    messageTestTag: String?,
    statusState: LiveStatusState?,
) {
    val colors = LocalPairwiseColors.current
    val shape = RoundedCornerShape(12.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .background(colors.errorSurface, shape)
            .border(1.dp, colors.errorBorder, shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(text = title, style = PairwiseType.Body.copy(fontWeight = FontWeight.SemiBold), color = colors.down)
        LiveStatusText(
            text = message,
            mode = LiveRegionMode.Assertive,
            state = statusState,
            style = PairwiseType.Body,
            color = colors.errorMessage,
            modifier = if (messageTestTag != null) Modifier.testTag(messageTestTag) else Modifier,
        )
        TextButton(
            onClick = onRetry,
            modifier = Modifier
                .heightIn(min = 44.dp)
                .then(if (retryTestTag != null) Modifier.testTag(retryTestTag) else Modifier),
        ) {
            Text(
                text = stringResource(Res.string.common_retry),
                style = PairwiseType.Button.copy(textDecoration = TextDecoration.Underline),
                color = colors.accent,
            )
        }
    }
}

/** Six pulsing bars standing in for the rates list. */
@Composable
fun ListSkeleton(modifier: Modifier = Modifier, rows: Int = 6, pulse: () -> Float = { 1f }) {
    val colors = LocalPairwiseColors.current
    val shape = RoundedCornerShape(9.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        repeat(rows) { index ->
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    // Read inside graphicsLayer so an animating pulse redraws without
                    // recomposing the skeleton.
                    .graphicsLayer {
                        alpha = if (index % 2 == 0) pulse() else (pulse() + 1f) / 2f
                    }
                    .background(colors.skeleton, shape),
            )
        }
    }
}

@Composable
fun SourceNote(modifier: Modifier = Modifier) {
    val colors = LocalPairwiseColors.current
    val prefix = stringResource(Res.string.rates_source_prefix).trimEnd()
    val suffix = stringResource(Res.string.rates_source_suffix)

    Text(
        text = buildAnnotatedString {
            append(prefix)
            append(' ')
            withStyle(
                SpanStyle(
                    color = colors.inkSecondary,
                    textDecoration = TextDecoration.Underline,
                ),
            ) {
                append("Frankfurter")
            }
            append(suffix)
        },
        style = PairwiseType.BodySmall,
        color = colors.muted,
        modifier = modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 22.dp),
    )
}
