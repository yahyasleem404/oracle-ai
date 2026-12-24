package com.yahyasleem.oracle.feature.screens

import androidx.lifecycle.SavedStateHandle
import com.yahyasleem.oracle.domain.terminal.TerminalEngine
import com.yahyasleem.oracle.domain.terminal.TerminalRegistry
import com.yahyasleem.oracle.domain.terminal.TerminalRuntimeInfo
import com.yahyasleem.oracle.domain.terminal.TerminalTranscriptEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TerminalViewModelTest {
    private val runtime = TerminalRuntimeInfo(
        appName = "Test Oracle",
        applicationId = "com.example.oracle.test",
        versionName = "9.8.7",
        versionCode = 42,
    )
    private val engine = TerminalEngine(TerminalRegistry(runtime))

    @Test
    fun initialState_isEmpty() {
        val viewModel = TerminalViewModel(engine, SavedStateHandle())

        assertEquals("", viewModel.uiState.value.input)
        assertTrue(viewModel.uiState.value.transcript.isEmpty())
    }

    @Test
    fun onInputChange_updatesInputAndRetainsExistingTranscript() {
        val viewModel = TerminalViewModel(engine, SavedStateHandle())

        viewModel.onInputChange("help")
        viewModel.onSubmit()
        viewModel.onInputChange("status")

        assertEquals("status", viewModel.uiState.value.input)
        assertTrue(viewModel.uiState.value.transcript.contains(TerminalTranscriptEntry.Command("help")))
    }

    @Test
    fun onSubmit_usesInjectedEngineAndUpdatesTranscript() {
        val viewModel = TerminalViewModel(engine, SavedStateHandle())

        viewModel.onInputChange("about")
        viewModel.onSubmit()

        val transcript = viewModel.uiState.value.transcript
        assertEquals("", viewModel.uiState.value.input)
        assertEquals(TerminalTranscriptEntry.Command("about"), transcript.first())
        val output = transcript.filterIsInstance<TerminalTranscriptEntry.Output>().joinToString("\n") { it.text }
        assertTrue(output.contains("Test Oracle"))
        assertTrue(output.contains("Application: com.example.oracle.test"))
        assertTrue(output.contains("Version: 9.8.7"))
        assertTrue(output.contains("Version code: 42"))
    }

    @Test
    fun onSubmit_recordsUnknownCommandAsSafeErrorOutput() {
        val viewModel = TerminalViewModel(engine, SavedStateHandle())

        viewModel.onInputChange("not-a-command")
        viewModel.onSubmit()

        val transcript = viewModel.uiState.value.transcript
        assertEquals(TerminalTranscriptEntry.Command("not-a-command"), transcript.first())
        val error = transcript.last() as TerminalTranscriptEntry.Output
        assertTrue(error.isError)
        assertEquals(
            "Unknown command: not-a-command. Type 'help' for available commands.",
            error.text,
        )
    }

    @Test
    fun onClear_clearsInputAndTranscript() {
        val viewModel = TerminalViewModel(engine, SavedStateHandle())
        viewModel.onInputChange("help")
        viewModel.onSubmit()
        viewModel.onInputChange("pending")
        assertFalse(viewModel.uiState.value.transcript.isEmpty())

        viewModel.onClear()

        assertEquals("", viewModel.uiState.value.input)
        assertTrue(viewModel.uiState.value.transcript.isEmpty())
    }

    @Test
    fun inputAndTranscript_areRestoredFromSavedStateHandle() {
        val savedStateHandle = SavedStateHandle()
        val original = TerminalViewModel(engine, savedStateHandle)
        original.onInputChange("status")
        original.onSubmit()
        original.onInputChange("about")

        val restored = TerminalViewModel(engine, savedStateHandle)

        assertEquals("about", restored.uiState.value.input)
        assertEquals(original.uiState.value.transcript, restored.uiState.value.transcript)
        assertTrue(restored.uiState.value.transcript.contains(TerminalTranscriptEntry.Command("status")))
    }
}
