package uk.org.tomek.pairwise.networking

import io.ktor.client.call.body
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@Serializable
private data class Message(val message: String)

class HttpClientFactoryTest {

    @Test
    fun createHttpClientDecodesJsonResponses() = runTest {
        val client = createHttpClient(
            MockEngine {
                respond(
                    content = """{"message":"hello"}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            },
        )

        val message = client.get("https://example.test/message").body<Message>()

        assertEquals("hello", message.message)
    }

    @Test
    fun createHttpClientThrowsOnHttpErrors() = runTest {
        val client = createHttpClient(
            MockEngine {
                respond(
                    content = "Internal Server Error",
                    status = HttpStatusCode.InternalServerError,
                )
            },
        )

        assertFailsWith<ServerResponseException> {
            client.get("https://example.test/message")
        }
    }
}
