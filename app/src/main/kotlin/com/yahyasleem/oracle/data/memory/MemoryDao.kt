package com.yahyasleem.oracle.data.memory

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import com.yahyasleem.oracle.domain.memory.MemoryCategory
import com.yahyasleem.oracle.domain.memory.MemoryOrigin
import com.yahyasleem.oracle.domain.memory.MemoryRecord
import com.yahyasleem.oracle.domain.memory.MemoryStatus
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "memories",
    indices = [
        Index(value = ["status", "updatedAtMillis"]),
        Index(value = ["category", "status"]),
    ],
)
data class MemoryEntity(
    @PrimaryKey val id: String,
    val content: String,
    val category: String,
    val origin: String,
    val status: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val sourceConversationId: String?,
    val sourceMessageId: String?,
    val approvedAtMillis: Long?,
)

@Dao
interface MemoryDao {
    @Insert
    suspend fun insert(memory: MemoryEntity)

    @Query("SELECT * FROM memories WHERE id = :id")
    suspend fun getById(id: String): MemoryEntity?

    @Query(
        """
        SELECT * FROM memories
        WHERE (:status IS NULL OR status = :status)
          AND (:category IS NULL OR category = :category)
        ORDER BY updatedAtMillis DESC, createdAtMillis DESC, id ASC
        LIMIT :limit
        """,
    )
    fun observeMemories(status: String?, category: String?, limit: Int): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM memories ORDER BY updatedAtMillis DESC, createdAtMillis DESC, id ASC")
    suspend fun getAllMemories(): List<MemoryEntity>

    @Query(
        """
        SELECT * FROM memories
        WHERE status = 'APPROVED'
        ORDER BY updatedAtMillis DESC, createdAtMillis DESC, id ASC
        LIMIT :limit
        """,
    )
    suspend fun retrieveApproved(limit: Int): List<MemoryEntity>

    @Query(
        """
        UPDATE memories
        SET content = :content, category = :category, updatedAtMillis = :updatedAtMillis
        WHERE id = :id AND status = 'PENDING'
        """,
    )
    suspend fun updatePending(id: String, content: String, category: String, updatedAtMillis: Long): Int

    @Query(
        """
        UPDATE memories
        SET status = :status, updatedAtMillis = :updatedAtMillis, approvedAtMillis = :approvedAtMillis
        WHERE id = :id AND status = 'PENDING'
        """,
    )
    suspend fun transitionPending(
        id: String,
        status: String,
        updatedAtMillis: Long,
        approvedAtMillis: Long?,
    ): Int

    @Query("DELETE FROM memories WHERE id = :id")
    suspend fun delete(id: String): Int

    @Transaction
    suspend fun updatePendingAndRead(
        id: String,
        content: String,
        category: String,
        updatedAtMillis: Long,
    ): MemoryEntity? {
        val changed = updatePending(id, content, category, updatedAtMillis)
        return if (changed == 1) getById(id) else null
    }

    @Transaction
    suspend fun transitionAndRead(
        id: String,
        status: String,
        updatedAtMillis: Long,
        approvedAtMillis: Long?,
    ): MemoryEntity? {
        val changed = transitionPending(id, status, updatedAtMillis, approvedAtMillis)
        return if (changed == 1) getById(id) else null
    }
}

internal fun MemoryRecord.toEntity() = MemoryEntity(
    id = id,
    content = content,
    category = category.name,
    origin = origin.name,
    status = status.name,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis,
    sourceConversationId = sourceConversationId,
    sourceMessageId = sourceMessageId,
    approvedAtMillis = approvedAtMillis,
)

internal fun MemoryEntity.toDomain() = MemoryRecord(
    id = id,
    content = content,
    category = MemoryCategory.valueOf(category),
    origin = MemoryOrigin.valueOf(origin),
    status = MemoryStatus.valueOf(status),
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis,
    sourceConversationId = sourceConversationId,
    sourceMessageId = sourceMessageId,
    approvedAtMillis = approvedAtMillis,
)
