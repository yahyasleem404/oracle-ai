package com.yahyasleem.oracle.domain.conversation

import com.yahyasleem.oracle.domain.ai.ChatRole
import kotlinx.coroutines.flow.Flow

/** Title used until the first user message provides a better one. */
const val DEFAULT_CONVERSATION_TITLE = "New conversation"

/** Maximum derived-title length, in UTF-16 code units. */
const val DERIVED_TITLE_MAX_LENGTH = 60

/**
 * Lifecycle state of a persisted message. [STREAMING] rows whose process
 * died mid-generation are normalised to [CANCELLED] when history reloads.
 */
enum class MessageStatus {
    COMPLETED,
    STREAMING,
    CANCELLED,
    FAILED,
}

/** Provider-neutral conversation record. Room entities never leave `data`. */
data class Conversation(
    val id: String,
    val title: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val isArchived: Boolean = false,
)

/** Provider-neutral persisted message. */
data class ConversationMessage(
    val id: String,
    val conversationId: String,
    val role: ChatRole,
    val content: String,
    val createdAtMillis: Long,
    val status: MessageStatus = MessageStatus.COMPLETED,
)

/** One conversation match from local search, with a content snippet when matched by message text. */
data class ConversationSearchResult(
    val conversation: Conversation,
    val snippet: String? = null,
)

/**
 * Durable conversation storage. Implementations must keep multi-row writes
 * transactional and must never persist credentials.
 */
interface ConversationRepository {
    /** Conversations ordered most-recently-updated first. */
    fun observeConversations(includeArchived: Boolean = true): Flow<List<Conversation>>

    fun observeConversation(conversationId: String): Flow<Conversation?>

    /** Messages in conversation order (creation time, then id). */
    fun observeMessages(conversationId: String): Flow<List<ConversationMessage>>

    suspend fun getConversation(conversationId: String): Conversation?

    /** Most recently updated non-archived conversation, for restart resume. */
    suspend fun latestConversation(): Conversation?

    suspend fun createConversation(title: String = DEFAULT_CONVERSATION_TITLE): Conversation

    suspend fun renameConversation(conversationId: String, title: String)

    suspend fun setArchived(conversationId: String, archived: Boolean)

    /** Deletes the conversation; its messages are cascade-deleted. */
    suspend fun deleteConversation(conversationId: String)

    /**
     * Persists a user message and touches the conversation. When this is the
     * conversation's first user message and its title is still the default,
     * the title is derived from this message.
     */
    suspend fun saveUserMessage(conversationId: String, content: String): ConversationMessage

    /** Creates the empty streaming placeholder for an assistant response. */
    suspend fun appendAssistantMessage(conversationId: String): ConversationMessage

    /**
     * Persists current assistant content/status. [touchConversation] bumps
     * the conversation's updated timestamp (use on completion/failure, not
     * on every streamed chunk).
     */
    suspend fun updateAssistantMessage(
        messageId: String,
        content: String,
        status: MessageStatus,
        touchConversation: Boolean = false,
    )

    /** Removes a message row (e.g. an empty cancelled placeholder). */
    suspend fun discardMessage(messageId: String)

    /**
     * Reloads a conversation's messages for display/resume, normalising any
     * leftover [MessageStatus.STREAMING] rows (process died mid-generation)
     * to [MessageStatus.CANCELLED].
     */
    suspend fun loadMessages(conversationId: String): List<ConversationMessage>

    /**
     * Resets a failed assistant message in place for regeneration: content
     * cleared, status [MessageStatus.STREAMING], same id and position.
     * Returns the updated message, or null when it is not a failed assistant
     * message.
     */
    suspend fun retryFailedMessage(messageId: String): ConversationMessage?

    /** Local search over conversation titles and message contents. */
    suspend fun searchConversations(query: String): List<ConversationSearchResult>
}

/** Derives a default conversation title from the first user message. */
fun deriveConversationTitle(firstUserMessage: String): String {
    val collapsed = firstUserMessage.trim().replace(Regex("\\s+"), " ")
    if (collapsed.isEmpty()) return DEFAULT_CONVERSATION_TITLE
    return if (collapsed.length <= DERIVED_TITLE_MAX_LENGTH) {
        collapsed
    } else {
        collapsed.take(DERIVED_TITLE_MAX_LENGTH).trimEnd()
    }
}
