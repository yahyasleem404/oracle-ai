package com.yahyasleem.oracle.data.ai

import com.yahyasleem.oracle.domain.ai.AiErrorKind
import com.yahyasleem.oracle.domain.ai.AiModel
import com.yahyasleem.oracle.domain.ai.AiProvider
import com.yahyasleem.oracle.domain.ai.AiProviderException
import com.yahyasleem.oracle.domain.ai.ApiKeyInfo
import com.yahyasleem.oracle.domain.ai.ChatRequest
import com.yahyasleem.oracle.domain.ai.ChatStreamEvent
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.launch
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * OpenRouter adapter for [AiProvider].
 *
 * Contracts verified against the official OpenRouter documentation:
 * - `GET /api/v1/key` (Bearer auth) returns `data {label, limit,
 *   limit_remaining, usage, is_free_tier}`.
 * - `GET /api/v1/models?limit=1000` returns `data[]` models with
 *   `id`, `name`, `context_length`, and string `pricing` fields.
 * - `POST /api/v1/chat/completions` with `stream: true` returns SSE:
 *   `data:` lines holding chat chunks (`choices[0].delta.content`),
 *   `:` keep-alive comments, a terminal `[DONE]`, pre-stream JSON errors
 *   on non-2xx statuses, and mid-stream top-level `error` chunks.
 *
 * No automatic retries are configured: retrying a generation request could
 * duplicate cost. Coroutine cancellation cancels the OkHttp call.
 */
class OpenRouterProvider(
    private val client: OkHttpClient = defaultClient(),
    private val baseUrl: String = BASE_URL,
    private val json: Json = Json {
        ignoreUnknownKeys = true
        // Required so `stream: true` (the DTO default) is actually encoded.
        encodeDefaults = true
    },
) : AiProvider {

    override val providerId: String = PROVIDER_ID
    override val displayName: String = "OpenRouter"

    override suspend fun validateApiKey(apiKey: String): ApiKeyInfo {
        val request = Request.Builder()
            .url("$baseUrl/key")
            .header("Authorization", bearer(apiKey))
            .header("X-Title", APP_TITLE)
            .get()
            .build()
        val response = execute(request) { json.decodeFromString<KeyResponseDto>(it) }
        val data = response.data ?: throw AiProviderException(AiErrorKind.MALFORMED_RESPONSE)
        return ApiKeyInfo(
            label = data.label,
            usageUsd = data.usage,
            limitUsd = data.limit,
            limitRemainingUsd = data.limitRemaining,
            isFreeTier = data.isFreeTier,
        )
    }

    override suspend fun listModels(apiKey: String?): List<AiModel> {
        val builder = Request.Builder()
            .url("$baseUrl/models?limit=1000")
            .header("X-Title", APP_TITLE)
            .get()
        if (!apiKey.isNullOrBlank()) {
            builder.header("Authorization", bearer(apiKey))
        }
        val response = execute(builder.build()) { json.decodeFromString<ModelsResponseDto>(it) }
        return response.data
            .filter { it.id.isNotBlank() }
            .map { model ->
                AiModel(
                    id = model.id,
                    displayName = model.name?.takeIf { it.isNotBlank() } ?: model.id,
                    contextLength = model.contextLength,
                    promptPricePerTokenUsd = model.pricing?.prompt,
                    completionPricePerTokenUsd = model.pricing?.completion,
                )
            }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    override fun streamChat(request: ChatRequest, apiKey: String): Flow<ChatStreamEvent> =
        callbackFlow {
            val call = client.newCall(chatCompletionRequest(request, apiKey))
            var finishReason: String? = null

            suspend fun ProducerScope<ChatStreamEvent>.handleEventData(data: String): Boolean {
                val text = data.trim()
                if (text == "[DONE]") return true
                if (text.isEmpty()) return false
                val chunk = json.decodeFromString<ChatChunkDto>(text)
                chunk.error?.let { throw errorForCode(parseErrorCode(it.code)) }
                val choice = chunk.choices.firstOrNull()
                val content = choice?.delta?.content
                if (!content.isNullOrEmpty()) {
                    trySendBlocking(ChatStreamEvent.Delta(content))
                }
                choice?.finishReason?.let { reason ->
                    finishReason = reason
                    if (reason == "error") {
                        throw AiProviderException(AiErrorKind.SERVER_ERROR, httpStatus = 502)
                    }
                }
                return false
            }

            call.enqueue(
                object : Callback {
                    override fun onFailure(call: Call, e: IOException) {
                        if (call.isCanceled()) {
                            close(CancellationException("Chat stream cancelled"))
                        } else {
                            close(AiProviderException(AiErrorKind.CONNECTIVITY_FAILED))
                        }
                    }

                    override fun onResponse(call: Call, response: Response) {
                        launch {
                            try {
                                response.use { resp ->
                                    if (!resp.isSuccessful) {
                                        close(errorForStatus(resp.code, resp.header("Retry-After")))
                                        return@use
                                    }
                                    val source = resp.body?.source()
                                        ?: run {
                                            close(AiProviderException(AiErrorKind.MALFORMED_RESPONSE))
                                            return@use
                                        }
                                    val dataLines = mutableListOf<String>()
                                    var sawDone = false
                                    while (!sawDone) {
                                        val line = source.readUtf8Line() ?: break
                                        when {
                                            line.startsWith(":") -> Unit
                                            line.startsWith("data:") ->
                                                dataLines += line.substring(5).removePrefix(" ")
                                            line.isEmpty() -> {
                                                if (dataLines.isNotEmpty()) {
                                                    val data = dataLines.joinToString("\n")
                                                    dataLines.clear()
                                                    sawDone = handleEventData(data)
                                                }
                                            }
                                            else -> Unit
                                        }
                                    }
                                    if (!sawDone && dataLines.isNotEmpty()) {
                                        handleEventData(dataLines.joinToString("\n"))
                                    }
                                    trySendBlocking(ChatStreamEvent.Completed(finishReason))
                                    close()
                                }
                            } catch (e: CancellationException) {
                                close(e)
                            } catch (e: AiProviderException) {
                                close(e)
                            } catch (e: SerializationException) {
                                close(AiProviderException(AiErrorKind.MALFORMED_RESPONSE))
                            } catch (e: IOException) {
                                if (call.isCanceled()) {
                                    close(CancellationException("Chat stream cancelled"))
                                } else {
                                    close(AiProviderException(AiErrorKind.CONNECTIVITY_FAILED))
                                }
                            }
                        }
                    }
                },
            )
            try {
                awaitClose { call.cancel() }
            } finally {
                call.cancel()
            }
        }.flowOn(Dispatchers.IO)

    private fun chatCompletionRequest(request: ChatRequest, apiKey: String): Request {
        val body = json.encodeToString(
            ChatCompletionRequestDto(
                model = request.modelId,
                messages = request.messages.map { message ->
                    ChatMessageDto(
                        role = message.role.name.lowercase(),
                        content = message.content,
                    )
                },
                stream = true,
            ),
        )
        return Request.Builder()
            .url("$baseUrl/chat/completions")
            .header("Authorization", bearer(apiKey))
            .header("Accept", "text/event-stream")
            .header("HTTP-Referer", APP_REFERER)
            .header("X-Title", APP_TITLE)
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()
    }

    private suspend fun <T> execute(request: Request, parse: (String) -> T): T {
        val call = client.newCall(request)
        try {
            val body = suspendCancellableCoroutine<String> { continuation ->
                continuation.invokeOnCancellation { call.cancel() }
                call.enqueue(
                    object : Callback {
                        override fun onFailure(call: Call, e: IOException) {
                            if (continuation.isCancelled) return
                            if (call.isCanceled()) {
                                continuation.resumeWithException(
                                    CancellationException("Request cancelled"),
                                )
                            } else {
                                continuation.resumeWithException(
                                    AiProviderException(AiErrorKind.CONNECTIVITY_FAILED),
                                )
                            }
                        }

                        override fun onResponse(call: Call, response: Response) {
                            if (continuation.isCancelled) {
                                response.close()
                                return
                            }
                            response.use { resp ->
                                val text = resp.body?.string().orEmpty()
                                if (!resp.isSuccessful) {
                                    continuation.resumeWithException(
                                        errorForStatus(resp.code, resp.header("Retry-After")),
                                    )
                                } else {
                                    continuation.resume(text)
                                }
                            }
                        }
                    },
                )
            }
            return parse(body)
        } catch (e: CancellationException) {
            throw e
        } catch (e: AiProviderException) {
            throw e
        } catch (e: SerializationException) {
            throw AiProviderException(AiErrorKind.MALFORMED_RESPONSE)
        }
    }

    private fun bearer(apiKey: String): String = "Bearer ${apiKey.trim()}"

    private fun errorForStatus(status: Int, retryAfterHeader: String?): AiProviderException =
        when {
            status == 401 || status == 403 ->
                AiProviderException(AiErrorKind.AUTHENTICATION_FAILED, httpStatus = status)
            status == 402 ->
                AiProviderException(AiErrorKind.PAYMENT_REQUIRED, httpStatus = status)
            status == 429 -> AiProviderException(
                AiErrorKind.RATE_LIMITED,
                httpStatus = status,
                retryAfterSeconds = retryAfterHeader?.trim()?.toLongOrNull(),
            )
            status in 500..599 ->
                AiProviderException(AiErrorKind.SERVER_ERROR, httpStatus = status)
            status in 400..499 ->
                AiProviderException(AiErrorKind.CLIENT_ERROR, httpStatus = status)
            else -> AiProviderException(AiErrorKind.UNKNOWN, httpStatus = status)
        }

    private fun errorForCode(code: Int?): AiProviderException =
        when (code) {
            401, 403 -> AiProviderException(AiErrorKind.AUTHENTICATION_FAILED, httpStatus = code)
            402 -> AiProviderException(AiErrorKind.PAYMENT_REQUIRED, httpStatus = code)
            429 -> AiProviderException(AiErrorKind.RATE_LIMITED, httpStatus = code)
            in 500..599 -> AiProviderException(AiErrorKind.SERVER_ERROR, httpStatus = code)
            in 400..499 -> AiProviderException(AiErrorKind.CLIENT_ERROR, httpStatus = code)
            else -> AiProviderException(AiErrorKind.UNKNOWN, httpStatus = code)
        }

    private fun parseErrorCode(element: JsonElement?): Int? =
        (element as? kotlinx.serialization.json.JsonPrimitive)?.intOrNull
            ?: (element as? kotlinx.serialization.json.JsonPrimitive)
                ?.contentOrNull?.toIntOrNull()

    companion object {
        const val PROVIDER_ID = "openrouter"
        const val BASE_URL = "https://openrouter.ai/api/v1"
        private const val APP_TITLE = "ORACLE"
        private const val APP_REFERER = "https://github.com/yahyasleem404/oracle-ai"

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            // Inactivity timeout between streamed chunks, not a total cap.
            .readTimeout(60, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .build()
    }
}

@Serializable
private data class ModelsResponseDto(
    val data: List<ModelDto> = emptyList(),
)

@Serializable
private data class ModelDto(
    val id: String = "",
    val name: String? = null,
    @SerialName("context_length") val contextLength: Long? = null,
    val pricing: PricingDto? = null,
)

@Serializable
private data class PricingDto(
    val prompt: String? = null,
    val completion: String? = null,
)

@Serializable
private data class KeyResponseDto(
    val data: KeyDataDto? = null,
)

@Serializable
private data class KeyDataDto(
    val label: String? = null,
    val usage: Double? = null,
    val limit: Double? = null,
    @SerialName("limit_remaining") val limitRemaining: Double? = null,
    @SerialName("is_free_tier") val isFreeTier: Boolean? = null,
)

@Serializable
private data class ChatCompletionRequestDto(
    val model: String,
    val messages: List<ChatMessageDto>,
    val stream: Boolean = true,
)

@Serializable
private data class ChatMessageDto(
    val role: String,
    val content: String,
)

@Serializable
private data class ChatChunkDto(
    val choices: List<ChoiceDto> = emptyList(),
    val error: ErrorDto? = null,
)

@Serializable
private data class ChoiceDto(
    val delta: DeltaDto? = null,
    @SerialName("finish_reason") val finishReason: String? = null,
)

@Serializable
private data class DeltaDto(
    val content: String? = null,
)

@Serializable
private data class ErrorDto(
    val code: JsonElement? = null,
    val message: String? = null,
)
