package uk.org.tomek.talary.networking

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import uk.org.tomek.talary.networking.api.remote.FrankfurterApi
import uk.org.tomek.talary.networking.api.remote.FrankfurterApiImpl
import uk.org.tomek.talary.networking.dto.FrankfurterRatesResponse
import uk.org.tomek.talary.networking.dto.FrankfurterTimeseriesResponse
import uk.org.tomek.talary.networking.repository.ExchangeRatesRepositoryImpl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ExchangeRatesRepositoryImplTest {

    @Test
    fun testGetCurrenciesSuccess() = runTest {
        val jsonResponse = """{"EUR":"Euro","USD":"United States Dollar"}"""
        val client = createHttpClient(MockEngine {
            respond(
                content = jsonResponse,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        })
        val repository = ExchangeRatesRepositoryImpl(FrankfurterApiImpl(client))

        val result = repository.getCurrencies()

        assertTrue(result.isSuccess)
        val currencies = result.getOrThrow()
        assertEquals(2, currencies.size)
        assertEquals("EUR", currencies[0].code)
        assertEquals("Euro", currencies[0].name)
    }

    @Test
    fun testGetLatestRatesSuccess() = runTest {
        val jsonResponse = """
            {
              "amount": 1.0,
              "base": "EUR",
              "date": "2026-03-27",
              "rates": { "PLN": 4.31 }
            }
        """.trimIndent()
        val client = createHttpClient(MockEngine {
            respond(
                content = jsonResponse,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        })
        val repository = ExchangeRatesRepositoryImpl(FrankfurterApiImpl(client))

        val result = repository.getLatestRates(baseCurrency = "EUR", symbols = listOf("PLN"))

        assertTrue(result.isSuccess)
        val rates = result.getOrThrow()
        assertEquals("EUR", rates.baseCurrency)
        assertEquals("2026-03-27", rates.date)
        assertEquals(4.31, rates.rates["PLN"])
    }

    @Test
    fun testNetworkFailureReturnsResultFailure() = runTest {
        val client = createHttpClient(MockEngine {
            respond(
                content = "Internal Server Error",
                status = HttpStatusCode.InternalServerError,
            )
        })
        val repository = ExchangeRatesRepositoryImpl(FrankfurterApiImpl(client))

        val result = repository.getCurrencies()

        assertTrue(result.isFailure)
    }

    @Test
    fun testCancellationExceptionIsRethrown() = runTest {
        val failingApi = object : FrankfurterApi {
            override suspend fun getCurrencies(): Map<String, String> {
                throw CancellationException("Coroutine cancelled")
            }
            override suspend fun getLatestRates(base: String?, symbols: List<String>?): FrankfurterRatesResponse {
                throw CancellationException("Coroutine cancelled")
            }
            override suspend fun getHistoricalRates(date: String, base: String?, symbols: List<String>?): FrankfurterRatesResponse {
                throw CancellationException("Coroutine cancelled")
            }
            override suspend fun getTimeseriesRates(startDate: String, endDate: String?, base: String?, symbols: List<String>?): FrankfurterTimeseriesResponse {
                throw CancellationException("Coroutine cancelled")
            }
        }
        val repository = ExchangeRatesRepositoryImpl(failingApi)

        assertFailsWith<CancellationException> {
            repository.getCurrencies()
        }
    }
}
