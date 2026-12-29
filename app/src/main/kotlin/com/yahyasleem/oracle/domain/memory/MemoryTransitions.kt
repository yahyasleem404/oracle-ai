package com.yahyasleem.oracle.domain.memory

/**
 * Pure transition rules shared by repository implementations and tests.
 * Rejected or approved records cannot be silently re-opened as pending.
 */
object MemoryTransitions {
    fun approve(record: MemoryRecord, atMillis: Long): MemoryRecord? {
        if (record.status != MemoryStatus.PENDING || atMillis < record.updatedAtMillis) return null
        return record.copy(
            status = MemoryStatus.APPROVED,
            updatedAtMillis = atMillis,
            approvedAtMillis = atMillis,
        )
    }

    fun reject(record: MemoryRecord, atMillis: Long): MemoryRecord? {
        if (record.status != MemoryStatus.PENDING || atMillis < record.updatedAtMillis) return null
        return record.copy(
            status = MemoryStatus.REJECTED,
            updatedAtMillis = atMillis,
            approvedAtMillis = null,
        )
    }

    fun editPending(
        record: MemoryRecord,
        content: String,
        category: MemoryCategory,
        atMillis: Long,
    ): MemoryRecord? {
        if (record.status != MemoryStatus.PENDING || content.isBlank() || atMillis < record.createdAtMillis) {
            return null
        }
        return record.copy(
            content = content.trim(),
            category = category,
            updatedAtMillis = atMillis,
        )
    }
}
