package uk.org.tomek.pairwise.ui.sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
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
import uk.org.tomek.pairwise.resources.sheet_selected
import uk.org.tomek.pairwise.resources.sheet_title
import uk.org.tomek.pairwise.resources.sheet_to
import uk.org.tomek.pairwise.ui.components.BarIconButton
import uk.org.tomek.pairwise.ui.components.PairwiseSearchField
import uk.org.tomek.pairwise.ui.model.CurrencyPair
import uk.org.tomek.pairwise.ui.rates.model.CurrencyOption
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseIcons
import uk.org.tomek.pairwise.ui.theme.PairwiseType

private enum class SheetRole { From, To }

private const val PICKER_PAGE_SIZE = 48

/**
 * Bottom sheet for changing the pair.
 *
 * The sheet has two views: the pair overview and the currency picker. Choosing a
 * currency returns to the overview so the user can see both sides before closing.
 * Compose it only when it should be on screen; visibility is the caller's state.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PairSheet(
    pair: CurrencyPair,
    currencies: List<CurrencyOption>,
    onDismiss: () -> Unit,
    onSwap: () -> Unit,
    onPairChange: (CurrencyPair) -> Unit,
) {
    val colors = LocalPairwiseColors.current
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    var role by rememberSaveable { mutableStateOf<SheetRole?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var visibleCount by rememberSaveable { mutableIntStateOf(PICKER_PAGE_SIZE) }

    LaunchedEffect(pair) {
        // A pair change from outside the sheet returns it to the overview.
        role = null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        scrimColor = Color.Black.copy(alpha = 0.46f),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 8.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.lineStrong),
            )
        },
    ) {
        if (role == null) {
            PairOverview(
                pair = pair,
                nameOf = { code -> currencies.firstOrNull { it.code == code }?.name ?: code },
                onSwap = onSwap,
                onClose = onDismiss,
                onChooseRole = { chosen ->
                    query = ""
                    visibleCount = PICKER_PAGE_SIZE
                    role = chosen
                },
                onDone = onDismiss,
            )
        } else {
            val activeRole = role ?: SheetRole.From
            val selectedCode = if (activeRole == SheetRole.From) pair.base else pair.quote

            CurrencyPicker(
                title = stringResource(
                    if (activeRole == SheetRole.From) Res.string.sheet_choose_from
                    else Res.string.sheet_choose_to,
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
                    onPairChange(
                        if (activeRole == SheetRole.From) pair.copy(base = code)
                        else pair.copy(quote = code),
                    )
                    role = null
                },
            )
        }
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

    Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 16.dp)) {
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
            )
            RoleRow(
                label = stringResource(Res.string.sheet_to),
                code = pair.quote,
                name = nameOf(pair.quote),
                onClick = { onChooseRole(SheetRole.To) },
                shape = shape,
            )
        }

        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(shape)
                .background(colors.accent)
                .clickable(onClick = onDone),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.sheet_done),
                style = PairwiseType.Button,
                color = MaterialTheme.colorScheme.onPrimary,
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
) {
    val colors = LocalPairwiseColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 70.dp)
            .clip(shape)
            .border(1.dp, colors.line, shape)
            .background(colors.surface)
            .clickable(onClick = onClick)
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
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = PairwiseIcons.ChevronRight,
            contentDescription = null,
            tint = colors.faint,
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

    Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 16.dp)) {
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
            )
            Text(
                text = title,
                style = PairwiseType.SheetTitle,
                color = colors.ink,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(44.dp))
        }

        Spacer(Modifier.height(4.dp))
        PairwiseSearchField(
            value = query,
            onValueChange = onQueryChange,
            label = stringResource(Res.string.rates_search_label),
            placeholder = stringResource(Res.string.rates_search_placeholder),
        )
        Spacer(Modifier.height(6.dp))

        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
            items(visible, key = { it.code }) { currency ->
                PickerRow(
                    currency = currency,
                    selected = currency.code == selectedCode,
                    onClick = { onPick(currency.code) },
                )
            }
        }

        if (visible.isEmpty()) {
            Text(
                text = stringResource(Res.string.rates_empty_search),
                style = PairwiseType.Body,
                color = colors.muted,
                modifier = Modifier.padding(vertical = 18.dp),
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
                    .clickable(onClick = onShowAll)
                    .padding(horizontal = 2.dp, vertical = 12.dp),
            )
        }
    }
}

@Composable
private fun PickerRow(
    currency: CurrencyOption,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalPairwiseColors.current
    val description = stringResource(
        Res.string.sheet_selected,
        currency.code,
        currency.name,
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = currency.code,
            style = PairwiseType.Code,
            color = if (selected) colors.accentStrong else colors.ink,
            modifier = Modifier.width(42.dp),
        )
        Text(
            text = currency.name,
            style = PairwiseType.CurrencyName,
            color = colors.muted,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (selected) {
            Icon(
                imageVector = PairwiseIcons.Check,
                contentDescription = description,
                tint = colors.accent,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
