package com.yahyasleem.oracle.data.memory

import android.content.Context
import androidx.room.Room
import com.yahyasleem.oracle.data.conversation.OracleDatabase
import com.yahyasleem.oracle.domain.memory.MemoryCategory
import com.yahyasleem.oracle.domain.memory.MemoryOrigin
import com.yahyasleem.oracle.domain.memory.MemoryQuery
import com.yahyasleem.oracle.domain.memory.MemoryStatus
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
class MemoryRepositoryTest {
    private lateinit var database: OracleDatabase
    private lateinit var repository: MemoryRepositoryImpl
    private var now = 1_700_000_000_000L
    private var id = 0

    @Before
    fun setUp() {
        val context = RuntimeEnvironment.getApplication()
        database = Room.inMemoryDatabaseBuilder(context, OracleDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = MemoryRepositoryImpl(
            dao = database.memoryDao(),
            clock = { now },
            newId = { "memory-" + (++id) },
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun candidatesArePendingUntilExplicitlyApproved() = runBlocking {
        val candidate = repository.saveCandidate(
            content = "  Prefers concise explanations  ",
            category = MemoryCategory.PREFERENCE,
            origin = MemoryOrigin.AI_EXTRACTED,
        )
        assertEquals("Prefers concise explanations", candidate.content)
        assertEquals(MemoryStatus.PENDING, candidate.status)
        assertTrue(repository.retrieveApproved().isEmpty())
        assertEquals(listOf(candidate), repository.observeMemories(MemoryQuery(status = MemoryStatus.PENDING)).first())

        val approved = repository.approve(candidate.id, now + 10)
        assertEquals(MemoryStatus.APPROVED, approved?.status)
        assertEquals(listOf(approved), repository.retrieveApproved())
        assertNull(repository.approve(candidate.id, now + 20))
    }

    @Test
    fun pendingCandidateCanBeEditedAndRejectedButNeverRetrieved() = runBlocking {
        val candidate = repository.saveCandidate(
            content = "Initial",
            category = MemoryCategory.OTHER,
            origin = MemoryOrigin.USER_SUBMITTED,
        )
        now += 5
        val edited = repository.updatePendingCandidate(
            candidate.id,
            "  Updated preference  ",
            MemoryCategory.PREFERENCE,
        )
        assertEquals("Updated preference", edited?.content)
        assertEquals(MemoryCategory.PREFERENCE, edited?.category)

        now -= 1
        assertNull(repository.updatePendingCandidate(candidate.id, "stale edit", MemoryCategory.OTHER))
        now += 6
        val rejected = repository.reject(candidate.id, now)
        assertEquals(MemoryStatus.REJECTED, rejected?.status)
        assertNull(repository.approve(candidate.id, now + 1))
        assertTrue(repository.retrieveApproved().isEmpty())
        assertFalse(repository.delete(candidate.id + "-missing"))
        assertTrue(repository.delete(candidate.id))
        assertNull(repository.getById(candidate.id))
    }

    @Test
    fun exportQueryReturnsAllStatusesBeyondTheReviewLimitAndReflectsDeletion() = runBlocking {
        repeat(501) { index ->
            repository.saveCandidate(
                content = "Memory $index",
                category = MemoryCategory.OTHER,
                origin = MemoryOrigin.USER_SUBMITTED,
            )
        }
        val first = repository.getAllMemories()
        assertEquals(501, first.size)
        assertTrue(first.all { it.status == MemoryStatus.PENDING })

        val target = first.first()
        assertTrue(repository.approve(target.id, now + 1) != null)
        assertEquals(501, repository.getAllMemories().size)
        assertTrue(repository.delete(target.id))
        assertEquals(500, repository.getAllMemories().size)
        assertNull(repository.getById(target.id))
    }

    @Test
    fun blankCandidatesAndEditsAreRejected() = runBlocking {
        runCatching {
            repository.saveCandidate("  ", MemoryCategory.OTHER, MemoryOrigin.USER_SUBMITTED)
        }.onSuccess { error("Blank candidate should fail") }

        val candidate = repository.saveCandidate("valid", MemoryCategory.OTHER, MemoryOrigin.USER_SUBMITTED)
        assertNull(repository.updatePendingCandidate(candidate.id, " ", MemoryCategory.OTHER))
        assertEquals(MemoryStatus.PENDING, repository.getById(candidate.id)?.status)
    }
}
