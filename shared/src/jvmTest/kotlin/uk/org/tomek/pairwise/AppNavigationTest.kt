package uk.org.tomek.pairwise

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairRate
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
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
class AppNavigationTest {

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
    fun tappingARateRowOpensDetailAndBackReturnsToTheBoard() = runComposeUiTest {
        val repository = navigationRepository()
        val selectedPair = SelectedPair(FakePairPreferences())
        val ratesViewModel = ExchangeRatesViewModel(repository, selectedPair)
        val detailViewModel = RateDetailViewModel(repository, selectedPair, FakeTimeProvider())

        setContent {
            PairwiseTheme {
                PairwiseAppContent(
                    initialPair = null,
                    initialPairToken = 0L,
                    initialOpenDetail = false,
                    ratesViewModel = ratesViewModel,
                    detailViewModel = detailViewModel,
                )
            }
        }

        onNodeWithTag(TestTags.rateRow("CHF")).performClick()
        onNodeWithTag(TestTags.DETAIL_SCREEN).assertExists()
        onNodeWithTag(TestTags.DETAIL_BACK).assertExists()

        onNodeWithTag(TestTags.DETAIL_BACK).performClick()
        onNodeWithTag(TestTags.RATES_SCREEN).assertExists()
        onNodeWithTag(TestTags.DETAIL_SCREEN).assertDoesNotExist()
    }

    @Test
    fun widgetDeepLinkOpensDetailForTheWidgetPair() = runComposeUiTest {
        val repository = navigationRepository()
        val selectedPair = SelectedPair(FakePairPreferences())
        val ratesViewModel = ExchangeRatesViewModel(repository, selectedPair)
        val detailViewModel = RateDetailViewModel(repository, selectedPair, FakeTimeProvider())

        setContent {
            PairwiseTheme {
                PairwiseAppContent(
                    initialPair = CurrencyPair("GBP", "CHF"),
                    initialPairToken = 1L,
                    initialOpenDetail = true,
                    ratesViewModel = ratesViewModel,
                    detailViewModel = detailViewModel,
                )
            }
        }

        onNodeWithTag(TestTags.DETAIL_SCREEN).assertExists()
        onNodeWithTag(TestTags.DETAIL_BACK).assertDoesNotExist()
        onNodeWithText("GBP / CHF").assertExists()
        onNodeWithText("EUR / CHF").assertDoesNotExist()
        onNodeWithTag(TestTags.RATES_SCREEN).assertDoesNotExist()
    }

    @Test
    fun swappingOnDetailUpdatesTheDetailPair() = runComposeUiTest {
        val repository = navigationRepository()
        val selectedPair = SelectedPair(FakePairPreferences())
        val ratesViewModel = ExchangeRatesViewModel(repository, selectedPair)
        val detailViewModel = RateDetailViewModel(repository, selectedPair, FakeTimeProvider())

        setContent {
            PairwiseTheme {
                PairwiseAppContent(
                    initialPair = null,
                    initialPairToken = 0L,
                    initialOpenDetail = false,
                    ratesViewModel = ratesViewModel,
                    detailViewModel = detailViewModel,
                )
            }
        }

        onNodeWithTag(TestTags.rateRow("CHF")).performClick()
        onNodeWithTag(TestTags.DETAIL_SCREEN).assertExists()
        onNodeWithText("EUR / CHF").assertExists()

        onNodeWithTag(TestTags.DETAIL_SWAP).performClick()

        onNodeWithText("CHF / EUR").assertExists()
        onNodeWithText("EUR / CHF").assertDoesNotExist()
    }

    @Test
    fun widgetDeepLinkWithoutDetailFlagStaysOnTheBoard() = runComposeUiTest {
        val repository = navigationRepository()
        val selectedPair = SelectedPair(FakePairPreferences())
        val ratesViewModel = ExchangeRatesViewModel(repository, selectedPair)
        val detailViewModel = RateDetailViewModel(repository, selectedPair, FakeTimeProvider())

        setContent {
            PairwiseTheme {
                PairwiseAppContent(
                    initialPair = CurrencyPair("GBP", "CHF"),
                    initialPairToken = 1L,
                    initialOpenDetail = false,
                    ratesViewModel = ratesViewModel,
                    detailViewModel = detailViewModel,
                )
            }
        }

        onNodeWithTag(TestTags.RATES_SCREEN).assertExists()
        onNodeWithTag(TestTags.DETAIL_SCREEN).assertDoesNotExist()
    }

    @Test
    fun widgetLaunchClosesAnOpenPairSheet() = runComposeUiTest {
        val repository = navigationRepository()
        val selectedPair = SelectedPair(FakePairPreferences())
        val ratesViewModel = ExchangeRatesViewModel(repository, selectedPair)
        val detailViewModel = RateDetailViewModel(repository, selectedPair, FakeTimeProvider())
        var pair by mutableStateOf<CurrencyPair?>(null)
        var token by mutableLongStateOf(0L)
        var openDetail by mutableStateOf(false)

        setContent {
            PairwiseTheme {
                PairwiseAppContent(
                    initialPair = pair,
                    initialPairToken = token,
                    initialOpenDetail = openDetail,
                    ratesViewModel = ratesViewModel,
                    detailViewModel = detailViewModel,
                )
            }
        }

        onNodeWithTag(TestTags.RATES_PAIR).performClick()
        onNodeWithTag(TestTags.SHEET).assertExists()

        runOnIdle {
            pair = CurrencyPair("GBP", "CHF")
            token = 1L
            openDetail = true
        }

        onNodeWithTag(TestTags.DETAIL_SCREEN).assertExists()
        onNodeWithTag(TestTags.DETAIL_BACK).assertDoesNotExist()
        onNodeWithTag(TestTags.SHEET).assertDoesNotExist()
    }

    @Test
    fun offlineRestoredPairOffersBothCurrenciesInPicker() = runComposeUiTest {
        val repository = FakeExchangeRatesRepository(
            currenciesResult = Result.failure(IllegalStateException("no currencies")),
            boardResult = Result.failure(IllegalStateException("offline")),
        )
        val selectedPair = SelectedPair(FakePairPreferences(stored = CurrencyPair("GBP", "JPY")))
        val ratesViewModel = ExchangeRatesViewModel(repository, selectedPair)
        val detailViewModel = RateDetailViewModel(repository, selectedPair, FakeTimeProvider())

        setContent {
            PairwiseTheme {
                PairwiseAppContent(
                    initialPair = null,
                    initialPairToken = 0L,
                    initialOpenDetail = false,
                    ratesViewModel = ratesViewModel,
                    detailViewModel = detailViewModel,
                )
            }
        }

        onNodeWithTag(TestTags.RATES_PAIR).performClick()
        onNodeWithTag(TestTags.SHEET_FROM).performClick()

        onNodeWithTag(TestTags.sheetCurrency("GBP")).assertExists()
        onNodeWithTag(TestTags.sheetCurrency("JPY")).assertExists()
    }

    @Test
    fun changingDeepLinkTargetWhileOnDetailPreservesPeriodAndRoute() = runComposeUiTest {
        val repository = navigationRepository()
        val selectedPair = SelectedPair(FakePairPreferences())
        val ratesViewModel = ExchangeRatesViewModel(repository, selectedPair)
        val detailViewModel = RateDetailViewModel(repository, selectedPair, FakeTimeProvider())
        var pair by mutableStateOf<CurrencyPair?>(null)
        var token by mutableLongStateOf(0L)
        var openDetail by mutableStateOf(false)

        setContent {
            PairwiseTheme {
                PairwiseAppContent(
                    initialPair = pair,
                    initialPairToken = token,
                    initialOpenDetail = openDetail,
                    ratesViewModel = ratesViewModel,
                    detailViewModel = detailViewModel,
                )
            }
        }

        onNodeWithTag(TestTags.rateRow("CHF")).performClick()
        onNodeWithTag(TestTags.DETAIL_SCREEN).assertExists()
        onNodeWithTag(TestTags.DETAIL_BACK).assertExists()
        onNodeWithTag(TestTags.detailPeriod(ChartPeriod.M3)).performClick()
        onNodeWithTag(TestTags.detailPeriod(ChartPeriod.M3)).assertIsSelected()

        runOnIdle {
            pair = CurrencyPair("GBP", "CHF")
            token = 1L
            openDetail = true
        }

        onNodeWithTag(TestTags.DETAIL_SCREEN).assertExists()
        onNodeWithTag(TestTags.DETAIL_BACK).assertDoesNotExist()
        onNodeWithText("GBP / CHF").assertExists()
        onNodeWithTag(TestTags.detailPeriod(ChartPeriod.M3)).assertIsSelected()
        onNodeWithTag(TestTags.RATES_SCREEN).assertDoesNotExist()
    }

    @Test
    fun deepLinkWithoutDetailKeepsCurrentDetailRouteAndUpdatesPair() = runComposeUiTest {
        val repository = navigationRepository()
        val selectedPair = SelectedPair(FakePairPreferences())
        val ratesViewModel = ExchangeRatesViewModel(repository, selectedPair)
        val detailViewModel = RateDetailViewModel(repository, selectedPair, FakeTimeProvider())
        var pair by mutableStateOf<CurrencyPair?>(null)
        var token by mutableLongStateOf(0L)
        var openDetail by mutableStateOf(false)

        setContent {
            PairwiseTheme {
                PairwiseAppContent(
                    initialPair = pair,
                    initialPairToken = token,
                    initialOpenDetail = openDetail,
                    ratesViewModel = ratesViewModel,
                    detailViewModel = detailViewModel,
                )
            }
        }

        onNodeWithTag(TestTags.rateRow("CHF")).performClick()
        onNodeWithTag(TestTags.DETAIL_SCREEN).assertExists()

        runOnIdle {
            pair = CurrencyPair("GBP", "CHF")
            token = 1L
            openDetail = false
        }

        onNodeWithTag(TestTags.DETAIL_SCREEN).assertExists()
        onNodeWithText("GBP / CHF").assertExists()
        onNodeWithTag(TestTags.RATES_SCREEN).assertDoesNotExist()
    }

    @Test
    fun deepLinkWithoutDetailKeepsRateSearchState() = runComposeUiTest {
        val repository = navigationRepository()
        val selectedPair = SelectedPair(FakePairPreferences())
        val ratesViewModel = ExchangeRatesViewModel(repository, selectedPair)
        val detailViewModel = RateDetailViewModel(repository, selectedPair, FakeTimeProvider())
        var pair by mutableStateOf<CurrencyPair?>(null)
        var token by mutableLongStateOf(0L)
        var openDetail by mutableStateOf(false)

        setContent {
            PairwiseTheme {
                PairwiseAppContent(
                    initialPair = pair,
                    initialPairToken = token,
                    initialOpenDetail = openDetail,
                    ratesViewModel = ratesViewModel,
                    detailViewModel = detailViewModel,
                )
            }
        }

        waitForIdle()
        onNodeWithTag(TestTags.RATES_SEARCH).assertExists()
        onNodeWithTag(TestTags.RATES_SEARCH).performTextInput("CHF")
        onNodeWithTag(TestTags.rateRow("CHF")).assertExists()
        onNodeWithTag(TestTags.rateRow("USD")).assertDoesNotExist()

        runOnIdle {
            pair = CurrencyPair("EUR", "PLN")
            token = 1L
            openDetail = false
        }

        onNodeWithTag(TestTags.RATES_SCREEN).assertExists()
        onNodeWithTag(TestTags.rateRow("CHF")).assertExists()
        onNodeWithTag(TestTags.rateRow("USD")).assertDoesNotExist()
    }

    @Test
    fun repeatedWidgetTapWithANewTokenKeepsRootDetail() = runComposeUiTest {
        val repository = navigationRepository()
        val selectedPair = SelectedPair(FakePairPreferences())
        val ratesViewModel = ExchangeRatesViewModel(repository, selectedPair)
        val detailViewModel = RateDetailViewModel(repository, selectedPair, FakeTimeProvider())
        var token by mutableLongStateOf(1L)

        setContent {
            PairwiseTheme {
                PairwiseAppContent(
                    initialPair = CurrencyPair("GBP", "CHF"),
                    initialPairToken = token,
                    initialOpenDetail = true,
                    ratesViewModel = ratesViewModel,
                    detailViewModel = detailViewModel,
                )
            }
        }

        onNodeWithTag(TestTags.DETAIL_SCREEN).assertExists()
        onNodeWithTag(TestTags.DETAIL_BACK).assertDoesNotExist()

        runOnIdle { token = 2L }

        onNodeWithTag(TestTags.DETAIL_SCREEN).assertExists()
        onNodeWithTag(TestTags.DETAIL_BACK).assertDoesNotExist()
        onNodeWithTag(TestTags.RATES_SCREEN).assertDoesNotExist()
    }
}

private fun navigationRepository() = FakeExchangeRatesRepository(
    rateResult = Result.success(
        PairRate("EUR", "CHF", LocalDate(2026, 11, 6), 0.9412),
    ),
    seriesResult = Result.success(previewDetailSeries),
)
