package uk.org.tomek.pairwise.networking

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.PairRate
import uk.org.tomek.pairwise.domain.model.RatePoint
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.domain.rates.RatesError
import uk.org.tomek.pairwise.domain.rates.asRatesError
import uk.org.tomek.pairwise.networking.api.remote.FrankfurterApi
import uk.org.tomek.pairwise.networking.api.remote.FrankfurterApiImpl
import uk.org.tomek.pairwise.networking.model.FrankfurterCurrencyResponse
import uk.org.tomek.pairwise.networking.model.FrankfurterRateResponse
import uk.org.tomek.pairwise.networking.repository.ExchangeRatesRepositoryImpl
import uk.org.tomek.pairwise.networking.repository.isoDateMinusDays
import kotlin.getOrThrow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExchangeRatesRepositoryImplTest {

    @Test
    fun testGetCurrenciesSuccess() = runTest {
        val jsonResponse = """
            [
              {"iso_code":"EUR","name":"Euro","symbol":"€","type":"currency"},
              {"iso_code":"USD","name":"United States Dollar","symbol":"$","type":"currency"}
            ]
        """.trimIndent()
        val client = createHttpClient(
            MockEngine {
                respondJson(jsonResponse)
            },
        )
        val repository = ExchangeRatesRepositoryImpl(FrankfurterApiImpl(client))

        val result = repository.getCurrencies()

        assertTrue(result.isSuccess)
        val currencies = result.getOrThrow()
        assertEquals(2, currencies.size)
        assertEquals("EUR", currencies[0].code)
        assertEquals("Euro", currencies[0].name)
    }

    @Test
    fun testGetBoardBuildsOneRowPerQuoteWithTheDailyChange() = runTest {
        var calls = 0
        val client = createHttpClient(
            MockEngine { request ->
                calls += 1
                when (calls) {
                    1 -> {
                        // The first call asks for the latest published date.
                        assertEquals("EUR", request.url.parameters["base"])
                        assertNull(request.url.parameters["from"])
                        assertNull(request.url.parameters["to"])
                        respondJson(
                            """
                        [
                          {"date":"2026-11-06","base":"EUR","quote":"PLN","rate":4.31},
                          {"date":"2026-11-06","base":"EUR","quote":"USD","rate":1.09}
                        ]
                            """.trimIndent(),
                        )
                    }

                    else -> {
                        // The window spans seven calendar days ending at the latest date.
                        assertEquals("2026-10-31", request.url.parameters["from"])
                        assertEquals("2026-11-06", request.url.parameters["to"])
                        respondJson(
                            """
                        [
                          {"date":"2026-10-31","base":"EUR","quote":"PLN","rate":4.10},
                          {"date":"2026-11-04","base":"EUR","quote":"PLN","rate":4.20},
                          {"date":"2026-11-06","base":"EUR","quote":"PLN","rate":4.31},
                          {"date":"2026-10-31","base":"EUR","quote":"USD","rate":1.00},
                          {"date":"2026-11-04","base":"EUR","quote":"USD","rate":1.05},
                          {"date":"2026-11-06","base":"EUR","quote":"USD","rate":1.09}
                        ]
                            """.trimIndent(),
                        )
                    }
                }
            },
        )
        val repository = ExchangeRatesRepositoryImpl(FrankfurterApiImpl(client))

        val board = repository.getBoard(base = "EUR").getOrThrow()

        assertEquals(2, calls)
        assertEquals(listOf("USD", "PLN"), board.map { it.code })
        assertEquals(1.09, board.first { it.code == "USD" }.rate)
        // (1.09 - 1.05) / 1.05: the previous observation, not the first rate in the window.
        assertEquals(3.8095238095, board.first { it.code == "USD" }.deltaPct!!, 1e-9)
        assertEquals(LocalDate(2026, 11, 6), board.first { it.code == "USD" }.date)
    }

    @Test
    fun testGetBoardReturnsNothingWhenTheServiceHasNoRates() = runTest {
        val client = createHttpClient(MockEngine { respondJson("[]") })
        val repository = ExchangeRatesRepositoryImpl(FrankfurterApiImpl(client))

        val board = repository.getBoard(base = "EUR").getOrThrow()

        assertTrue(board.isEmpty())
    }

    @Test
    fun testGetBoardSkipsRowsWithUnparsableDates() = runTest {
        var calls = 0
        val client = createHttpClient(
            MockEngine { request ->
                calls += 1
                when (calls) {
                    1 -> respondJson(
                        """
                    [
                      {"date":"2026-11-06","base":"EUR","quote":"USD","rate":1.09}
                    ]
                        """.trimIndent(),
                    )

                    else -> respondJson(
                        """
                    [
                      {"date":"not-a-date","base":"EUR","quote":"GBP","rate":0.85},
                      {"date":"2026-11-06","base":"EUR","quote":"USD","rate":1.09}
                    ]
                        """.trimIndent(),
                    )
                }
            },
        )
        val repository = ExchangeRatesRepositoryImpl(FrankfurterApiImpl(client))

        val board = repository.getBoard(base = "EUR").getOrThrow()

        assertEquals(listOf("USD"), board.map { it.code })
    }

    @Test
    fun testNetworkFailureReturnsResultFailure() = runTest {
        val client = createHttpClient(
            MockEngine {
                respond(
                    content = "Internal Server Error",
                    status = HttpStatusCode.InternalServerError,
                )
            },
        )
        val repository = ExchangeRatesRepositoryImpl(FrankfurterApiImpl(client))

        val result = repository.getCurrencies()

        assertTrue(result.isFailure)
    }

    @Test
    fun testCancellationExceptionIsRethrown() = runTest {
        val failingApi = object : FrankfurterApi {
            override suspend fun getCurrencies(): List<FrankfurterCurrencyResponse> =
                throw CancellationException("Coroutine cancelled")

            override suspend fun getRate(base: String, quote: String): FrankfurterRateResponse =
                throw CancellationException("Coroutine cancelled")

            override suspend fun getRates(
                date: String?,
                from: String?,
                to: String?,
                base: String,
                quotes: List<String>?,
                group: String?,
            ): List<FrankfurterRateResponse> = throw CancellationException("Coroutine cancelled")
        }
        val repository = ExchangeRatesRepositoryImpl(failingApi)

        assertFailsWith<CancellationException> {
            repository.getCurrencies()
        }
    }

    @Test
    fun testGetRateMapsThePairEndpoint() = runTest {
        val client = createHttpClient(
            MockEngine { request ->
                assertEquals("/v2/rate/EUR/CHF", request.url.encodedPath)
                respondJson("""{"date":"2026-11-12","base":"EUR","quote":"CHF","rate":0.92323}""")
            },
        )
        val repository = ExchangeRatesRepositoryImpl(FrankfurterApiImpl(client))

        val rate = repository.getRate("EUR", "CHF").getOrThrow()

        assertEquals(
            PairRate("EUR", "CHF", LocalDate(2026, 11, 12), 0.92323),
            rate,
        )
    }

    @Test
    fun testGetSeriesRequestsThePeriodWindowAndFiltersTheQuote() = runTest {
        val client = createHttpClient(
            MockEngine { request ->
                assertEquals("2026-10-06", request.url.parameters["from"])
                assertEquals("2026-11-06", request.url.parameters["to"])
                assertEquals("CHF", request.url.parameters["quotes"])
                assertNull(request.url.parameters["group"])
                respondJson(
                    """
                [
                  {"date":"2026-11-06","base":"EUR","quote":"CHF","rate":0.9231},
                  {"date":"2026-10-06","base":"EUR","quote":"CHF","rate":0.9180},
                  {"date":"2026-11-05","base":"EUR","quote":"USD","rate":1.11},
                  {"date":"not-a-date","base":"EUR","quote":"CHF","rate":1.0}
                ]
                    """.trimIndent(),
                )
            },
        )
        val repository = ExchangeRatesRepositoryImpl(FrankfurterApiImpl(client))

        val points = repository
            .getSeries("EUR", "CHF", ChartPeriod.M1, LocalDate(2026, 11, 6))
            .getOrThrow()

        assertEquals(
            listOf(
                RatePoint(LocalDate(2026, 10, 6), 0.9180),
                RatePoint(LocalDate(2026, 11, 6), 0.9231),
            ),
            points,
        )
    }

    @Test
    fun testGetSeriesSendsTheGroupForLongRanges() = runTest {
        val client = createHttpClient(
            MockEngine { request ->
                assertEquals("2021-11-06", request.url.parameters["from"])
                assertEquals("month", request.url.parameters["group"])
                respondJson(
                    """[{"date":"2026-11-01","base":"EUR","quote":"CHF","rate":0.92}]""",
                )
            },
        )
        val repository = ExchangeRatesRepositoryImpl(FrankfurterApiImpl(client))

        val points = repository
            .getSeries("EUR", "CHF", ChartPeriod.Y5, LocalDate(2026, 11, 6))
            .getOrThrow()

        assertEquals(1, points.size)
    }

    @Test
    fun testNotFoundIsReportedAsATypedError() = runTest {
        val client = createHttpClient(
            MockEngine {
                respond(
                    content = """{"status":404,"message":"not found"}""",
                    status = HttpStatusCode.NotFound,
                    headers = io.ktor.http.headersOf(
                        io.ktor.http.HttpHeaders.ContentType,
                        "application/json",
                    ),
                )
            },
        )
        val repository = ExchangeRatesRepositoryImpl(FrankfurterApiImpl(client))

        val result = repository.getRate("EUR", "XYZ")

        assertTrue(result.isFailure)
        assertEquals(
            RatesError.NotFound,
            checkNotNull(result.exceptionOrNull()).asRatesError(),
        )
    }

    @Test
    fun testGetSnapshotUsesTheWeekWindowAndPreviousObservation() = runTest {
        val client = createHttpClient(
            MockEngine { request ->
                assertEquals("2026-10-29", request.url.parameters["from"])
                assertEquals("2026-11-06", request.url.parameters["to"])
                assertEquals("EUR", request.url.parameters["base"])
                assertEquals("CHF", request.url.parameters["quotes"])
                respondJson(
                    """
                [
                  {"date":"2026-11-04","base":"EUR","quote":"CHF","rate":0.9200},
                  {"date":"2026-11-06","base":"EUR","quote":"CHF","rate":0.9231}
                ]
                    """.trimIndent(),
                )
            },
        )
        val repository = ExchangeRatesRepositoryImpl(FrankfurterApiImpl(client))

        val snapshot = repository
            .getSnapshot("EUR", "CHF", LocalDate(2026, 11, 6))
            .getOrThrow()

        assertEquals("EUR", snapshot.base)
        assertEquals("CHF", snapshot.quote)
        assertEquals(0.9231, snapshot.rate)
        assertEquals((0.9231 - 0.9200) / 0.9200 * 100.0, snapshot.deltaPct!!, 1e-9)
        assertEquals(LocalDate(2026, 11, 6), snapshot.date)
        assertEquals(
            listOf(
                RatePoint(LocalDate(2026, 11, 4), 0.9200),
                RatePoint(LocalDate(2026, 11, 6), 0.9231),
            ),
            snapshot.series,
        )
        assertEquals((0.9231 - 0.9200) / 0.9200 * 100.0, snapshot.weekDeltaPct!!, 1e-9)
    }

    @Test
    fun testGetSnapshotHasNoDeltaWithOneObservation() = runTest {
        val client = createHttpClient(
            MockEngine {
                respondJson(
                    """[{"date":"2026-11-06","base":"EUR","quote":"CHF","rate":0.9231}]""",
                )
            },
        )
        val repository = ExchangeRatesRepositoryImpl(FrankfurterApiImpl(client))

        val snapshot = repository
            .getSnapshot("EUR", "CHF", LocalDate(2026, 11, 6))
            .getOrThrow()

        assertEquals(0.9231, snapshot.rate)
        assertNull(snapshot.deltaPct)
        assertNull(snapshot.weekDeltaPct)
        assertEquals(listOf(RatePoint(LocalDate(2026, 11, 6), 0.9231)), snapshot.series)
    }

    @Test
    fun testGetSnapshotReportsNotFoundWhenTheServiceHasNoRows() = runTest {
        val client = createHttpClient(MockEngine { respondJson("[]") })
        val repository = ExchangeRatesRepositoryImpl(FrankfurterApiImpl(client))

        val result = repository.getSnapshot("EUR", "XYZ", LocalDate(2026, 11, 6))

        assertTrue(result.isFailure)
        assertEquals(
            RatesError.NotFound,
            checkNotNull(result.exceptionOrNull()).asRatesError(),
        )
    }

    @Test
    fun testGetSnapshotForTheSameCurrencyNeedsNoRequest() = runTest {
        val client = createHttpClient(
            MockEngine {
                error("same-currency snapshot must not call the service")
            },
        )
        val repository = ExchangeRatesRepositoryImpl(FrankfurterApiImpl(client))

        val snapshot = repository
            .getSnapshot("CHF", "CHF", LocalDate(2026, 11, 6))
            .getOrThrow()

        assertEquals(1.0, snapshot.rate)
        assertEquals(0.0, snapshot.deltaPct)
        assertEquals(0.0, snapshot.weekDeltaPct)
        assertEquals(LocalDate(2026, 11, 6), snapshot.date)
        assertEquals(listOf(RatePoint(LocalDate(2026, 11, 6), 1.0)), snapshot.series)
    }

    @Test
    fun isoDateMinusDaysCrossesYearBoundary() {
        assertEquals("2025-12-27", isoDateMinusDays("2026-01-03", 7))
        assertEquals("2025-12-31", isoDateMinusDays("2026-01-01", 1))
    }

    @Test
    fun isoDateMinusDaysHandlesLeapDay() {
        assertEquals("2024-02-29", isoDateMinusDays("2024-03-07", 7))
        assertEquals("2024-02-23", isoDateMinusDays("2024-03-01", 7))
    }

    @Test
    fun isoDateMinusDaysRejectsMalformedInput() {
        assertNull(isoDateMinusDays("not-a-date", 7))
        assertNull(isoDateMinusDays("2026-02-30", 7))
        assertNull(isoDateMinusDays("2026-13-01", 7))
    }
}
