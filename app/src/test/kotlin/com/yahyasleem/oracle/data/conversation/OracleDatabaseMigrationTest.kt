package com.yahyasleem.oracle.data.conversation

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import kotlinx.coroutines.runBlocking

@RunWith(RobolectricTestRunner::class)
class OracleDatabaseMigrationTest {

    @Test
    fun migration2To3_preservesConversationHistoryAndCreatesEmptyMemoryStore() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val name = "oracle-migration-test.db"
        context.deleteDatabase(name)
        val file = context.getDatabasePath(name)
        file.parentFile?.mkdirs()

        val legacy = SQLiteDatabase.openOrCreateDatabase(file, null)
        try {
            legacy.execSQL(
                """
                CREATE TABLE conversations (
                    id TEXT NOT NULL,
                    title TEXT NOT NULL,
                    createdAtMillis INTEGER NOT NULL,
                    updatedAtMillis INTEGER NOT NULL,
                    isArchived INTEGER NOT NULL,
                    PRIMARY KEY(id)
                )
                """.trimIndent(),
            )
            legacy.execSQL(
                """
                CREATE TABLE messages (
                    id TEXT NOT NULL,
                    conversationId TEXT NOT NULL,
                    role TEXT NOT NULL,
                    content TEXT NOT NULL,
                    createdAtMillis INTEGER NOT NULL,
                    status TEXT NOT NULL,
                    PRIMARY KEY(id),
                    FOREIGN KEY(conversationId) REFERENCES conversations(id)
                        ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent(),
            )
            legacy.execSQL("CREATE INDEX index_conversations_updatedAtMillis ON conversations(updatedAtMillis)")
            legacy.execSQL("CREATE INDEX index_messages_conversationId ON messages(conversationId)")
            legacy.execSQL(
                "CREATE INDEX index_messages_conversationId_createdAtMillis_id " +
                    "ON messages(conversationId, createdAtMillis, id)",
            )
            legacy.execSQL(
                "INSERT INTO conversations VALUES " +
                    "('legacy-conversation', 'Existing conversation', 1000, 2000, 0)",
            )
            legacy.execSQL(
                "INSERT INTO messages VALUES " +
                    "('legacy-message', 'legacy-conversation', 'USER', 'Keep this history', 1500, 'COMPLETED')",
            )
            legacy.execSQL(
                "CREATE TABLE room_master_table (id INTEGER PRIMARY KEY, identity_hash TEXT)",
            )
            legacy.execSQL(
                "INSERT OR REPLACE INTO room_master_table (id, identity_hash) " +
                    "VALUES(42, '8849e9b13d8ea056f09440abddc998a3')",
            )
            legacy.version = 2
        } finally {
            legacy.close()
        }

        val migrated = Room.databaseBuilder(context, OracleDatabase::class.java, name)
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()
        try {
            val conversation = migrated.conversationDao().getConversation("legacy-conversation")
            val messages = migrated.conversationDao().getMessages("legacy-conversation")

            assertEquals("Existing conversation", conversation?.title)
            assertEquals(1, messages.size)
            assertEquals("Keep this history", messages.single().content)
            assertTrue(migrated.memoryDao().getAllMemories().isEmpty())
        } finally {
            migrated.close()
            context.deleteDatabase(name)
        }
    }
}
