package uk.org.tomek.pairwise.widget

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.WidgetCurrencies
import uk.org.tomek.pairwise.domain.model.WidgetCurrency
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import uk.org.tomek.pairwise.ui.theme.PairwiseType

/**
 * The launcher opens this screen when a widget is added or reconfigured.
 *
 * It deliberately uses the same colours and type tokens as the app, but keeps the flow to a
 * single screen so it feels like part of the widget rather than a second application.
 */
@Composable
internal fun WidgetConfigScreen(
    initialPair: CurrencyPair,
    currencies: List<WidgetCurrency>,
    onCancel: () -> Unit,
    onSave: (CurrencyPair) -> Unit,
) {
    val colors = LocalPairwiseColors.current
    var base by rememberSaveable { mutableStateOf(initialPair.base) }
    var quote by rememberSaveable { mutableStateOf(initialPair.quote) }

    Surface(color = colors.background, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = stringResource(R.string.widget_config_title),
                        style = PairwiseType.SheetTitle,
                        color = colors.ink,
                    )
                    Text(
                        text = stringResource(R.string.widget_config_note),
                        style = PairwiseType.Body,
                        color = colors.muted,
                    )
                }

                CurrencyPicker(
                    label = stringResource(R.string.widget_config_from),
                    selected = base,
                    currencies = currencies,
                    onSelect = { base = it },
                    testTag = WidgetTestTags.FROM_PICKER,
                )
                CurrencyPicker(
                    label = stringResource(R.string.widget_config_to),
                    selected = quote,
                    currencies = currencies,
                    onSelect = { quote = it },
                    testTag = WidgetTestTags.TO_PICKER,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onCancel,
                    modifier = Modifier.testTag(WidgetTestTags.CANCEL),
                ) {
                    Text(
                        text = stringResource(R.string.widget_config_cancel),
                        style = PairwiseType.Button,
                    )
                }
                Button(
                    onClick = { onSave(CurrencyPair(base, quote)) },
                    modifier = Modifier.testTag(WidgetTestTags.SAVE),
                ) {
                    Text(
                        text = stringResource(R.string.widget_config_save),
                        style = PairwiseType.Button,
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrencyPicker(
    label: String,
    selected: String,
    currencies: List<WidgetCurrency>,
    onSelect: (String) -> Unit,
    testTag: String,
) {
    val colors = LocalPairwiseColors.current
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label.uppercase(),
            style = PairwiseType.FieldLabel,
            color = colors.muted,
        )
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.line, RoundedCornerShape(12.dp))
                    .testTag(testTag)
                    .clickable { expanded = true }
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CurrencyFlag(code = selected)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selected,
                        style = PairwiseType.Code,
                        color = colors.ink,
                    )
                    Text(
                        text = WidgetCurrencies.name(selected),
                        style = PairwiseType.CurrencyName,
                        color = colors.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(text = "▾", style = PairwiseType.Body, color = colors.faint)
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 360.dp),
            ) {
                currencies.forEach { currency ->
                    DropdownMenuItem(
                        modifier = Modifier.testTag(WidgetTestTags.currency(currency.code)),
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CurrencyFlag(code = currency.code)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = currency.code,
                                    style = PairwiseType.Code,
                                    color = colors.ink,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = currency.name,
                                    style = PairwiseType.CurrencyName,
                                    color = colors.muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        },
                        onClick = {
                            onSelect(currency.code)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrencyFlag(code: String) {
    Image(
        painter = painterResource(WidgetFlags.resourceFor(code)),
        contentDescription = code,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(width = 30.dp, height = 20.dp)
            .clip(RoundedCornerShape(3.dp)),
    )
}

@Preview
@Composable
private fun WidgetConfigScreenPreview() {
    PairwiseTheme {
        WidgetConfigScreen(
            initialPair = CurrencyPair("EUR", "GBP"),
            currencies = WidgetCurrencies.all,
            onCancel = {},
            onSave = {},
        )
    }
}
