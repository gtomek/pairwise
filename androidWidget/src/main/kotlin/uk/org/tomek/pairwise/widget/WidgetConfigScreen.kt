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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.WidgetCurrencies
import uk.org.tomek.pairwise.domain.model.WidgetCurrency
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseIcons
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
    initialSettings: WidgetSettings,
    currencies: List<WidgetCurrency>,
    allowWeekChange: Boolean = true,
    onCancel: () -> Unit,
    onSave: (WidgetSettings) -> Unit,
) {
    val colors = LocalPairwiseColors.current
    var base by rememberSaveable { mutableStateOf(initialSettings.pair.base) }
    var quote by rememberSaveable { mutableStateOf(initialSettings.pair.quote) }
    var surfaceName by rememberSaveable { mutableStateOf(initialSettings.surface.name) }
    var themeName by rememberSaveable { mutableStateOf(initialSettings.theme.name) }
    var showWeekChange by rememberSaveable { mutableStateOf(initialSettings.showWeekChange) }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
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
                    IconButton(
                        onClick = {
                            val previousBase = base
                            base = quote
                            quote = previousBase
                        },
                        modifier = Modifier.testTag(WidgetTestTags.SWAP),
                    ) {
                        Icon(
                            imageVector = PairwiseIcons.Swap,
                            contentDescription = stringResource(R.string.widget_config_swap),
                            tint = colors.inkSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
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

                AppearanceSection(
                    surfaceName = surfaceName,
                    onSurface = { surfaceName = it },
                    themeName = themeName,
                    onTheme = { themeName = it },
                    showWeekChange = showWeekChange,
                    onShowWeekChange = { showWeekChange = it },
                    allowWeekChange = allowWeekChange,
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
                    onClick = {
                        onSave(
                            WidgetSettings(
                                pair = CurrencyPair(base, quote),
                                surface = WidgetSurface.valueOf(surfaceName),
                                theme = WidgetTheme.valueOf(themeName),
                                showWeekChange = allowWeekChange && showWeekChange,
                            ),
                        )
                    },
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
private fun AppearanceSection(
    surfaceName: String,
    onSurface: (String) -> Unit,
    themeName: String,
    onTheme: (String) -> Unit,
    showWeekChange: Boolean,
    onShowWeekChange: (Boolean) -> Unit,
    allowWeekChange: Boolean,
) {
    val colors = LocalPairwiseColors.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.widget_config_appearance).uppercase(),
            style = PairwiseType.FieldLabel,
            color = colors.muted,
        )

        FieldLabel(stringResource(R.string.widget_config_surface))
        OptionRow {
            OptionButton(
                label = stringResource(R.string.widget_config_surface_glass),
                selected = surfaceName == WidgetSurface.Glass.name,
                onClick = { onSurface(WidgetSurface.Glass.name) },
                testTag = WidgetTestTags.SURFACE_GLASS,
            )
            OptionButton(
                label = stringResource(R.string.widget_config_surface_solid),
                selected = surfaceName == WidgetSurface.Solid.name,
                onClick = { onSurface(WidgetSurface.Solid.name) },
                testTag = WidgetTestTags.SURFACE_SOLID,
            )
        }

        FieldLabel(stringResource(R.string.widget_config_theme))
        OptionRow {
            WidgetTheme.entries.forEach { theme ->
                val label = when (theme) {
                    WidgetTheme.System -> stringResource(R.string.widget_config_theme_system)
                    WidgetTheme.Dark -> stringResource(R.string.widget_config_theme_dark)
                    WidgetTheme.Light -> stringResource(R.string.widget_config_theme_light)
                }
                OptionButton(
                    label = label,
                    selected = themeName == theme.name,
                    onClick = { onTheme(theme.name) },
                    testTag = WidgetTestTags.theme(theme.name),
                )
            }
        }

        if (allowWeekChange) {
            FieldLabel(stringResource(R.string.widget_config_details))
            ToggleRow(
                title = stringResource(R.string.widget_config_week_change),
                note = stringResource(R.string.widget_config_week_change_note),
                checked = showWeekChange,
                onCheckedChange = onShowWeekChange,
                testTag = WidgetTestTags.WEEK_CHANGE,
            )
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        style = PairwiseType.BodySmall,
        color = LocalPairwiseColors.current.muted,
    )
}

@Composable
private fun OptionRow(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        content()
    }
}

@Composable
private fun OptionButton(label: String, selected: Boolean, onClick: () -> Unit, testTag: String) {
    val colors = LocalPairwiseColors.current
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) colors.accentSoft else colors.surface)
            .border(1.dp, if (selected) colors.accent else colors.controlBorder, shape)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .testTag(testTag)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = PairwiseType.Body.copy(fontWeight = FontWeight.Medium),
            color = if (selected) colors.accentStrong else colors.inkSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    note: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val colors = LocalPairwiseColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = PairwiseType.Body.copy(fontWeight = FontWeight.Medium),
                color = colors.ink,
            )
            Text(
                text = note,
                style = PairwiseType.BodySmall,
                color = colors.muted,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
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
                    .border(1.dp, colors.controlBorder, RoundedCornerShape(12.dp))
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
@PreviewFontScale
@Composable
private fun WidgetConfigScreenPreview() {
    PairwiseTheme {
        WidgetConfigScreen(
            initialSettings = WidgetSettings(pair = CurrencyPair("EUR", "GBP")),
            currencies = WidgetCurrencies.all,
            onCancel = {},
            onSave = {},
        )
    }
}
