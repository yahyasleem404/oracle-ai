package com.yahyasleem.oracle.data.conversation

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import com.yahyasleem.oracle.domain.ai.ChatRole
import com.yahyasleem.oracle.domain.conversation.DEFAULT_CONVERSATION_TITLE
import com.yahyasleem.oracle.domain.conversation.MessageStatus
import com.yahyasleem.oracle.domain.conversation.deriveConversationTitle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class ConversationRepositoryTest {
    private lateinit var context: Context
    private lateinit var database: OracleDatabase
    private lateinit var repository: ConversationRepositoryImpl
    private var nowMillis = 1_700_000_000_000L
    private var idSequence = 0

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        database = Room.inMemoryDatabaseBuilder(context, OracleDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ConversationRepositoryImpl(
            dao = database.conversationDao(),
            clock = { nowMillis },
            newId = { "id-${++idSequence}" },
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun advanceTime(millis: Long = 1_000) {
        nowMillis += millis
    }

    @Test
    fun createAndRetrieveConversation() = runBlocking {
        val created = repository.createConversation()

        assertEquals(DEFAULT_CONVERSATION_TITLE, created.title)
        assertEquals(created, repository.getConversation(created.id))
        assertEquals(listOf(created), repository.observeConversations().first())
        assertEquals(created, repository.latestConversation())
    }

    @Test
    fun messagesAreStoredAndRetrievedInOrderWithDerivedTitle() = runBlocking {
        val conversation = repository.createConversation()
        advanceTime()
        val user = repository.saveUserMessage(conversation.id, "  hello   brave\nnew world  ")
        advanceTime()
        val assistant = repository.appendAssistantMessage(conversation.id)
        repository.updateAssistantMessage(
            assistant.id,
            "hi there",
            MessageStatus.COMPLETED,
            touchConversation = true,
        )

        val messages = repository.loadMessages(conversation.id)

        assertEquals(listOf(user.id, assistant.id), messages.map { it.id })
        assertEquals(ChatRole.USER, messages[0].role)
        assertEquals(MessageStatus.COMPLETED, messages[1].status)
        assertEquals("hi there", messages[1].content)
        assertEquals("hello brave new world", repository.getConversation(conversation.id)?.title)
    }

    @Test
    fun deriveTitle_collapsesWhitespaceAndBoundsLength() {
        assertEquals(DEFAULT_CONVERSATION_TITLE, deriveConversationTitle("   "))
        val long = "word ".repeat(40)
        val derived = deriveConversationTitle(" \n $long ")
        assertTrue(derived.length <= 60)
        assertFalse(derived.contains("\n"))
    }

    @Test
    fun renameArchiveAndUnarchiveConversation() = runBlocking {
        val conversation = repository.createConversation()
        repository.saveUserMessage(conversation.id, "original")

        advanceTime()
        repository.renameConversation(conversation.id, "  Renamed topic  ")
        assertEquals("Renamed topic", repository.getConversation(conversation.id)?.title)

        advanceTime()
        repository.setArchived(conversation.id, true)
        assertEquals(true, repository.getConversation(conversation.id)?.isArchived)
        assertTrue(repository.observeConversations(includeArchived = false).first().isEmpty())
        assertNull(repository.latestConversation())

        repository.setArchived(conversation.id, false)
        assertEquals(false, repository.getConversation(conversation.id)?.isArchived)
        assertEquals(1, repository.observeConversations(includeArchived = false).first().size)
    }

    @Test
    fun deleteConversationCascadesMessages() = runBlocking {
        val conversation = repository.createConversation()
        repository.saveUserMessage(conversation.id, "to be deleted")
        val assistant = repository.appendAssistantMessage(conversation.id)
        repository.updateAssistantMessage(assistant.id, "reply", MessageStatus.COMPLETED, touchConversation = true)
        assertEquals(2, repository.loadMessages(conversation.id).size)

        repository.deleteConversation(conversation.id)

        assertNull(repository.getConversation(conversation.id))
        assertTrue(repository.loadMessages(conversation.id).isEmpty())
        assertTrue(database.conversationDao().getMessages(conversation.id).isEmpty())
    }

    @Test
    fun searchMatchesTitlesAndMessageContent() = runBlocking {
        val alpha = repository.createConversation()
        repository.saveUserMessage(alpha.id, "beta needle in content")
        advanceTime()
        repository.renameConversation(alpha.id, "Alpha topic")

        val gamma = repository.createConversation()
        repository.saveUserMessage(gamma.id, "something else entirely")

        val byContent = repository.searchConversations("needle")
        assertEquals(listOf(alpha.id), byContent.map { it.conversation.id })
        assertTrue(byContent.single().snippet!!.contains("needle"))

        val byTitle = repository.searchConversations("alpha")
        assertEquals(listOf(alpha.id), byTitle.map { it.conversation.id })
        assertNull(byTitle.single().snippet)

        assertTrue(repository.searchConversations("absent term").isEmpty())
        assertTrue(repository.searchConversations("   ").isEmpty())
    }

    @Test
    fun loadMessagesNormalizesLeftoverStreamingToCancelled() = runBlocking {
        val conversation = repository.createConversation()
        repository.saveUserMessage(conversation.id, "question")
        val assistant = repository.appendAssistantMessage(conversation.id)
        repository.updateAssistantMessage(
            assistant.id,
            "partial answer",
            MessageStatus.STREAMING,
            touchConversation = false,
        )

        val loaded = repository.loadMessages(conversation.id)

        assertEquals(MessageStatus.CANCELLED, loaded.last().status)
        assertEquals("partial answer", loaded.last().content)
    }

    @Test
    fun retryFailedMessageResetsInPlaceOnce() = runBlocking {
        val conversation = repository.createConversation()
        repository.saveUserMessage(conversation.id, "question")
        val assistant = repository.appendAssistantMessage(conversation.id)
        repository.updateAssistantMessage(
            assistant.id,
            "provider blew up",
            MessageStatus.FAILED,
            touchConversation = true,
        )

        val reset = repository.retryFailedMessage(assistant.id)

        assertEquals(assistant.id, reset?.id)
        assertEquals("", reset?.content)
        assertEquals(MessageStatus.STREAMING, reset?.status)
        assertNull(repository.retryFailedMessage(assistant.id))
        assertEquals(2, repository.loadMessages(conversation.id).size)
    }

    @Test
    fun latestConversationReturnsMostRecentlyUpdatedNonArchived() = runBlocking {
        val first = repository.createConversation()
        repository.saveUserMessage(first.id, "first")
        advanceTime(5_000)
        val second = repository.createConversation()
        repository.saveUserMessage(second.id, "second")

        assertEquals(second.id, repository.latestConversation()?.id)

        repository.setArchived(second.id, true)
        assertEquals(first.id, repository.latestConversation()?.id)
    }

    @Test
    fun dataSurvivesDatabaseRecreation() = runBlocking {
        val dbName = "conversation-reopen-test.db"
        context.deleteDatabase(dbName)
        fun openDatabase(): OracleDatabase = Room.databaseBuilder(
            context,
            OracleDatabase::class.java,
            dbName,
        )
            .addMigrations(MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()

        val firstOpen = openDatabase()
        val firstRepo = ConversationRepositoryImpl(
            dao = firstOpen.conversationDao(),
            clock = { nowMillis },
            newId = { "id-${++idSequence}" },
        )
        val conversation = firstRepo.createConversation()
        firstRepo.saveUserMessage(conversation.id, "persist me")
        val assistant = firstRepo.appendAssistantMessage(conversation.id)
        firstRepo.updateAssistantMessage(
            assistant.id,
            "persisted reply",
            MessageStatus.COMPLETED,
            touchConversation = true,
        )
        firstOpen.close()

        val secondOpen = openDatabase()
        try {
            val secondRepo = ConversationRepositoryImpl(secondOpen.conversationDao())
            val restored = secondRepo.loadMessages(conversation.id)
            assertEquals(listOf("persist me", "persisted reply"), restored.map { it.content })
            assertEquals("persist me", secondRepo.getConversation(conversation.id)?.title)
        } finally {
            secondOpen.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun migration1to2PreservesDataAndAddsOrderingIndex() {
        val dbName = "conversation-migration-test.db"
        context.deleteDatabase(dbName)
        val databaseFile = context.getDatabasePath(dbName)
        databaseFile.parentFile?.mkdirs()

        // Recreate the v1 schema (identical tables, without the composite
        // message-ordering index added in v2) and seed rows at user_version 1.
        SQLiteDatabase.openOrCreateDatabase(databaseFile, null).use { sqlite ->
            sqlite.execSQL(
                "CREATE TABLE IF NOT EXISTS `conversations` (`id` TEXT NOT NULL, " +
                    "`title` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL, " +
                    "`updatedAtMillis` INTEGER NOT NULL, `isArchived` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`id`))",
            )
            sqlite.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_conversations_updatedAtMillis` " +
                    "ON `conversations` (`updatedAtMillis`)",
            )
            sqlite.execSQL(
                "CREATE TABLE IF NOT EXISTS `messages` (`id` TEXT NOT NULL, " +
                    "`conversationId` TEXT NOT NULL, `role` TEXT NOT NULL, " +
                    "`content` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL, " +
                    "`status` TEXT NOT NULL, PRIMARY KEY(`id`), " +
                    "FOREIGN KEY(`conversationId`) REFERENCES `conversations`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE )",
            )
            sqlite.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_messages_conversationId` " +
                    "ON `messages` (`conversationId`)",
            )
            sqlite.execSQL(
                "INSERT INTO conversations (id, title, createdAtMillis, updatedAtMillis, isArchived) " +
                    "VALUES ('conv-1', 'Legacy chat', 1000, 2000, 0)",
            )
            sqlite.execSQL(
                "INSERT INTO messages (id, conversationId, role, content, createdAtMillis, status) " +
                    "VALUES ('msg-1', 'conv-1', 'USER', 'legacy hello', 1500, 'COMPLETED')",
            )
            sqlite.version = 1
        }

        val migrated = Room.databaseBuilder(context, OracleDatabase::class.java, dbName)
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = ConversationRepositoryImpl(migrated.conversationDao())
            runBlocking {
                val messages = repo.loadMessages("conv-1")
                assertEquals(listOf("legacy hello"), messages.map { it.content })
                assertEquals("Legacy chat", repo.getConversation("conv-1")?.title)
            }
            migrated.openHelper.readableDatabase.query(
                "SELECT name FROM sqlite_master WHERE type = 'index' " +
                    "AND name = 'index_messages_conversationId_createdAtMillis_id'",
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
            }
            // Verify v3 memories table exists (from MIGRATION_2_3).
            migrated.openHelper.readableDatabase.query(
                "SELECT name FROM sqlite_master WHERE type = 'table' " +
                    "AND name = 'memories'",
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
            }

        } finally {
            migrated.close()
            context.deleteDatabase(dbName)
        }
    }
}
