package com.yahyasleem.oracle.data.conversation

import com.yahyasleem.oracle.domain.ai.ChatRole
import com.yahyasleem.oracle.domain.conversation.Conversation
import com.yahyasleem.oracle.domain.conversation.ConversationMessage
import com.yahyasleem.oracle.domain.conversation.ConversationRepository
import com.yahyasleem.oracle.domain.conversation.ConversationSearchResult
import com.yahyasleem.oracle.domain.conversation.DEFAULT_CONVERSATION_TITLE
import com.yahyasleem.oracle.domain.conversation.MessageStatus
import com.yahyasleem.oracle.domain.conversation.deriveConversationTitle
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Room-backed [ConversationRepository]. Only domain models cross this
 * boundary; entities stay in the data layer. Message contents are never
 * logged here.
 */
class ConversationRepositoryImpl(
    private val dao: ConversationDao,
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val newId: () -> String = { UUID.randomUUID().toString() },
) : ConversationRepository {

    override fun observeConversations(includeArchived: Boolean): Flow<List<Conversation>> =
        dao.observeConversations(includeArchived).map { entities -> entities.map { it.toDomain() } }

    override fun observeConversation(conversationId: String): Flow<Conversation?> =
        dao.observeConversation(conversationId).map { it?.toDomain() }

    override fun observeMessages(conversationId: String): Flow<List<ConversationMessage>> =
        dao.observeMessages(conversationId).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getConversation(conversationId: String): Conversation? =
        dao.getConversation(conversationId)?.toDomain()

    override suspend fun latestConversation(): Conversation? =
        dao.latestConversation()?.toDomain()

    override suspend fun createConversation(title: String): Conversation {
        val now = clock()
        val conversation = Conversation(
            id = newId(),
            title = title.trim().ifBlank { DEFAULT_CONVERSATION_TITLE },
            createdAtMillis = now,
            updatedAtMillis = now,
            isArchived = false,
        )
        dao.insertConversation(conversation.toEntity())
        return conversation
    }

    override suspend fun renameConversation(conversationId: String, title: String) {
        val cleanTitle = title.trim().ifBlank { DEFAULT_CONVERSATION_TITLE }
        dao.updateTitle(conversationId, cleanTitle, clock())
    }

    override suspend fun setArchived(conversationId: String, archived: Boolean) {
        dao.updateArchived(conversationId, archived, clock())
    }

    override suspend fun deleteConversation(conversationId: String) {
        dao.deleteConversation(conversationId)
    }

    override suspend fun saveUserMessage(
        conversationId: String,
        content: String,
    ): ConversationMessage {
        val conversation = dao.getConversation(conversationId)
            ?: throw IllegalArgumentException("Conversation not found")
        val now = clock()
        val isFirstUserMessage = dao.getMessages(conversationId)
            .none { it.role == ChatRole.USER.name }
        val derivedTitle = if (isFirstUserMessage && conversation.title == DEFAULT_CONVERSATION_TITLE) {
            deriveConversationTitle(content)
        } else {
            null
        }
        val message = ConversationMessage(
            id = newId(),
            conversationId = conversationId,
            role = ChatRole.USER,
            content = content,
            createdAtMillis = now,
            status = MessageStatus.COMPLETED,
        )
        dao.saveUserMessage(message.toEntity(), derivedTitle, now)
        return message
    }

    override suspend fun appendAssistantMessage(conversationId: String): ConversationMessage {
        val message = ConversationMessage(
            id = newId(),
            conversationId = conversationId,
            role = ChatRole.ASSISTANT,
            content = "",
            createdAtMillis = clock(),
            status = MessageStatus.STREAMING,
        )
        dao.insertMessage(message.toEntity())
        return message
    }

    override suspend fun updateAssistantMessage(
        messageId: String,
        content: String,
        status: MessageStatus,
        touchConversation: Boolean,
    ) {
        val existing = dao.getMessage(messageId) ?: return
        dao.updateAssistantAndTouch(
            messageId = messageId,
            conversationId = existing.conversationId,
            content = content,
            status = status.name,
            touch = touchConversation,
            now = clock(),
        )
    }

    override suspend fun discardMessage(messageId: String) {
        dao.deleteMessage(messageId)
    }

    override suspend fun loadMessages(conversationId: String): List<ConversationMessage> {
        dao.normalizeStreamingMessages(conversationId)
        return dao.getMessages(conversationId).map { it.toDomain() }
    }

    override suspend fun retryFailedMessage(messageId: String): ConversationMessage? =
        dao.retryFailedMessage(messageId)?.toDomain()

    override suspend fun searchConversations(query: String): List<ConversationSearchResult> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val pattern = escapeLikePattern(trimmed)
        return dao.searchConversations(pattern).map { entity ->
            val snippetSource = dao.findSnippetSource(entity.id, pattern)
            ConversationSearchResult(
                conversation = entity.toDomain(),
                snippet = snippetSource?.let { makeSnippet(it, trimmed) },
            )
        }
    }

    private fun escapeLikePattern(query: String): String =
        query
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")

    private fun makeSnippet(content: String, query: String): String {
        val index = content.indexOf(query, ignoreCase = true)
        if (index < 0) return content.take(SNIPPET_MAX_CHARS)
        val start = (index - SNIPPET_CONTEXT_CHARS).coerceAtLeast(0)
        val end = (index + query.length + SNIPPET_CONTEXT_CHARS)
            .coerceAtMost(content.length)
        val window = content.substring(start, end).trim()
        val prefix = if (start > 0) "…" else ""
        val suffix = if (end < content.length) "…" else ""
        return prefix + window + suffix
    }

    private companion object {
        const val SNIPPET_CONTEXT_CHARS = 40
        const val SNIPPET_MAX_CHARS = 120
    }
}

private fun Conversation.toEntity(): ConversationEntity = ConversationEntity(
    id = id,
    title = title,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis,
    isArchived = isArchived,
)

private fun ConversationEntity.toDomain(): Conversation = Conversation(
    id = id,
    title = title,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis,
    isArchived = isArchived,
)

private fun ConversationMessage.toEntity(): MessageEntity = MessageEntity(
    id = id,
    conversationId = conversationId,
    role = role.name,
    content = content,
    createdAtMillis = createdAtMillis,
    status = status.name,
)

private fun MessageEntity.toDomain(): ConversationMessage = ConversationMessage(
    id = id,
    conversationId = conversationId,
    role = runCatching { ChatRole.valueOf(role) }.getOrDefault(ChatRole.ASSISTANT),
    content = content,
    createdAtMillis = createdAtMillis,
    status = runCatching { MessageStatus.valueOf(status) }
        .getOrDefault(MessageStatus.COMPLETED),
)
