package uk.org.tomek.pairwise

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.PairRate
import uk.org.tomek.pairwise.testing.FakeExchangeRatesRepository
import uk.org.tomek.pairwise.testing.FakePairPreferences
import uk.org.tomek.pairwise.testing.FakeTimeProvider
import uk.org.tomek.pairwise.ui.detail.RateDetailViewModel
import uk.org.tomek.pairwise.ui.detail.previewDetailSeries
import uk.org.tomek.pairwise.ui.rates.ExchangeRatesViewModel
import uk.org.tomek.pairwise.ui.selection.SelectedPair
import uk.org.tomek.pairwise.ui.testing.TestTags
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class AppTextScaleTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun ratesDetailAndSheetRemainNavigableAtDoubleTextScaleAnd320dp() = runComposeUiTest {
        val repository = FakeExchangeRatesRepository(
            rateResult = Result.success(
                PairRate("EUR", "CHF", LocalDate(2026, 11, 6), 0.9412),
            ),
            seriesResult = Result.success(previewDetailSeries),
        )
        val selectedPair = SelectedPair(FakePairPreferences())
        val ratesViewModel = ExchangeRatesViewModel(repository, selectedPair)
        val detailViewModel = RateDetailViewModel(repository, selectedPair, FakeTimeProvider())

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, fontScale = 2f)) {
                PairwiseTheme {
                    Box(modifier = Modifier.width(320.dp).fillMaxHeight()) {
                        PairwiseAppContent(
                            initialPair = null,
                            initialPairToken = 0L,
                            initialOpenDetail = false,
                            ratesViewModel = ratesViewModel,
                            detailViewModel = detailViewModel,
                        )
                    }
                }
            }
        }

        waitForIdle()
        onNodeWithTag(TestTags.RATES_SCREEN).assertIsDisplayed()
        onNodeWithTag(TestTags.rateRow("CHF")).performClick()
        onNodeWithTag(TestTags.DETAIL_SCREEN).assertIsDisplayed()
        onNodeWithTag(TestTags.DETAIL_CHART).assertIsDisplayed()

        onNodeWithTag(TestTags.DETAIL_BACK).performClick()
        onNodeWithTag(TestTags.RATES_SCREEN).assertIsDisplayed()

        onNodeWithTag(TestTags.RATES_PAIR).performClick()
        onNodeWithTag(TestTags.SHEET).assertIsDisplayed()
        onNodeWithTag(TestTags.SHEET_FROM).performClick()
        onNodeWithText("Choose from currency").assertIsDisplayed()
        onNodeWithTag(TestTags.sheetCurrency("CHF")).performClick()
        onNodeWithTag(TestTags.SHEET_DONE).performClick()
        onNodeWithTag(TestTags.RATES_SCREEN).assertIsDisplayed()
    }
}
