package uk.org.tomek.pairwise.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uk.org.tomek.pairwise.resources.Res
import uk.org.tomek.pairwise.resources.table_caption
import uk.org.tomek.pairwise.resources.table_collapsed
import uk.org.tomek.pairwise.resources.table_date
import uk.org.tomek.pairwise.resources.table_expanded
import uk.org.tomek.pairwise.resources.table_hide
import uk.org.tomek.pairwise.resources.table_rate
import uk.org.tomek.pairwise.resources.table_show
import uk.org.tomek.pairwise.ui.format.AppLocale
import uk.org.tomek.pairwise.ui.format.MonthNames
import uk.org.tomek.pairwise.ui.format.formatDateLong
import uk.org.tomek.pairwise.ui.format.formatRate
import uk.org.tomek.pairwise.ui.format.rememberAppLocale
import uk.org.tomek.pairwise.ui.format.rememberMonthNames
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.LocalPairwiseColors
import uk.org.tomek.pairwise.ui.theme.PairwiseIcons
import uk.org.tomek.pairwise.ui.theme.PairwiseType

@Composable
internal fun TableBlock(
    state: RateDetailUiState,
    periodTitle: String,
    locale: AppLocale,
    months: MonthNames,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPairwiseColors.current
    val enabled = state.hasChart
    val shape = RoundedCornerShape(12.dp)
    val toggleLabel = stringResource(
        if (state.tableOpen) Res.string.table_hide else Res.string.table_show,
    )
    val toggleStateLabel = stringResource(
        if (state.tableOpen) Res.string.table_expanded else Res.string.table_collapsed,
    )

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(color = colors.line)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag(TestTags.DETAIL_TABLE_TOGGLE)
                .clickable(enabled = enabled, role = Role.Button, onClick = onToggle)
                .semantics {
                    if (enabled) {
                        stateDescription = toggleStateLabel
                        if (state.tableOpen) {
                            collapse {
                                onToggle()
                                true
                            }
                        } else {
                            expand {
                                onToggle()
                                true
                            }
                        }
                    } else {
                        disabled()
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = toggleLabel,
                style = PairwiseType.Body.copy(fontWeight = FontWeight.Medium),
                color = if (enabled) colors.inkSecondary else colors.faint,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = PairwiseIcons.ChevronDown,
                contentDescription = null,
                tint = if (enabled) colors.inkSecondary else colors.faint,
                modifier = Modifier
                    .size(16.dp)
                    .rotate(if (state.tableOpen) 180f else 0f),
            )
        }
        HorizontalDivider(color = colors.line)

        if (state.tableOpen && state.hasChart) {
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .border(1.dp, colors.line, shape)
                    .background(colors.surface)
                    .testTag(TestTags.DETAIL_TABLE)
                    .semantics {
                        collectionInfo = CollectionInfo(
                            rowCount = state.series.size + 1,
                            columnCount = 2,
                        )
                    },
            ) {
                Text(
                    text = stringResource(
                        Res.string.table_caption,
                        state.pair.base,
                        state.pair.quote,
                        periodTitle,
                    ),
                    style = PairwiseType.BodySmall,
                    color = colors.muted,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                )
                HorizontalDivider(color = colors.line)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.tableHeader)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .semantics(mergeDescendants = true) {
                            collectionItemInfo = CollectionItemInfo(
                                rowIndex = 0,
                                rowSpan = 1,
                                columnIndex = 0,
                                columnSpan = 2,
                            )
                        },
                ) {
                    Text(
                        text = stringResource(Res.string.table_date).uppercase(),
                        style = PairwiseType.ListMeta,
                        color = colors.muted,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(Res.string.table_rate, state.pair.quote).uppercase(),
                        style = PairwiseType.ListMeta,
                        color = colors.muted,
                        textAlign = TextAlign.End,
                    )
                }
                LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                    itemsIndexed(
                        items = state.series.asReversed(),
                        key = { _, point -> point.date.toString() },
                    ) { index, point ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                .semantics(mergeDescendants = true) {
                                    collectionItemInfo = CollectionItemInfo(
                                        rowIndex = index + 1,
                                        rowSpan = 1,
                                        columnIndex = 0,
                                        columnSpan = 2,
                                    )
                                },
                        ) {
                            Text(
                                text = formatDateLong(point.date, months, locale),
                                style = PairwiseType.TableCell,
                                color = colors.inkSecondary,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = formatRate(point.rate, locale),
                                style = PairwiseType.TableCell,
                                color = colors.inkSecondary,
                                textAlign = TextAlign.End,
                            )
                        }
                        HorizontalDivider(color = colors.tableRowDivider)
                    }
                }
            }
        }
    }
}

@Preview(name = "Table Block – Closed", widthDp = 420)
@PreviewFontScale
@Composable
private fun TableBlockClosedPreview() {
    DetailPreviewScaffold {
        TableBlock(
            state = previewDetailState(),
            periodTitle = "past month",
            locale = rememberAppLocale(),
            months = rememberMonthNames(),
            onToggle = {},
        )
    }
}

@Preview(name = "Table Block – Open", widthDp = 420)
@PreviewFontScale
@Composable
private fun TableBlockOpenPreview() {
    DetailPreviewScaffold {
        TableBlock(
            state = previewDetailState(tableOpen = true),
            periodTitle = "past month",
            locale = rememberAppLocale(),
            months = rememberMonthNames(),
            onToggle = {},
        )
    }
}
