package com.yahyasleem.oracle.domain.memory

/**
 * A durable fact or preference that Oracle may reuse in future conversations.
 *
 * A memory is not usable by the model until its status is APPROVED. In
 * particular, AI-extracted candidates are always created as PENDING.
 */
data class MemoryRecord(
    val id: String,
    val content: String,
    val category: MemoryCategory,
    val origin: MemoryOrigin,
    val status: MemoryStatus,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val sourceConversationId: String? = null,
    val sourceMessageId: String? = null,
    val approvedAtMillis: Long? = null,
) {
    init {
        require(id.isNotBlank()) { "Memory id must not be blank." }
        require(content.isNotBlank()) { "Memory content must not be blank." }
        require(createdAtMillis >= 0L) { "Creation timestamp must be non-negative." }
        require(updatedAtMillis >= createdAtMillis) { "Updated timestamp cannot precede creation." }
        require((status == MemoryStatus.APPROVED) == (approvedAtMillis != null)) {
            "Only approved memories may have an approval timestamp."
        }
        require(approvedAtMillis == null || approvedAtMillis >= createdAtMillis) {
            "Approval timestamp cannot precede creation."
        }
    }

    val isUsableForRetrieval: Boolean
        get() = status == MemoryStatus.APPROVED
}

enum class MemoryCategory {
    PERSONAL_CONTEXT,
    PREFERENCE,
    PROJECT,
    GOAL,
    ROUTINE,
    OTHER,
}

/** How the candidate entered Oracle's memory system. */
enum class MemoryOrigin {
    /** Explicitly saved by the user. Still requires an approval transition. */
    USER_SUBMITTED,

    /** Suggested by the model from conversation content; never auto-approved. */
    AI_EXTRACTED,
}

enum class MemoryStatus {
    PENDING,
    APPROVED,
    REJECTED,
}

/** Query options for the memory review and retrieval surfaces. */
data class MemoryQuery(
    val status: MemoryStatus? = null,
    val category: MemoryCategory? = null,
    val limit: Int = DEFAULT_MEMORY_QUERY_LIMIT,
) {
    init {
        require(limit in 1..MAX_MEMORY_QUERY_LIMIT) {
            "Memory query limit must be between 1 and $MAX_MEMORY_QUERY_LIMIT."
        }
    }
}

const val DEFAULT_MEMORY_QUERY_LIMIT = 100
const val MAX_MEMORY_QUERY_LIMIT = 500

/**
 * Repository contract for user-governed long-term memory.
 *
 * Implementations must enforce the approval gate at the persistence boundary:
 * retrieval queries return approved rows only, regardless of caller behavior.
 */
interface MemoryRepository {
    suspend fun saveCandidate(
        content: String,
        category: MemoryCategory,
        origin: MemoryOrigin,
        sourceConversationId: String? = null,
        sourceMessageId: String? = null,
    ): MemoryRecord

    suspend fun getById(id: String): MemoryRecord?

    fun observeMemories(query: MemoryQuery = MemoryQuery()): kotlinx.coroutines.flow.Flow<List<MemoryRecord>>

    suspend fun updatePendingCandidate(
        id: String,
        content: String,
        category: MemoryCategory,
    ): MemoryRecord?

    suspend fun approve(id: String, approvedAtMillis: Long): MemoryRecord?

    suspend fun reject(id: String, rejectedAtMillis: Long): MemoryRecord?

    suspend fun delete(id: String): Boolean

    /** Returns every memory record for a complete user-requested export. */
    suspend fun getAllMemories(): List<MemoryRecord>

    /** Returns approved memories only, ordered by most recently updated first. */
    suspend fun retrieveApproved(limit: Int = DEFAULT_MEMORY_QUERY_LIMIT): List<MemoryRecord>
}
