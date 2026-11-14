package uk.org.tomek.pairwise.networking

import io.ktor.client.engine.mock.MockEngine
import kotlinx.coroutines.test.runTest
import uk.org.tomek.pairwise.networking.api.remote.FrankfurterApiImpl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FrankfurterApiTest {

    @Test
    fun getCurrenciesReadsTheV2ArrayShape() = runTest {
        val json = """
            [
              {"iso_code":"EUR","name":"Euro","symbol":"€","type":"currency"},
              {"iso_code":"USD","name":"United States Dollar","symbol":"$","type":"currency"}
            ]
        """.trimIndent()
        val client = createHttpClient(
            MockEngine { request ->
                assertTrue(request.url.encodedPath.endsWith("/v2/currencies"))
                respondJson(json)
            },
        )
        val api = FrankfurterApiImpl(client)

        val currencies = api.getCurrencies()

        assertEquals(listOf("EUR", "USD"), currencies.map { it.isoCode })
        assertEquals("Euro", currencies.first().name)
        assertEquals("€", currencies.first().symbol)
    }

    @Test
    fun getRateUsesThePairPath() = runTest {
        val client = createHttpClient(
            MockEngine { request ->
                assertTrue(request.url.encodedPath.endsWith("/v2/rate/EUR/USD"))
                respondJson("""{"date":"2026-11-06","base":"EUR","quote":"USD","rate":1.122}""")
            },
        )
        val api = FrankfurterApiImpl(client)

        val rate = api.getRate("EUR", "USD")

        assertEquals("EUR", rate.base)
        assertEquals("USD", rate.quote)
        assertEquals(1.122, rate.rate)
    }

    @Test
    fun getRatesSendsWindowBaseQuotesAndGroup() = runTest {
        val client = createHttpClient(
            MockEngine { request ->
                assertTrue(request.url.encodedPath.endsWith("/v2/rates"))
                assertNull(request.url.parameters["date"])
                assertEquals("2025-11-06", request.url.parameters["from"])
                assertEquals("2026-11-06", request.url.parameters["to"])
                assertEquals("EUR", request.url.parameters["base"])
                assertEquals("USD", request.url.parameters["quotes"])
                assertEquals("week", request.url.parameters["group"])
                respondJson(
                    """[{"date":"2025-11-05","base":"EUR","quote":"USD","rate":1.1523}]""",
                )
            },
        )
        val api = FrankfurterApiImpl(client)

        val rows = api.getRates(
            from = "2025-11-06",
            to = "2026-11-06",
            base = "EUR",
            quotes = listOf("USD"),
            group = "week",
        )

        assertEquals(1, rows.size)
        assertEquals(1.1523, rows.single().rate)
    }

    @Test
    fun getRatesSendsDateForASingleDay() = runTest {
        val client = createHttpClient(
            MockEngine { request ->
                assertTrue(request.url.encodedPath.endsWith("/v2/rates"))
                assertEquals("2026-03-27", request.url.parameters["date"])
                assertNull(request.url.parameters["from"])
                assertNull(request.url.parameters["to"])
                assertEquals("EUR", request.url.parameters["base"])
                respondJson("[]")
            },
        )

        FrankfurterApiImpl(client).getRates(date = "2026-03-27", base = "EUR")
    }

    @Test
    fun getRatesJoinsMultipleQuotesWithCommas() = runTest {
        val client = createHttpClient(
            MockEngine { request ->
                assertEquals("USD,GBP", request.url.parameters["quotes"])
                respondJson("[]")
            },
        )

        FrankfurterApiImpl(client).getRates(base = "EUR", quotes = listOf("USD", "GBP"))
    }

    @Test
    fun getRatesOmitsOptionalParametersWhenAbsent() = runTest {
        val client = createHttpClient(
            MockEngine { request ->
                assertNull(request.url.parameters["date"])
                assertNull(request.url.parameters["from"])
                assertNull(request.url.parameters["to"])
                assertEquals("EUR", request.url.parameters["base"])
                assertNull(request.url.parameters["quotes"])
                assertNull(request.url.parameters["group"])
                respondJson("[]")
            },
        )

        FrankfurterApiImpl(client).getRates(base = "EUR")
    }
}
