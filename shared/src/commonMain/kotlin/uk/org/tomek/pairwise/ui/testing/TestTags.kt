package uk.org.tomek.pairwise.ui.testing

import uk.org.tomek.pairwise.domain.rates.ChartPeriod

/**
 * Stable selectors for the shared Compose UI tests.
 *
 * Tests should not depend on translated text, so structural and interactive nodes carry a tag.
 * Content values are still asserted through their visible text.
 */
object TestTags {

    const val RATES_SCREEN = "rates.screen"
    const val RATES_LIST = "rates.list"
    const val RATES_THEME = "rates.theme"
    const val RATES_SWAP = "rates.swap"
    const val RATES_PAIR = "rates.pair"
    const val RATES_REFRESH = "rates.refresh"
    const val RATES_SEARCH = "rates.search"
    const val RATES_LOADING_STATUS = "rates.loading_status"
    const val RATES_RESULT_STATUS = "rates.result_status"
    const val RATES_REFRESH_STATUS = "rates.refresh_status"
    const val RATES_EMPTY_STATUS = "rates.empty_status"
    const val RATES_ERROR_STATUS = "rates.error_status"
    const val RATES_RETRY = "rates.retry"
    const val RATES_SHOW_MORE = "rates.show_more"

    fun rateRow(code: String): String = "rates.row.$code"

    const val DETAIL_SCREEN = "detail.screen"
    const val DETAIL_LIST = "detail.list"
    const val DETAIL_BACK = "detail.back"
    const val DETAIL_SWAP = "detail.swap"
    const val DETAIL_PAIR = "detail.pair"
    const val DETAIL_CHART = "detail.chart"
    const val DETAIL_CHART_PLOT = "detail.chart.plot"
    const val DETAIL_CHART_LOADING_STATUS = "detail.chart.loading_status"
    const val DETAIL_CHART_ERROR_STATUS = "detail.chart.error_status"
    const val DETAIL_CHART_EMPTY_STATUS = "detail.chart.empty_status"
    const val DETAIL_AMOUNT = "detail.amount"
    const val DETAIL_CONVERT_STATUS = "detail.convert.status"
    const val DETAIL_TABLE_TOGGLE = "detail.table_toggle"
    const val DETAIL_TABLE = "detail.table"
    const val DETAIL_RETRY = "detail.retry"

    fun detailPeriod(period: ChartPeriod): String = "detail.period.${period.name}"

    const val SHEET = "sheet"
    const val SHEET_FROM = "sheet.from"
    const val SHEET_TO = "sheet.to"
    const val SHEET_SEARCH = "sheet.search"
    const val SHEET_EMPTY_STATUS = "sheet.empty_status"
    const val SHEET_DONE = "sheet.done"
    const val SHEET_BACK = "sheet.back"
    const val SHEET_SHOW_ALL = "sheet.show_all"

    fun sheetCurrency(code: String): String = "sheet.currency.$code"
}
