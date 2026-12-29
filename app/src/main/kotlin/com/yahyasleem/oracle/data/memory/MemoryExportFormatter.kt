package com.yahyasleem.oracle.data.memory

import com.yahyasleem.oracle.domain.memory.MemoryRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Stable, dependency-free JSON export for user-owned memory records.
 * Includes every status and provenance field; export never changes records.
 */
object MemoryExportFormatter {
    fun toJson(records: List<MemoryRecord>): String = buildString {
        append("{\n  \"format\": \"oracle-memory-export\",\n")
        append("  \"version\": 1,\n")
        append("  \"exportedAt\": \"")
        append(iso8601(System.currentTimeMillis()))
        append("\",\n  \"memories\": [")
        records.forEachIndexed { index, record ->
            append(if (index == 0) "\n" else ",\n")
            append("    {\n")
            appendField("id", record.id, true)
            appendField("content", record.content, true)
            appendField("category", record.category.name, true)
            appendField("origin", record.origin.name, true)
            appendField("status", record.status.name, true)
            appendField("createdAt", iso8601(record.createdAtMillis), true)
            appendField("updatedAt", iso8601(record.updatedAtMillis), true)
            appendNullableField("sourceConversationId", record.sourceConversationId, true)
            appendNullableField("sourceMessageId", record.sourceMessageId, true)
            appendNullableField("approvedAt", record.approvedAtMillis?.let(::iso8601), false)
            append("\n    }")
        }
        if (records.isNotEmpty()) append("\n  ")
        append("]\n}\n")
    }

    private fun StringBuilder.appendField(name: String, value: String, comma: Boolean) {
        append("      \"").append(name).append("\": \"").append(escape(value)).append("\"")
        if (comma) append(",")
        append("\n")
    }

    private fun StringBuilder.appendNullableField(name: String, value: String?, comma: Boolean) {
        append("      \"").append(name).append("\": ")
        if (value == null) append("null") else append("\"").append(escape(value)).append("\"")
        if (comma) append(",")
        append("\n")
    }

    private fun escape(value: String): String = buildString {
        value.forEach { char ->
            when (char) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\b' -> append("\\b")
                '\u000C' -> append("\\f")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (char.code < 0x20) append("\\u%04x".format(char.code)) else append(char)
            }
        }
    }

    private fun iso8601(timestamp: Long): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(timestamp))
}
