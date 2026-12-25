package com.yahyasleem.oracle.ai

import com.yahyasleem.oracle.domain.ai.AiModel
import com.yahyasleem.oracle.domain.ai.AiProvider
import com.yahyasleem.oracle.domain.ai.AiProviderException
import com.yahyasleem.oracle.domain.ai.ApiKeyInfo
import com.yahyasleem.oracle.domain.ai.ApiKeyStore
import com.yahyasleem.oracle.domain.ai.ChatRequest
import com.yahyasleem.oracle.domain.ai.ChatStreamEvent
import com.yahyasleem.oracle.domain.ai.SelectedModelStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Deterministic in-memory provider for ViewModel tests. Keys here are fake test strings. */
class FakeAiProvider : AiProvider {
    override val providerId: String = "fake"
    override val displayName: String = "Fake"

    var models: List<AiModel> = listOf(
        AiModel(id = "test/model-a", displayName = "Model A", contextLength = 128_000),
        AiModel(id = "test/model-b", displayName = "Model B", contextLength = 32_000),
    )
    var modelsError: AiProviderException? = null
    var validateError: AiProviderException? = null
    var validateResult: ApiKeyInfo = ApiKeyInfo(
        label = "test-key...abcd",
        usageUsd = 1.25,
        limitUsd = 10.0,
        limitRemainingUsd = 8.75,
        isFreeTier = false,
    )
    var streamHandler: (ChatRequest) -> Flow<ChatStreamEvent> = {
        flowOf(
            ChatStreamEvent.Delta("Hello"),
            ChatStreamEvent.Delta(" world"),
            ChatStreamEvent.Completed("stop"),
        )
    }

    val validatedKeys = mutableListOf<String>()
    val chatRequests = mutableListOf<ChatRequest>()
    var listModelsCalls = 0

    override suspend fun validateApiKey(apiKey: String): ApiKeyInfo {
        validatedKeys += apiKey
        validateError?.let { throw it }
        return validateResult
    }

    override suspend fun listModels(apiKey: String?): List<AiModel> {
        listModelsCalls++
        modelsError?.let { throw it }
        return models
    }

    override fun streamChat(request: ChatRequest, apiKey: String): Flow<ChatStreamEvent> {
        chatRequests += request
        return streamHandler(request)
    }
}

class InMemoryApiKeyStore(initialKey: String? = null) : ApiKeyStore {
    var storedKey: String? = initialKey

    override fun loadApiKey(): String? = storedKey

    override fun saveApiKey(apiKey: String) {
        storedKey = apiKey
    }

    override fun clearApiKey() {
        storedKey = null
    }
}

class InMemorySelectedModelStore(initialModelId: String? = null) : SelectedModelStore {
    var storedModelId: String? = initialModelId

    override fun selectedModelId(): String? = storedModelId

    override fun setSelectedModelId(modelId: String?) {
        storedModelId = modelId?.takeIf { it.isNotBlank() }
    }
}
