package uk.org.tomek.talary.ui.components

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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uk.org.tomek.talary.ui.theme.LocalTalaryColors
import uk.org.tomek.talary.ui.theme.TalaryIcons
import uk.org.tomek.talary.ui.theme.TalaryTheme
import uk.org.tomek.talary.ui.theme.TalaryType

/** Search box matching the prototype's 44dp field with a leading magnifier. */
@Composable
fun TalarySearchField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalTalaryColors.current
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    val borderColor = if (focused) colors.accent else colors.line

    Column(modifier) {
        Text(
            text = label.uppercase(),
            style = TalaryType.FieldLabel,
            color = colors.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TalaryType.SearchInput.copy(color = colors.ink),
            cursorBrush = SolidColor(colors.accent),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .semantics { contentDescription = label }
                .onFocusChanged { focused = it.isFocused }
                .border(1.dp, borderColor, shape)
                .background(colors.surface, shape),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 13.dp, end = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = TalaryIcons.Search,
                        contentDescription = null,
                        tint = colors.faint,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(9.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = TalaryType.SearchInput,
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
private fun TalarySearchFieldPreview() {
    TalaryTheme {
        Surface(color = LocalTalaryColors.current.background) {
            var text by remember { mutableStateOf("") }
            Column(
                modifier = Modifier.padding(16.dp),
            ) {
                TalarySearchField(
                    value = text,
                    onValueChange = { text = it },
                    label = "Currency",
                    placeholder = "Search currencies...",
                )
                Spacer(modifier = Modifier.height(16.dp))
                TalarySearchField(
                    value = "USD",
                    onValueChange = {},
                    label = "Currency",
                    placeholder = "Search currencies...",
                )
            }
        }
    }
}
