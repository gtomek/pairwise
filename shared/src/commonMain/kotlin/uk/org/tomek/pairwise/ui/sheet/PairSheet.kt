package uk.org.tomek.pairwise.ui.sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.resources.Res
import uk.org.tomek.pairwise.resources.common_back
import uk.org.tomek.pairwise.resources.common_close
import uk.org.tomek.pairwise.resources.common_show_all
import uk.org.tomek.pairwise.resources.common_swap
import uk.org.tomek.pairwise.resources.rates_empty_search
import uk.org.tomek.pairwise.resources.rates_search_label
import uk.org.tomek.pairwise.resources.rates_search_placeholder
import uk.org.tomek.pairwise.resources.sheet_choose_from
import uk.org.tomek.pairwise.resources.sheet_choose_to
import uk.org.tomek.pairwise.resources.sheet_done
import uk.org.tomek.pairwise.resources.sheet_from
import uk.org.tomek.pairwise.resources.sheet_note
import uk.org.tomek.pairwise.resources.sheet_title
import uk.org.tomek.pairwise.resources.sheet_to
import uk.org.tomek.pairwise.ui.components.BarIconButton
import uk.org.tomek.pairwise.ui.components.LiveStatusText
import uk.org.tomek.pairwise.ui.components.PairwiseSearchField
import uk.org.tomek.pairwise.ui.components.rememberSettledAnnouncement
import uk.org.tomek.pairwise.ui.rates.model.CurrencyOption
import uk.org.tomek.pairwise.ui.rates.previewCurrencies
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseIcons
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import uk.org.tomek.pairwise.ui.theme.PairwiseType

private enum class SheetRole { From, To }

private const val PICKER_PAGE_SIZE = 48

/** Keeps the half-finished selection across configuration changes. */
private val CurrencyPairSaver = listSaver<CurrencyPair, String>(
    save = { pair -> listOf(pair.base, pair.quote) },
    restore = { stored -> CurrencyPair(base = stored[0], quote = stored[1]) },
)

/**
 * Bottom sheet for changing the pair.
 *
 * The sheet is a small editor: the picker and the swap button change a local draft pair, and
 * [onPairChange] is called once, when the user presses Done. Dismissing the sheet any other
 * way (close button, scrim, back) discards the draft and leaves the app's pair untouched.
 *
 * Compose it only when it should be on screen; visibility is the caller's state.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PairSheet(
    pair: CurrencyPair,
    currencies: List<CurrencyOption>,
    onDismiss: () -> Unit,
    onPairChange: (CurrencyPair) -> Unit,
) {
    val colors = LocalPairwiseColors.current
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        scrimColor = colors.scrim,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 8.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.sheetGrip),
            )
        },
    ) {
        PairSheetContent(
            pair = pair,
            currencies = currencies,
            onDismiss = onDismiss,
            onPairChange = onPairChange,
        )
    }
}

/**
 * The sheet's contents, split out from [PairSheet] so the editor can be rendered without the
 * dialog chrome (and exercised by tests).
 */
@Composable
internal fun PairSheetContent(
    pair: CurrencyPair,
    currencies: List<CurrencyOption>,
    onDismiss: () -> Unit,
    onPairChange: (CurrencyPair) -> Unit,
) {
    var draft by rememberSaveable(pair, stateSaver = CurrencyPairSaver) { mutableStateOf(pair) }
    var role by rememberSaveable { mutableStateOf<SheetRole?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var visibleCount by rememberSaveable { mutableIntStateOf(PICKER_PAGE_SIZE) }

    LaunchedEffect(pair) {
        // A pair change from outside the sheet returns it to the overview and abandons the
        // draft, which the caller has just superseded.
        draft = pair
        role = null
    }

    if (role == null) {
        PairOverview(
            pair = draft,
            nameOf = { code -> currencies.firstOrNull { it.code == code }?.name ?: code },
            onSwap = { draft = draft.copy(base = draft.quote, quote = draft.base) },
            onClose = onDismiss,
            onChooseRole = { chosen ->
                query = ""
                visibleCount = PICKER_PAGE_SIZE
                role = chosen
            },
            onDone = {
                // Done is the commit point; every other way out of the sheet discards.
                if (draft != pair) onPairChange(draft)
                onDismiss()
            },
        )
    } else {
        val activeRole = role ?: SheetRole.From
        val selectedCode = if (activeRole == SheetRole.From) draft.base else draft.quote

        CurrencyPicker(
            title = stringResource(
                if (activeRole == SheetRole.From) {
                    Res.string.sheet_choose_from
                } else {
                    Res.string.sheet_choose_to
                },
            ),
            currencies = currencies,
            selectedCode = selectedCode,
            query = query,
            onQueryChange = {
                query = it
                visibleCount = PICKER_PAGE_SIZE
            },
            visibleCount = visibleCount,
            onShowAll = { visibleCount = Int.MAX_VALUE },
            onBack = { role = null },
            onPick = { code ->
                draft = if (activeRole == SheetRole.From) {
                    draft.copy(base = code)
                } else {
                    draft.copy(quote = code)
                }
                role = null
            },
        )
    }
}

@Composable
private fun PairOverview(
    pair: CurrencyPair,
    nameOf: (String) -> String,
    onSwap: () -> Unit,
    onClose: () -> Unit,
    onChooseRole: (SheetRole) -> Unit,
    onDone: () -> Unit,
) {
    val colors = LocalPairwiseColors.current
    val shape = RoundedCornerShape(12.dp)
    val doneInteraction = remember { MutableInteractionSource() }
    val donePressed by doneInteraction.collectIsPressedAsState()

    Column(
        modifier = Modifier
            .padding(start = 20.dp, end = 20.dp, bottom = 16.dp)
            .testTag(TestTags.SHEET),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 40.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(Res.string.sheet_title),
                style = PairwiseType.SheetTitle,
                color = colors.ink,
                modifier = Modifier.weight(1f),
            )
            BarIconButton(
                icon = PairwiseIcons.Swap,
                contentDescription = stringResource(Res.string.common_swap),
                onClick = onSwap,
            )
            BarIconButton(
                icon = PairwiseIcons.Close,
                contentDescription = stringResource(Res.string.common_close),
                onClick = onClose,
            )
        }
        Text(
            text = stringResource(Res.string.sheet_note),
            style = PairwiseType.Body,
            color = colors.muted,
        )
        Spacer(Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            RoleRow(
                label = stringResource(Res.string.sheet_from),
                code = pair.base,
                name = nameOf(pair.base),
                onClick = { onChooseRole(SheetRole.From) },
                shape = shape,
                testTag = TestTags.SHEET_FROM,
            )
            RoleRow(
                label = stringResource(Res.string.sheet_to),
                code = pair.quote,
                name = nameOf(pair.quote),
                onClick = { onChooseRole(SheetRole.To) },
                shape = shape,
                testTag = TestTags.SHEET_TO,
            )
        }

        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(shape)
                .scale(if (donePressed) 0.99f else 1f)
                .background(if (donePressed) colors.accentStrong else colors.accent)
                .testTag(TestTags.SHEET_DONE)
                .clickable(
                    interactionSource = doneInteraction,
                    indication = null,
                    role = Role.Button,
                    onClick = onDone,
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.sheet_done),
                style = PairwiseType.Button,
                color = colors.onAccent,
            )
        }
    }
}

@Composable
private fun RoleRow(
    label: String,
    code: String,
    name: String,
    onClick: () -> Unit,
    shape: RoundedCornerShape,
    testTag: String? = null,
) {
    val colors = LocalPairwiseColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 70.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(shape)
            .border(1.dp, colors.controlBorder, shape)
            .background(if (pressed) colors.subtlePressed else colors.surface)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label.uppercase(),
                style = PairwiseType.FieldLabel.copy(fontSize = 9.5.sp),
                color = colors.muted,
            )
            Text(
                text = code,
                style = PairwiseType.Code.copy(fontSize = 16.sp),
                color = colors.ink,
            )
            Text(
                text = name,
                style = PairwiseType.BodySmall,
                color = colors.muted,
            )
        }
        Icon(
            imageVector = PairwiseIcons.ChevronRight,
            contentDescription = null,
            tint = colors.rowChevron,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun CurrencyPicker(
    title: String,
    currencies: List<CurrencyOption>,
    selectedCode: String,
    query: String,
    onQueryChange: (String) -> Unit,
    visibleCount: Int,
    onShowAll: () -> Unit,
    onBack: () -> Unit,
    onPick: (String) -> Unit,
) {
    val colors = LocalPairwiseColors.current
    val needle = query.trim().lowercase()
    val matches = remember(currencies, needle) {
        if (needle.isEmpty()) {
            currencies
        } else {
            currencies.filter {
                it.code.lowercase().contains(needle) || it.name.lowercase().contains(needle)
            }
        }
    }
    val visible = if (query.isBlank()) matches.take(visibleCount) else matches
    val canShowAll = query.isBlank() && matches.size > visibleCount

    Column(
        modifier = Modifier
            .padding(start = 20.dp, end = 20.dp, bottom = 16.dp)
            .testTag(TestTags.SHEET),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 40.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BarIconButton(
                icon = PairwiseIcons.ChevronLeft,
                contentDescription = stringResource(Res.string.common_back),
                onClick = onBack,
                modifier = Modifier.testTag(TestTags.SHEET_BACK),
            )
            Text(
                text = title,
                style = PairwiseType.SheetTitle,
                color = colors.ink,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(44.dp))
        }

        Spacer(Modifier.height(4.dp))
        PairwiseSearchField(
            value = query,
            onValueChange = onQueryChange,
            label = stringResource(Res.string.rates_search_label),
            placeholder = stringResource(Res.string.rates_search_placeholder),
            testTag = TestTags.SHEET_SEARCH,
        )
        Spacer(Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup()
                .heightIn(max = 360.dp),
        ) {
            items(visible, key = { it.code }) { currency ->
                PickerRow(
                    currency = currency,
                    selected = currency.code == selectedCode,
                    onClick = { onPick(currency.code) },
                )
            }
        }

        if (visible.isEmpty()) {
            val emptyText = stringResource(Res.string.rates_empty_search)
            val announcement = rememberSettledAnnouncement(emptyText)
            LiveStatusText(
                text = emptyText,
                mode = LiveRegionMode.Polite.takeIf { announcement != null },
                announceText = announcement,
                style = PairwiseType.Body,
                color = colors.muted,
                modifier = Modifier
                    .padding(vertical = 18.dp)
                    .testTag(TestTags.SHEET_EMPTY_STATUS),
            )
        }

        if (canShowAll) {
            Text(
                text = stringResource(Res.string.common_show_all),
                style = PairwiseType.Button.copy(
                    fontWeight = FontWeight.Normal,
                    textDecoration = TextDecoration.Underline,
                ),
                color = colors.accent,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .testTag(TestTags.SHEET_SHOW_ALL)
                    .clickable(role = Role.Button, onClick = onShowAll)
                    .padding(horizontal = 2.dp, vertical = 12.dp),
            )
        }
    }
}

@Composable
private fun PickerRow(currency: CurrencyOption, selected: Boolean, onClick: () -> Unit) {
    val colors = LocalPairwiseColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .background(if (pressed) colors.subtlePressed else colors.surface)
            .testTag(TestTags.sheetCurrency(currency.code))
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(vertical = 8.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = currency.code,
            style = PairwiseType.Code,
            color = if (selected) colors.accentStrong else colors.ink,
            modifier = Modifier.widthIn(min = 42.dp),
            softWrap = false,
            maxLines = 1,
        )
        Text(
            text = currency.name,
            style = PairwiseType.CurrencyName,
            color = colors.muted,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                imageVector = PairwiseIcons.Check,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * Renders sheet content against the scrim background, shaped like the sheet itself.
 *
 * [ModalBottomSheet] lives in its own window, which previews do not render, so the previews
 * below exercise the content composables directly instead of the dialog wrapper.
 */
@Composable
private fun SheetContentPreview(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    PairwiseTheme(darkTheme = darkTheme) {
        Surface(color = LocalPairwiseColors.current.background) {
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 16.dp)) {
                Surface(
                    color = LocalPairwiseColors.current.surface,
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                ) {
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        content()
                    }
                }
            }
        }
    }
}

private val previewNameOf: (String) -> String = { code ->
    previewCurrencies.firstOrNull { it.code == code }?.name ?: code
}

/** The picker with every callback stubbed, so each preview only states what it exercises. */
@Composable
private fun PreviewCurrencyPicker(
    title: String,
    selectedCode: String = "EUR",
    query: String = "",
    visibleCount: Int = PICKER_PAGE_SIZE,
) {
    CurrencyPicker(
        title = title,
        currencies = previewCurrencies,
        selectedCode = selectedCode,
        query = query,
        onQueryChange = {},
        visibleCount = visibleCount,
        onShowAll = {},
        onBack = {},
        onPick = {},
    )
}

@Preview(name = "Pair Overview")
@PreviewFontScale
@Composable
private fun PairOverviewPreview() {
    SheetContentPreview {
        PairOverview(
            pair = CurrencyPair("EUR", "CHF"),
            nameOf = previewNameOf,
            onSwap = {},
            onClose = {},
            onChooseRole = {},
            onDone = {},
        )
    }
}

@Preview(name = "Pair Overview (Dark)")
@PreviewFontScale
@Composable
private fun PairOverviewDarkPreview() {
    SheetContentPreview(darkTheme = true) {
        PairOverview(
            pair = CurrencyPair("GBP", "USD"),
            nameOf = previewNameOf,
            onSwap = {},
            onClose = {},
            onChooseRole = {},
            onDone = {},
        )
    }
}

@Preview(name = "Currency Picker")
@PreviewFontScale
@Composable
private fun CurrencyPickerPreview() {
    SheetContentPreview {
        PreviewCurrencyPicker(title = stringResource(Res.string.sheet_choose_from))
    }
}

@Preview(name = "Currency Picker (Dark)")
@PreviewFontScale
@Composable
private fun CurrencyPickerDarkPreview() {
    SheetContentPreview(darkTheme = true) {
        PreviewCurrencyPicker(
            title = stringResource(Res.string.sheet_choose_from),
            selectedCode = "CHF",
        )
    }
}

@Preview(name = "Currency Picker – Filtered")
@PreviewFontScale
@Composable
private fun CurrencyPickerFilteredPreview() {
    SheetContentPreview {
        PreviewCurrencyPicker(
            title = stringResource(Res.string.sheet_choose_to),
            selectedCode = "CHF",
            query = "p",
        )
    }
}

@Preview(name = "Currency Picker – Show All")
@PreviewFontScale
@Composable
private fun CurrencyPickerShowAllPreview() {
    SheetContentPreview {
        PreviewCurrencyPicker(
            title = stringResource(Res.string.sheet_choose_from),
            // A short page makes the "show all" affordance visible without loading 48 rows.
            visibleCount = 2,
        )
    }
}

@Preview(name = "Currency Picker – No Matches")
@PreviewFontScale
@Composable
private fun CurrencyPickerNoMatchesPreview() {
    SheetContentPreview {
        PreviewCurrencyPicker(
            title = stringResource(Res.string.sheet_choose_from),
            query = "zzz",
        )
    }
}

@Preview(name = "Role Row")
@PreviewFontScale
@Composable
private fun RoleRowPreview() {
    SheetContentPreview {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RoleRow(
                label = "From",
                code = "EUR",
                name = "Euro",
                onClick = {},
                shape = RoundedCornerShape(12.dp),
            )
            RoleRow(
                label = "To",
                code = "CHF",
                name = "Swiss Franc",
                onClick = {},
                shape = RoundedCornerShape(12.dp),
            )
        }
    }
}

@Preview(name = "Picker Row")
@PreviewFontScale
@Composable
private fun PickerRowPreview() {
    SheetContentPreview {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            PickerRow(
                currency = CurrencyOption(code = "EUR", name = "Euro"),
                selected = false,
                onClick = {},
            )
            PickerRow(
                currency = CurrencyOption(code = "CHF", name = "Swiss Franc"),
                selected = true,
                onClick = {},
            )
        }
    }
}

@Preview(name = "Picker Row (Dark)")
@PreviewFontScale
@Composable
private fun PickerRowDarkPreview() {
    SheetContentPreview(darkTheme = true) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            PickerRow(
                currency = CurrencyOption(code = "EUR", name = "Euro"),
                selected = false,
                onClick = {},
            )
            PickerRow(
                currency = CurrencyOption(code = "CHF", name = "Swiss Franc"),
                selected = true,
                onClick = {},
            )
        }
    }
}
