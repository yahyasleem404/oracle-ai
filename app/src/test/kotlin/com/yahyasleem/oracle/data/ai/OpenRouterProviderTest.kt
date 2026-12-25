package com.yahyasleem.oracle.data.ai

import com.yahyasleem.oracle.domain.ai.AiErrorKind
import com.yahyasleem.oracle.domain.ai.AiProviderException
import com.yahyasleem.oracle.domain.ai.ChatMessage
import com.yahyasleem.oracle.domain.ai.ChatRequest
import com.yahyasleem.oracle.domain.ai.ChatRole
import com.yahyasleem.oracle.domain.ai.ChatStreamEvent
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class OpenRouterProviderTest {
    private lateinit var server: MockWebServer
    private lateinit var provider: OpenRouterProvider

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        provider = OpenRouterProvider(
            client = OpenRouterProvider.defaultClient(),
            baseUrl = server.url("/api/v1").toString().trimEnd('/'),
        )
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun listModels_parsesCatalogueMetadata() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {"data":[
                  {"id":"openai/gpt-x","name":"GPT X","context_length":128000,
                   "pricing":{"prompt":"0.000001","completion":"0.000002"}},
                  {"id":"free/model","name":null,"context_length":32000,
                   "pricing":{"prompt":"0","completion":"0"}}
                ]}
                """.trimIndent(),
            ),
        )

        val models = provider.listModels(apiKey = "test-key-value")

        assertEquals(2, models.size)
        assertEquals("openai/gpt-x", models[0].id)
        assertEquals("GPT X", models[0].displayName)
        assertEquals(128_000L, models[0].contextLength)
        assertEquals("0.000001", models[0].promptPricePerTokenUsd)
        assertEquals("free/model", models[1].displayName)
        val request = server.takeRequest()
        assertTrue(request.path!!.contains("/api/v1/models"))
        assertEquals("Bearer test-key-value", request.getHeader("Authorization"))
    }

    @Test
    fun listModels_serverError_throwsServerError() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(503).setBody("{\"error\":{}}"))

        try {
            provider.listModels()
            fail("expected AiProviderException")
        } catch (e: AiProviderException) {
            assertEquals(AiErrorKind.SERVER_ERROR, e.kind)
            assertEquals(503, e.httpStatus)
        }
    }

    @Test
    fun validateApiKey_parsesKeyInfoWithoutExposingKey() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {"data":{"label":"my-key...abcd","usage":1.25,"limit":10.0,
                 "limit_remaining":8.75,"is_free_tier":false}}
                """.trimIndent(),
            ),
        )

        val info = provider.validateApiKey("test-key-value")

        assertEquals("my-key...abcd", info.label)
        assertEquals(1.25, info.usageUsd)
        assertEquals(10.0, info.limitUsd)
        assertEquals(8.75, info.limitRemainingUsd)
        assertEquals(false, info.isFreeTier)
        val request = server.takeRequest()
        assertEquals("/api/v1/key", request.path)
        assertEquals("Bearer test-key-value", request.getHeader("Authorization"))
    }

    @Test
    fun validateApiKey_401_throwsAuthenticationWithoutKeyInMessage() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(401)
                .setBody("{\"error\":{\"code\":401,\"message\":\"Invalid API key\"}}"),
        )

        try {
            provider.validateApiKey("test-secret-value")
            fail("expected AiProviderException")
        } catch (e: AiProviderException) {
            assertEquals(AiErrorKind.AUTHENTICATION_FAILED, e.kind)
            assertFalse(e.message.orEmpty().contains("test-secret-value"))
            assertFalse(e.toString().contains("test-secret-value"))
        }
    }

    @Test
    fun streamChat_emitsDeltasAndCompletedSkippingComments() = runBlocking {
        val sse = """
            : OPENROUTER PROCESSING

            data: {"id":"gen-1","choices":[{"delta":{"content":"Hel"},"finish_reason":null}]}

            data: {"id":"gen-1","choices":[{"delta":{"content":"lo"},"finish_reason":"stop"}]}

            data: [DONE]

        """.trimIndent()
        server.enqueue(
            MockResponse().setResponseCode(200)
                .setHeader("Content-Type", "text/event-stream")
                .setBody(sse),
        )

        val events = provider.streamChat(sampleRequest(), apiKey = "test-key-value").toList()

        val deltas = events.filterIsInstance<ChatStreamEvent.Delta>().map { it.text }
        assertEquals(listOf("Hel", "lo"), deltas)
        assertEquals(
            ChatStreamEvent.Completed("stop"),
            events.filterIsInstance<ChatStreamEvent.Completed>().single(),
        )
        val request = server.takeRequest()
        assertEquals("/api/v1/chat/completions", request.path)
        assertEquals("Bearer test-key-value", request.getHeader("Authorization"))
        val sentBody = request.body.readUtf8()
        assertTrue(sentBody.contains("\"stream\":true"))
        assertTrue(sentBody.contains("test/model-a"))
        assertTrue(sentBody.contains("Say hello"))
    }

    @Test
    fun streamChat_midStreamErrorChunk_throwsMappedRateLimit() = runBlocking {
        val sse = """
            data: {"id":"gen-1","error":{"code":429,"message":"Rate limit exceeded"},"choices":[{"index":0,"delta":{"content":""},"finish_reason":"error"}]}

        """.trimIndent()
        server.enqueue(MockResponse().setResponseCode(200).setBody(sse))

        try {
            provider.streamChat(sampleRequest(), apiKey = "test-key-value").toList()
            fail("expected AiProviderException")
        } catch (e: AiProviderException) {
            assertEquals(AiErrorKind.RATE_LIMITED, e.kind)
            assertEquals(429, e.httpStatus)
            assertFalse(e.message.orEmpty().contains("test-key-value"))
        }
    }

    @Test
    fun streamChat_http429_throwsRateLimitedWithRetryAfter() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(429)
                .setHeader("Retry-After", "7")
                .setBody("{\"error\":{\"code\":429,\"message\":\"slow down\"}}"),
        )

        try {
            provider.streamChat(sampleRequest(), apiKey = "test-key-value").toList()
            fail("expected AiProviderException")
        } catch (e: AiProviderException) {
            assertEquals(AiErrorKind.RATE_LIMITED, e.kind)
            assertEquals(7L, e.retryAfterSeconds)
        }
    }

    @Test
    fun streamChat_malformedChunk_throwsMalformedResponse() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("data: not-json\n\n"))

        try {
            provider.streamChat(sampleRequest(), apiKey = "test-key-value").toList()
            fail("expected AiProviderException")
        } catch (e: AiProviderException) {
            assertEquals(AiErrorKind.MALFORMED_RESPONSE, e.kind)
        }
    }

    @Test
    fun streamChat_cancellationCancelsUnderlyingCall() = runBlocking {
        val body = """
            data: {"choices":[{"delta":{"content":"chunk"},"finish_reason":null}]}

            data: [DONE]

        """.trimIndent()
        server.enqueue(
            MockResponse().setResponseCode(200)
                .setBody(body)
                // Deliver slowly so the client is blocked mid-stream when cancelled.
                .throttleBody(16, 2, TimeUnit.SECONDS),
        )

        val job = launch(Dispatchers.IO) {
            provider.streamChat(sampleRequest(), apiKey = "test-key-value").toList()
        }
        delay(400)
        job.cancel()
        withTimeout(3_000) { job.cancelAndJoin() }

        assertTrue(job.isCancelled)
    }

    private fun sampleRequest(): ChatRequest = ChatRequest(
        modelId = "test/model-a",
        messages = listOf(ChatMessage(ChatRole.USER, "Say hello")),
    )
}
