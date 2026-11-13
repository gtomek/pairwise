package uk.org.tomek.pairwise.ui.testing

import uk.org.tomek.pairwise.domain.rates.ChartPeriod

/**
 * Stable selectors for the shared Compose UI tests.
 *
 * Tests should not depend on translated text, so structural and interactive nodes carry a tag.
 * Content values are still asserted through their visible text.
 */
object TestTags {

    const val RatesScreen = "rates.screen"
    const val RatesList = "rates.list"
    const val RatesSwap = "rates.swap"
    const val RatesPair = "rates.pair"
    const val RatesSearch = "rates.search"
    const val RatesRetry = "rates.retry"
    const val RatesShowMore = "rates.show_more"

    fun rateRow(code: String): String = "rates.row.$code"

    const val DetailScreen = "detail.screen"
    const val DetailList = "detail.list"
    const val DetailBack = "detail.back"
    const val DetailSwap = "detail.swap"
    const val DetailPair = "detail.pair"
    const val DetailChart = "detail.chart"
    const val DetailAmount = "detail.amount"
    const val DetailTableToggle = "detail.table_toggle"
    const val DetailTable = "detail.table"
    const val DetailRetry = "detail.retry"

    fun detailPeriod(period: ChartPeriod): String = "detail.period.${period.name}"

    const val Sheet = "sheet"
    const val SheetFrom = "sheet.from"
    const val SheetTo = "sheet.to"
    const val SheetSearch = "sheet.search"
    const val SheetDone = "sheet.done"
    const val SheetBack = "sheet.back"

    fun sheetCurrency(code: String): String = "sheet.currency.$code"
}
