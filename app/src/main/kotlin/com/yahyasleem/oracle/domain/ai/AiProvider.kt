package com.yahyasleem.oracle.domain.ai

import kotlinx.coroutines.flow.Flow

/**
 * Provider-neutral AI contracts. UI and ViewModel layers depend only on
 * these types; provider-specific request/response shapes live in the
 * adapter under `data.ai`.
 */

/** A model offered by a provider. Metadata fields are null when unavailable. */
data class AiModel(
    val id: String,
    val displayName: String,
    val contextLength: Long? = null,
    /** USD per input token as reported by the provider, kept as reported. */
    val promptPricePerTokenUsd: String? = null,
    /** USD per output token as reported by the provider, kept as reported. */
    val completionPricePerTokenUsd: String? = null,
)

/** Result of validating credentials with a provider. Never contains the key. */
data class ApiKeyInfo(
    val label: String? = null,
    val usageUsd: Double? = null,
    val limitUsd: Double? = null,
    val limitRemainingUsd: Double? = null,
    val isFreeTier: Boolean? = null,
)

enum class ChatRole {
    SYSTEM,
    USER,
    ASSISTANT,
}

data class ChatMessage(
    val role: ChatRole,
    val content: String,
)

data class ChatRequest(
    val modelId: String,
    val messages: List<ChatMessage>,
)

sealed interface ChatStreamEvent {
    data class Delta(val text: String) : ChatStreamEvent

    data class Completed(val finishReason: String? = null) : ChatStreamEvent
}

enum class AiErrorKind {
    AUTHENTICATION_FAILED,
    RATE_LIMITED,
    PAYMENT_REQUIRED,
    SERVER_ERROR,
    CLIENT_ERROR,
    CONNECTIVITY_FAILED,
    MALFORMED_RESPONSE,
    UNKNOWN,
}

/**
 * Provider failure with a neutral category. Messages are generic by
 * construction: they never include credentials, request bodies, or raw
 * provider response bodies.
 */
class AiProviderException(
    val kind: AiErrorKind,
    val httpStatus: Int? = null,
    val retryAfterSeconds: Long? = null,
) : Exception("AI provider request failed ($kind)")

/**
 * A chat/model provider. Implementations must propagate coroutine
 * cancellation to the underlying transport and must not silently retry
 * generation requests.
 */
interface AiProvider {
    val providerId: String
    val displayName: String

    /** Validates [apiKey] against the provider's authenticated endpoint. */
    suspend fun validateApiKey(apiKey: String): ApiKeyInfo

    /** Lists available models. [apiKey] is optional where the catalogue is public. */
    suspend fun listModels(apiKey: String? = null): List<AiModel>

    /** Streams a chat completion; [apiKey] must never be logged or exposed. */
    fun streamChat(request: ChatRequest, apiKey: String): Flow<ChatStreamEvent>
}

/** Encrypted-at-rest storage for the user's API key. */
interface ApiKeyStore {
    fun loadApiKey(): String?

    fun saveApiKey(apiKey: String)

    fun clearApiKey()

    fun hasApiKey(): Boolean = !loadApiKey().isNullOrBlank()
}

/** Persists the user's selected model id (not a secret). */
interface SelectedModelStore {
    fun selectedModelId(): String?

    fun setSelectedModelId(modelId: String?)

    fun clearSelectedModel() = setSelectedModelId(null)
}
