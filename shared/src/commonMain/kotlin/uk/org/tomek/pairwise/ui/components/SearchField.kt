package uk.org.tomek.pairwise.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseIcons
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import uk.org.tomek.pairwise.ui.theme.PairwiseType

/** Search box matching the prototype's 44dp field with a leading magnifier. */
@Composable
fun PairwiseSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String? = null,
) {
    val colors = LocalPairwiseColors.current
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    val borderColor = if (focused) colors.accent else colors.line
    val textState = rememberBridgedTextFieldState(value, onValueChange)

    Column(modifier) {
        Text(
            text = label.uppercase(),
            style = PairwiseType.FieldLabel,
            color = colors.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        BasicTextField(
            state = textState,
            lineLimits = TextFieldLineLimits.SingleLine,
            textStyle = PairwiseType.SearchInput.copy(color = colors.ink),
            cursorBrush = SolidColor(colors.accent),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
                .semantics { contentDescription = label }
                .onFocusChanged { focused = it.isFocused }
                .then(
                    if (focused) {
                        Modifier.shadow(
                            elevation = 4.dp,
                            shape = shape,
                            clip = false,
                            ambientColor = colors.focusGlow,
                            spotColor = colors.focusGlow,
                        )
                    } else {
                        Modifier
                    },
                )
                .border(1.dp, borderColor, shape)
                .background(colors.surface, shape),
            decorator = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 13.dp, end = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = PairwiseIcons.Search,
                        contentDescription = null,
                        tint = colors.faint,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(9.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (textState.text.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = PairwiseType.SearchInput,
                                color = colors.faint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        innerTextField()
                    }
                }
            },
        )
    }
}

@Preview(name = "Search Field")
@Composable
private fun PairwiseSearchFieldPreview() {
    PairwiseTheme {
        Surface(color = LocalPairwiseColors.current.background) {
            var text by remember { mutableStateOf("") }
            Column(
                modifier = Modifier.padding(16.dp),
            ) {
                PairwiseSearchField(
                    value = text,
                    onValueChange = { text = it },
                    label = "Currency",
                    placeholder = "Search currencies...",
                )
                Spacer(modifier = Modifier.height(16.dp))
                PairwiseSearchField(
                    value = "USD",
                    onValueChange = {},
                    label = "Currency",
                    placeholder = "Search currencies...",
                )
            }
        }
    }
}
