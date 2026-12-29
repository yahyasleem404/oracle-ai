package com.yahyasleem.oracle.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModelProvider
import com.yahyasleem.oracle.domain.terminal.TerminalRuntimeInfo
import com.yahyasleem.oracle.domain.terminal.TerminalTranscriptEntry
import com.yahyasleem.oracle.domain.terminal.TerminalUiState
import com.yahyasleem.oracle.ai.FakeAiProvider
import com.yahyasleem.oracle.ai.FakeConversationRepository
import com.yahyasleem.oracle.ai.InMemoryApiKeyStore
import com.yahyasleem.oracle.ai.InMemorySelectedModelStore
import com.yahyasleem.oracle.feature.screens.TerminalViewModel
import com.yahyasleem.oracle.domain.memory.*
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OracleAppContainerTest {
    private val runtime = TerminalRuntimeInfo(
        appName = "Container Oracle",
        applicationId = "com.example.container",
        versionName = "1.2.3",
        versionCode = 7,
    )

    private fun testContainer() = OracleAppContainer(
        terminalRuntimeInfo = runtime,
        aiProvider = FakeAiProvider(),
        apiKeyStore = InMemoryApiKeyStore(),
        selectedModelStore = InMemorySelectedModelStore(),
        conversationRepository = FakeConversationRepository(),
        memoryRepository = object : MemoryRepository {
            override suspend fun saveCandidate(content: String, category: MemoryCategory, origin: MemoryOrigin, sourceConversationId: String?, sourceMessageId: String?): MemoryRecord = error("unused")
            override suspend fun getById(id: String): MemoryRecord? = null
            override fun observeMemories(query: MemoryQuery) = flowOf(emptyList<MemoryRecord>())
            override suspend fun updatePendingCandidate(id: String, content: String, category: MemoryCategory): MemoryRecord? = null
            override suspend fun approve(id: String, approvedAtMillis: Long): MemoryRecord? = null
            override suspend fun reject(id: String, rejectedAtMillis: Long): MemoryRecord? = null
            override suspend fun delete(id: String) = false
            override suspend fun getAllMemories() = emptyList<MemoryRecord>()
            override suspend fun retrieveApproved(limit: Int) = emptyList<MemoryRecord>()
        },
    )

    @Test
    fun terminalEngine_isApplicationScopedAndUsesInjectedRuntime() {
        val container = testContainer()

        val result = container.terminalEngine.submit(TerminalUiState(input = "about"))
        val output = result.transcript
            .filterIsInstance<TerminalTranscriptEntry.Output>()
            .joinToString("\n") { it.text }

        assertTrue(output.contains("Container Oracle"))
        assertTrue(output.contains("Application: com.example.container"))
        assertTrue(output.contains("Version: 1.2.3"))
        assertTrue(output.contains("Version code: 7"))
    }

    @Test
    fun terminalViewModelFactory_createsViewModelWithContainerEngine() {
        val container = testContainer()
        val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        try {
            val viewModel = ViewModelProvider(
                controller.get(),
                container.terminalViewModelFactory,
            )[TerminalViewModel::class.java]

            viewModel.onInputChange("about")
            viewModel.onSubmit()

            val transcript = viewModel.uiState.value.transcript
            assertEquals("", viewModel.uiState.value.input)
            assertEquals(TerminalTranscriptEntry.Command("about"), transcript.first())
            val output = transcript
                .filterIsInstance<TerminalTranscriptEntry.Output>()
                .joinToString("\n") { it.text }
            assertTrue(output.contains("Container Oracle"))
            assertTrue(output.contains("Application: com.example.container"))
            assertTrue(output.contains("Version: 1.2.3"))
            assertTrue(output.contains("Version code: 7"))
        } finally {
            controller.pause().stop().destroy()
        }
    }

    @Test
    fun terminalViewModelFactory_restoresStateThroughSavedStateHandle() {
        val container = testContainer()
        val originalController = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        val original = ViewModelProvider(
            originalController.get(),
            container.terminalViewModelFactory,
        )[TerminalViewModel::class.java]
        original.onInputChange("status")
        original.onSubmit()
        original.onInputChange("about")

        val savedState = Bundle()
        originalController.saveInstanceState(savedState)
        originalController.pause().stop().destroy()

        val restoredController = Robolectric.buildActivity(ComponentActivity::class.java)
            .create(savedState)
            .start()
            .resume()
        try {
            val restored = ViewModelProvider(
                restoredController.get(),
                container.terminalViewModelFactory,
            )[TerminalViewModel::class.java]

            assertEquals("about", restored.uiState.value.input)
            assertEquals(original.uiState.value.transcript, restored.uiState.value.transcript)
        } finally {
            restoredController.pause().stop().destroy()
        }
    }
}
