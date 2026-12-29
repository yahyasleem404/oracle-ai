package com.yahyasleem.oracle.data.memory

import com.yahyasleem.oracle.domain.memory.MemoryCategory
import com.yahyasleem.oracle.domain.memory.MemoryOrigin
import com.yahyasleem.oracle.domain.memory.MemoryRecord
import com.yahyasleem.oracle.domain.memory.MemoryStatus
import org.junit.Assert.assertTrue
import org.junit.Test

class MemoryExportFormatterTest {
    @Test
    fun exportsEveryStatusAndProvenanceWithEscapedContent() {
        val records = listOf(
            MemoryRecord(
                id = "m-1",
                content = "Line one\n\"quoted\" \\ path",
                category = MemoryCategory.PREFERENCE,
                origin = MemoryOrigin.AI_EXTRACTED,
                status = MemoryStatus.PENDING,
                createdAtMillis = 1000L,
                updatedAtMillis = 2000L,
                sourceConversationId = "conversation-1",
                sourceMessageId = "message-2",
            ),
            MemoryRecord(
                id = "m-2",
                content = "Approved fact",
                category = MemoryCategory.OTHER,
                origin = MemoryOrigin.USER_SUBMITTED,
                status = MemoryStatus.APPROVED,
                createdAtMillis = 3000L,
                updatedAtMillis = 4000L,
                approvedAtMillis = 4000L,
            ),
        )

        val json = MemoryExportFormatter.toJson(records)

        assertTrue(json.contains("\"format\": \"oracle-memory-export\""))
        assertTrue(json.contains("\"status\": \"PENDING\""))
        assertTrue(json.contains("\"status\": \"APPROVED\""))
        assertTrue(json.contains("Line one\\n\\\"quoted\\\" \\\\ path"))
        assertTrue(json.contains("\"sourceConversationId\": \"conversation-1\""))
        assertTrue(json.contains("\"sourceMessageId\": \"message-2\""))
        assertTrue(json.contains("\"approvedAt\": null"))
    }
}
