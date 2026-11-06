package uk.org.tomek.talary.networking

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import uk.org.tomek.talary.networking.api.remote.FrankfurterApiImpl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FrankfurterApiTest {

    @Test
    fun testGetCurrencies() = runTest {
        val jsonResponse = """{"EUR":"Euro","USD":"United States Dollar","GBP":"British Pound"}"""
        val client = createHttpClient(MockEngine {
            respond(
                content = jsonResponse,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        })
        val api = FrankfurterApiImpl(client)

        val currencies = api.getCurrencies()

        assertEquals(3, currencies.size)
        assertEquals("Euro", currencies["EUR"])
        assertEquals("United States Dollar", currencies["USD"])
    }

    @Test
    fun testGetLatestRates() = runTest {
        val jsonResponse = """
            {
              "amount": 1.0,
              "base": "EUR",
              "date": "2026-03-27",
              "rates": {
                "USD": 1.0825,
                "GBP": 0.854
              }
            }
        """.trimIndent()

        val client = createHttpClient(MockEngine { request ->
            assertTrue(request.url.encodedPath.endsWith("/latest"))
            assertEquals("EUR", request.url.parameters["base"])
            assertEquals("USD,GBP", request.url.parameters["symbols"])

            respond(
                content = jsonResponse,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        })
        val api = FrankfurterApiImpl(client)

        val response = api.getLatestRates(base = "EUR", symbols = listOf("USD", "GBP"))

        assertEquals("EUR", response.base)
        assertEquals("2026-03-27", response.date)
        assertEquals(1.0825, response.rates["USD"])
        assertEquals(0.854, response.rates["GBP"])
    }

    @Test
    fun testGetTimeseriesRates() = runTest {
        val jsonResponse = """
            {
              "amount": 1.0,
              "base": "EUR",
              "start_date": "2026-01-01",
              "end_date": "2026-01-05",
              "rates": {
                "2026-01-02": { "USD": 1.09 },
                "2026-01-05": { "USD": 1.085 }
              }
            }
        """.trimIndent()

        val client = createHttpClient(MockEngine { request ->
            assertTrue(request.url.encodedPath.endsWith("/2026-01-01..2026-01-05"))

            respond(
                content = jsonResponse,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        })
        val api = FrankfurterApiImpl(client)

        val response = api.getTimeseriesRates(startDate = "2026-01-01", endDate = "2026-01-05")

        assertEquals("EUR", response.base)
        assertEquals("2026-01-01", response.startDate)
        assertEquals("2026-01-05", response.endDate)
        assertEquals(2, response.rates.size)
        assertEquals(1.09, response.rates["2026-01-02"]?.get("USD"))
    }
}
