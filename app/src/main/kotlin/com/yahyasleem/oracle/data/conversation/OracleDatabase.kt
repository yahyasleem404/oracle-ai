package com.yahyasleem.oracle.data.conversation

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.migration.Migration
import com.yahyasleem.oracle.data.memory.MemoryDao
import com.yahyasleem.oracle.data.memory.MemoryEntity
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "conversations",
    indices = [Index("updatedAtMillis")],
)
data class ConversationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val isArchived: Boolean,
)

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversationId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("conversationId"),
        Index(value = ["conversationId", "createdAtMillis", "id"]),
    ],
)
data class MessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val role: String,
    val content: String,
    val createdAtMillis: Long,
    val status: String,
)

@Dao
interface ConversationDao {
    @Query(
        """
        SELECT * FROM conversations
        WHERE (:includeArchived OR isArchived = 0)
        ORDER BY updatedAtMillis DESC, createdAtMillis DESC, id ASC
        """,
    )
    fun observeConversations(includeArchived: Boolean): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations WHERE id = :conversationId")
    fun observeConversation(conversationId: String): Flow<ConversationEntity?>

    @Query("SELECT * FROM conversations WHERE id = :conversationId")
    suspend fun getConversation(conversationId: String): ConversationEntity?

    @Query(
        """
        SELECT * FROM conversations WHERE isArchived = 0
        ORDER BY updatedAtMillis DESC, createdAtMillis DESC, id ASC LIMIT 1
        """,
    )
    suspend fun latestConversation(): ConversationEntity?

    @Insert
    suspend fun insertConversation(conversation: ConversationEntity)

    @Query("UPDATE conversations SET title = :title, updatedAtMillis = :now WHERE id = :conversationId")
    suspend fun updateTitle(conversationId: String, title: String, now: Long)

    @Query(
        """
        UPDATE conversations SET isArchived = :archived, updatedAtMillis = :now
        WHERE id = :conversationId
        """,
    )
    suspend fun updateArchived(conversationId: String, archived: Boolean, now: Long)

    @Query("DELETE FROM conversations WHERE id = :conversationId")
    suspend fun deleteConversation(conversationId: String)

    @Query("UPDATE conversations SET updatedAtMillis = :now WHERE id = :conversationId")
    suspend fun touchConversation(conversationId: String, now: Long)

    @Query(
        """
        SELECT * FROM messages WHERE conversationId = :conversationId
        ORDER BY createdAtMillis ASC, id ASC
        """,
    )
    fun observeMessages(conversationId: String): Flow<List<MessageEntity>>

    @Query(
        """
        SELECT * FROM messages WHERE conversationId = :conversationId
        ORDER BY createdAtMillis ASC, id ASC
        """,
    )
    suspend fun getMessages(conversationId: String): List<MessageEntity>

    @Query("SELECT * FROM messages WHERE id = :messageId")
    suspend fun getMessage(messageId: String): MessageEntity?

    @Insert
    suspend fun insertMessage(message: MessageEntity)

    @Query("UPDATE messages SET content = :content, status = :status WHERE id = :messageId")
    suspend fun updateMessageContent(messageId: String, content: String, status: String)

    @Query("DELETE FROM messages WHERE id = :messageId")
    suspend fun deleteMessage(messageId: String)

    @Query(
        """
        UPDATE messages SET content = '', status = 'STREAMING'
        WHERE id = :messageId AND status = 'FAILED' AND role = 'ASSISTANT'
        """,
    )
    suspend fun resetFailedAssistantMessage(messageId: String): Int

    @Query(
        """
        SELECT * FROM conversations
        WHERE title LIKE '%' || :pattern || '%' ESCAPE '\'
           OR EXISTS (
               SELECT 1 FROM messages
               WHERE messages.conversationId = conversations.id
                 AND messages.content LIKE '%' || :pattern || '%' ESCAPE '\'
           )
        ORDER BY updatedAtMillis DESC, createdAtMillis DESC, id ASC
        """,
    )
    suspend fun searchConversations(pattern: String): List<ConversationEntity>

    @Query(
        """
        SELECT content FROM messages
        WHERE conversationId = :conversationId
          AND content LIKE '%' || :pattern || '%' ESCAPE '\'
        ORDER BY createdAtMillis DESC, id DESC LIMIT 1
        """,
    )
    suspend fun findSnippetSource(conversationId: String, pattern: String): String?

    /** Inserts the user message and applies the derived title/touch atomically. */
    @Transaction
    suspend fun saveUserMessage(message: MessageEntity, derivedTitle: String?, now: Long) {
        insertMessage(message)
        if (derivedTitle != null) {
            updateTitle(message.conversationId, derivedTitle, now)
        } else {
            touchConversation(message.conversationId, now)
        }
    }

    /** Updates an assistant message and optionally touches its conversation atomically. */
    @Transaction
    suspend fun updateAssistantAndTouch(
        messageId: String,
        conversationId: String,
        content: String,
        status: String,
        touch: Boolean,
        now: Long,
    ) {
        updateMessageContent(messageId, content, status)
        if (touch) {
            touchConversation(conversationId, now)
        }
    }

    /** Marks leftover STREAMING rows (process died mid-generation) as CANCELLED. */
    @Transaction
    suspend fun normalizeStreamingMessages(conversationId: String) {
        getMessages(conversationId)
            .filter { it.status == "STREAMING" }
            .forEach { message ->
                updateMessageContent(message.id, message.content, "CANCELLED")
            }
    }

    /** Resets a failed assistant message in place for retry, in one transaction. */
    @Transaction
    suspend fun retryFailedMessage(messageId: String): MessageEntity? {
        val updated = resetFailedAssistantMessage(messageId)
        return if (updated == 1) getMessage(messageId) else null
    }
}

/**
 * Durable conversation store. Version 1 was the initial development schema;
 * version 2 adds the composite message-ordering index. Installs created
 * fresh start directly at the latest version; the 1→2 migration is defined
 * and tested so future schema bumps follow the same explicit path. No
 * destructive fallback is configured anywhere.
 */
@Database(
    entities = [ConversationEntity::class, MessageEntity::class, MemoryEntity::class],
    version = 3,
    exportSchema = true,
)
abstract class OracleDatabase : RoomDatabase() {
    abstract fun conversationDao(): ConversationDao
    abstract fun memoryDao(): MemoryDao

    companion object {
        const val DATABASE_NAME = "oracle-conversations.db"
    }
}

val MIGRATION_1_2: Migration = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_messages_conversationId_createdAtMillis_id` " +
                "ON `messages` (`conversationId`, `createdAtMillis`, `id`)",
        )
    }
}


/** Adds user-governed long-term memory without altering existing conversations. */
val MIGRATION_2_3: Migration = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS memories (
                id TEXT NOT NULL,
                content TEXT NOT NULL,
                category TEXT NOT NULL,
                origin TEXT NOT NULL,
                status TEXT NOT NULL,
                createdAtMillis INTEGER NOT NULL,
                updatedAtMillis INTEGER NOT NULL,
                sourceConversationId TEXT,
                sourceMessageId TEXT,
                approvedAtMillis INTEGER,
                PRIMARY KEY(id)
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_memories_status_updatedAtMillis " +
                "ON memories (status, updatedAtMillis)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_memories_category_status " +
                "ON memories (category, status)",
        )
    }
}
