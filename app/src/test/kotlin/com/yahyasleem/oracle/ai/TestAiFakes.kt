package com.yahyasleem.oracle.ai

import com.yahyasleem.oracle.domain.ai.AiModel
import com.yahyasleem.oracle.domain.ai.AiProvider
import com.yahyasleem.oracle.domain.ai.AiProviderException
import com.yahyasleem.oracle.domain.ai.ApiKeyInfo
import com.yahyasleem.oracle.domain.ai.ApiKeyStore
import com.yahyasleem.oracle.domain.ai.ChatRequest
import com.yahyasleem.oracle.domain.ai.ChatStreamEvent
import com.yahyasleem.oracle.domain.ai.SelectedModelStore
import com.yahyasleem.oracle.domain.conversation.Conversation
import com.yahyasleem.oracle.domain.conversation.ConversationMessage
import com.yahyasleem.oracle.domain.conversation.ConversationRepository
import com.yahyasleem.oracle.domain.conversation.ConversationSearchResult
import com.yahyasleem.oracle.domain.conversation.DEFAULT_CONVERSATION_TITLE
import com.yahyasleem.oracle.domain.conversation.MessageStatus
import com.yahyasleem.oracle.domain.conversation.deriveConversationTitle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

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


class FakeConversationRepository : ConversationRepository {
    private var tick = 0L
    private var sequence = 0
    private val conversationsFlow = MutableStateFlow<List<Conversation>>(emptyList())
    private val messagesFlow = MutableStateFlow<Map<String, List<ConversationMessage>>>(emptyMap())

    private fun now(): Long {
        tick += 1000
        return tick
    }

    private fun nextId(prefix: String): String = "$prefix-${++sequence}"

    override fun observeConversations(includeArchived: Boolean): Flow<List<Conversation>> =
        conversationsFlow.map { list ->
            list.filter { includeArchived || !it.isArchived }
                .sortedWith(compareByDescending<Conversation> { it.updatedAtMillis }.thenBy { it.id })
        }

    override fun observeConversation(conversationId: String): Flow<Conversation?> =
        conversationsFlow.map { list -> list.firstOrNull { it.id == conversationId } }

    override fun observeMessages(conversationId: String): Flow<List<ConversationMessage>> =
        messagesFlow.map { it[conversationId].orEmpty() }

    override suspend fun getConversation(conversationId: String): Conversation? =
        conversationsFlow.value.firstOrNull { it.id == conversationId }

    override suspend fun latestConversation(): Conversation? =
        conversationsFlow.value
            .filter { !it.isArchived }
            .maxWithOrNull(compareBy<Conversation> { it.updatedAtMillis }.thenBy { it.id })

    override suspend fun createConversation(title: String): Conversation {
        val timestamp = now()
        val conversation = Conversation(
            id = nextId("conv"),
            title = title.trim().ifBlank { DEFAULT_CONVERSATION_TITLE },
            createdAtMillis = timestamp,
            updatedAtMillis = timestamp,
            isArchived = false,
        )
        conversationsFlow.value = conversationsFlow.value + conversation
        val messages = messagesFlow.value.toMutableMap()
        messages[conversation.id] = emptyList()
        messagesFlow.value = messages
        return conversation
    }

    override suspend fun renameConversation(conversationId: String, title: String) {
        updateConversation(conversationId) {
            it.copy(title = title.trim().ifBlank { DEFAULT_CONVERSATION_TITLE }, updatedAtMillis = now())
        }
    }

    override suspend fun setArchived(conversationId: String, archived: Boolean) {
        updateConversation(conversationId) {
            it.copy(isArchived = archived, updatedAtMillis = now())
        }
    }

    override suspend fun deleteConversation(conversationId: String) {
        conversationsFlow.value = conversationsFlow.value.filter { it.id != conversationId }
        val messages = messagesFlow.value.toMutableMap()
        messages.remove(conversationId)
        messagesFlow.value = messages
    }

    override suspend fun saveUserMessage(conversationId: String, content: String): ConversationMessage {
        val conversation = getConversation(conversationId)
            ?: throw IllegalArgumentException("Conversation not found")
        val timestamp = now()
        val existing = messagesFlow.value[conversationId].orEmpty()
        val message = ConversationMessage(
            id = nextId("msg"),
            conversationId = conversationId,
            role = com.yahyasleem.oracle.domain.ai.ChatRole.USER,
            content = content,
            createdAtMillis = timestamp,
            status = MessageStatus.COMPLETED,
        )
        val isFirstUser = existing.none { it.role == com.yahyasleem.oracle.domain.ai.ChatRole.USER }
        val derivedTitle = if (isFirstUser && conversation.title == DEFAULT_CONVERSATION_TITLE) {
            deriveConversationTitle(content)
        } else {
            conversation.title
        }
        updateMessages(conversationId, existing + message)
        updateConversation(conversationId) {
            it.copy(title = derivedTitle, updatedAtMillis = timestamp)
        }
        return message
    }

    override suspend fun appendAssistantMessage(conversationId: String): ConversationMessage {
        val message = ConversationMessage(
            id = nextId("msg"),
            conversationId = conversationId,
            role = com.yahyasleem.oracle.domain.ai.ChatRole.ASSISTANT,
            content = "",
            createdAtMillis = now(),
            status = MessageStatus.STREAMING,
        )
        updateMessages(conversationId, messagesFlow.value[conversationId].orEmpty() + message)
        return message
    }

    override suspend fun updateAssistantMessage(
        messageId: String,
        content: String,
        status: MessageStatus,
        touchConversation: Boolean,
    ) {
        val conversationId = messagesFlow.value.entries
            .firstOrNull { entry -> entry.value.any { it.id == messageId } }?.key ?: return
        updateMessages(conversationId) { messages ->
            messages.map { message ->
                if (message.id == messageId) message.copy(content = content, status = status) else message
            }
        }
        if (touchConversation) {
            updateConversation(conversationId) { it.copy(updatedAtMillis = now()) }
        }
    }

    override suspend fun discardMessage(messageId: String) {
        messagesFlow.value.entries.forEach { (conversationId, messages) ->
            if (messages.any { it.id == messageId }) {
                updateMessages(conversationId, messages.filter { it.id != messageId })
            }
        }
    }

    override suspend fun loadMessages(conversationId: String): List<ConversationMessage> {
        val current = messagesFlow.value[conversationId].orEmpty()
        val normalized = current.map { message ->
            if (message.status == MessageStatus.STREAMING) {
                message.copy(status = MessageStatus.CANCELLED)
            } else {
                message
            }
        }
        updateMessages(conversationId, normalized)
        return normalized
    }

    override suspend fun retryFailedMessage(messageId: String): ConversationMessage? {
        val conversationId = messagesFlow.value.entries
            .firstOrNull { entry -> entry.value.any { it.id == messageId } }?.key ?: return null
        val messages = messagesFlow.value[conversationId].orEmpty()
        val target = messages.firstOrNull { it.id == messageId } ?: return null
        if (target.status != MessageStatus.FAILED ||
            target.role != com.yahyasleem.oracle.domain.ai.ChatRole.ASSISTANT
        ) {
            return null
        }
        val reset = target.copy(content = "", status = MessageStatus.STREAMING)
        updateMessages(conversationId, messages.map { if (it.id == messageId) reset else it })
        return reset
    }

    override suspend fun searchConversations(query: String): List<ConversationSearchResult> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return conversationsFlow.value
            .filter { conversation ->
                conversation.title.contains(trimmed, ignoreCase = true) ||
                    messagesFlow.value[conversation.id].orEmpty().any {
                        it.content.contains(trimmed, ignoreCase = true)
                    }
            }
            .sortedByDescending { it.updatedAtMillis }
            .map { conversation ->
                val source = messagesFlow.value[conversation.id].orEmpty()
                    .lastOrNull { it.content.contains(trimmed, ignoreCase = true) }
                ConversationSearchResult(
                    conversation = conversation,
                    snippet = source?.content,
                )
            }
    }

    private fun updateConversation(conversationId: String, transform: (Conversation) -> Conversation) {
        conversationsFlow.value = conversationsFlow.value.map { conversation ->
            if (conversation.id == conversationId) transform(conversation) else conversation
        }
    }

    private fun updateMessages(conversationId: String, messages: List<ConversationMessage>) {
        val updated = messagesFlow.value.toMutableMap()
        updated[conversationId] = messages
        messagesFlow.value = updated
    }

    private fun updateMessages(conversationId: String, transform: (List<ConversationMessage>) -> List<ConversationMessage>) {
        updateMessages(conversationId, transform(messagesFlow.value[conversationId].orEmpty()))
    }
}
