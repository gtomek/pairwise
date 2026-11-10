package uk.org.tomek.talary.ui.rates

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.talary.resources.Res
import uk.org.tomek.talary.resources.rates_picker_empty
import uk.org.tomek.talary.resources.rates_picker_search
import uk.org.tomek.talary.resources.rates_picker_title
import uk.org.tomek.talary.ui.rates.model.CurrencyOption
import uk.org.tomek.talary.ui.theme.TalaryTheme

/**
 * Searchable currency picker.
 *
 * Frankfurter exposes hundreds of currencies and assets, so a chip row would be
 * impractical. A searchable sheet keeps the screen usable on phones and desktop.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyPickerSheet(
    currencies: List<CurrencyOption>,
    selectedCode: String,
    onSelected: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        CurrencyPickerContent(
            currencies = currencies,
            selectedCode = selectedCode,
            onSelected = onSelected,
            modifier = Modifier.fillMaxHeight(0.9f),
        )
    }
}

/**
 * Sheet body, split out so it can be previewed without the surrounding modal dialog.
 */
@Composable
private fun CurrencyPickerContent(
    currencies: List<CurrencyOption>,
    selectedCode: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }

    val filtered = remember(currencies, query) {
        val term = query.trim()
        if (term.isEmpty()) {
            currencies
        } else {
            currencies.filter { option ->
                option.code.contains(term, ignoreCase = true) ||
                    option.name.contains(term, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth(),
    ) {
        Text(
            text = stringResource(Res.string.rates_picker_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            placeholder = { Text(stringResource(Res.string.rates_picker_search)) },
            singleLine = true,
        )

        if (filtered.isEmpty()) {
            Text(
                text = stringResource(Res.string.rates_picker_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(filtered, key = { it.code }) { option ->
                    CurrencyRow(
                        option = option,
                        selected = option.code == selectedCode,
                        onClick = { onSelected(option.code) },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
private fun CurrencyRow(
    option: CurrencyOption,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(
                text = option.code,
                style = MaterialTheme.typography.bodyLarge,
            )
            if (option.name != option.code) {
                Text(
                    text = option.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(name = "Light Mode")
@Composable
private fun CurrencyPickerSheetPreview() {
    TalaryTheme(darkTheme = false) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
        ) {
            CurrencyPickerContent(
                currencies = listOf(
                    CurrencyOption(code = "PLN", name = "Polish Złoty"),
                    CurrencyOption(code = "EUR", name = "Euro"),
                    CurrencyOption(code = "GBP", name = "British Pound"),
                    CurrencyOption(code = "USD", name = "United States Dollar"),
                ),
                selectedCode = "PLN",
                onSelected = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(560.dp),
            )
        }
    }
}

@Preview(name = "Dark Mode")
@Composable
private fun CurrencyPickerSheetDarkPreview() {
    TalaryTheme(darkTheme = true) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
        ) {
            CurrencyPickerContent(
                currencies = listOf(
                    CurrencyOption(code = "PLN", name = "Polish Złoty"),
                    CurrencyOption(code = "EUR", name = "Euro"),
                    CurrencyOption(code = "GBP", name = "British Pound"),
                    CurrencyOption(code = "USD", name = "United States Dollar"),
                ),
                selectedCode = "EUR",
                onSelected = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(560.dp),
            )
        }
    }
}
