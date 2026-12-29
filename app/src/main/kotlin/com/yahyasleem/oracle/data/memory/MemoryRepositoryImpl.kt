package com.yahyasleem.oracle.data.memory

import com.yahyasleem.oracle.domain.memory.MemoryCategory
import com.yahyasleem.oracle.domain.memory.MemoryOrigin
import com.yahyasleem.oracle.domain.memory.MemoryQuery
import com.yahyasleem.oracle.domain.memory.MemoryRecord
import com.yahyasleem.oracle.domain.memory.MemoryRepository
import com.yahyasleem.oracle.domain.memory.MemoryStatus
import com.yahyasleem.oracle.domain.memory.MemoryTransitions
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Room-backed, approval-gated long-term memory repository. */
class MemoryRepositoryImpl(
    private val dao: MemoryDao,
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val newId: () -> String = { UUID.randomUUID().toString() },
) : MemoryRepository {

    override suspend fun saveCandidate(
        content: String,
        category: MemoryCategory,
        origin: MemoryOrigin,
        sourceConversationId: String?,
        sourceMessageId: String?,
    ): MemoryRecord {
        require(content.isNotBlank()) { "Memory content must not be blank." }
        val now = clock()
        val record = MemoryRecord(
            id = newId(),
            content = content.trim(),
            category = category,
            origin = origin,
            status = MemoryStatus.PENDING,
            createdAtMillis = now,
            updatedAtMillis = now,
            sourceConversationId = sourceConversationId,
            sourceMessageId = sourceMessageId,
        )
        dao.insert(record.toEntity())
        return record
    }

    override suspend fun getById(id: String): MemoryRecord? = dao.getById(id)?.toDomain()

    override fun observeMemories(query: MemoryQuery): Flow<List<MemoryRecord>> =
        dao.observeMemories(query.status?.name, query.category?.name, query.limit)
            .map { records -> records.map { it.toDomain() } }

    override suspend fun updatePendingCandidate(
        id: String,
        content: String,
        category: MemoryCategory,
    ): MemoryRecord? {
        if (content.isBlank()) return null
        val current = dao.getById(id)?.toDomain() ?: return null
        val updated = MemoryTransitions.editPending(current, content, category, clock()) ?: return null
        return dao.updatePendingAndRead(
            id = id,
            content = updated.content,
            category = updated.category.name,
            updatedAtMillis = updated.updatedAtMillis,
        )?.toDomain()
    }

    override suspend fun approve(id: String, approvedAtMillis: Long): MemoryRecord? {
        val current = dao.getById(id)?.toDomain() ?: return null
        val updated = MemoryTransitions.approve(current, approvedAtMillis) ?: return null
        return dao.transitionAndRead(
            id = id,
            status = updated.status.name,
            updatedAtMillis = updated.updatedAtMillis,
            approvedAtMillis = updated.approvedAtMillis,
        )?.toDomain()
    }

    override suspend fun reject(id: String, rejectedAtMillis: Long): MemoryRecord? {
        val current = dao.getById(id)?.toDomain() ?: return null
        val updated = MemoryTransitions.reject(current, rejectedAtMillis) ?: return null
        return dao.transitionAndRead(
            id = id,
            status = updated.status.name,
            updatedAtMillis = updated.updatedAtMillis,
            approvedAtMillis = null,
        )?.toDomain()
    }

    override suspend fun delete(id: String): Boolean = dao.delete(id) == 1

    override suspend fun getAllMemories(): List<MemoryRecord> =
        dao.getAllMemories().map { it.toDomain() }

    override suspend fun retrieveApproved(limit: Int): List<MemoryRecord> {
        require(limit in 1..500) { "Memory retrieval limit must be between 1 and 500." }
        return dao.retrieveApproved(limit).map { it.toDomain() }
    }
}
