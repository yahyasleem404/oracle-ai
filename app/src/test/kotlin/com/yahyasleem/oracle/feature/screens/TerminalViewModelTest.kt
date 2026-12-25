package com.yahyasleem.oracle.feature.screens

import androidx.lifecycle.SavedStateHandle
import com.yahyasleem.oracle.domain.terminal.TERMINAL_MAX_INPUT_LENGTH
import com.yahyasleem.oracle.domain.terminal.TerminalEngine
import com.yahyasleem.oracle.domain.terminal.TerminalRegistry
import com.yahyasleem.oracle.domain.terminal.TerminalRuntimeInfo
import com.yahyasleem.oracle.domain.terminal.TerminalSavedStateCodec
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
    fun inputOnlyChange_persistsInputWithoutWritingTranscript() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = TerminalViewModel(engine, savedStateHandle)

        viewModel.onInputChange("help")

        assertEquals("help", savedStateHandle.get<String>("terminal_input"))
        assertFalse(savedStateHandle.contains("terminal_transcript"))
    }

    @Test
    fun inputOnlyChange_afterSubmit_doesNotRewriteStoredTranscript() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = TerminalViewModel(engine, savedStateHandle)
        viewModel.onInputChange("status")
        viewModel.onSubmit()
        assertEquals(
            TerminalSavedStateCodec.encodeTranscript(viewModel.uiState.value.transcript),
            savedStateHandle.get<String>("terminal_transcript"),
        )

        // Replace the stored transcript with a marker to detect whether a
        // subsequent input-only edit re-encodes and overwrites the key.
        savedStateHandle["terminal_transcript"] = "unchanged-marker"
        viewModel.onInputChange("about")

        assertEquals("about", viewModel.uiState.value.input)
        assertEquals("unchanged-marker", savedStateHandle.get<String>("terminal_transcript"))
        assertTrue(viewModel.uiState.value.transcript.contains(TerminalTranscriptEntry.Command("status")))
    }

    @Test
    fun submitAndClear_persistUpdatedInputAndTranscript() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = TerminalViewModel(engine, savedStateHandle)

        viewModel.onInputChange("help")
        viewModel.onSubmit()

        assertEquals("", savedStateHandle.get<String>("terminal_input"))
        assertEquals(
            TerminalSavedStateCodec.encodeTranscript(viewModel.uiState.value.transcript),
            savedStateHandle.get<String>("terminal_transcript"),
        )

        viewModel.onClear()

        assertEquals("", savedStateHandle.get<String>("terminal_input"))
        assertEquals("", savedStateHandle.get<String>("terminal_transcript"))
    }

    @Test
    fun noOpEvents_doNotWriteSavedState() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = TerminalViewModel(engine, savedStateHandle)

        viewModel.onInputChange("")
        viewModel.onSubmit()
        viewModel.onClear()

        assertFalse(savedStateHandle.contains("terminal_input"))
        assertFalse(savedStateHandle.contains("terminal_transcript"))
    }

    @Test
    fun emojiInputAtLimit_persistsWholeClustersWithoutTranscriptWrite() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = TerminalViewModel(engine, savedStateHandle)
        val fitting = "x".repeat(TERMINAL_MAX_INPUT_LENGTH - 2) + "😀"

        viewModel.onInputChange(fitting)

        assertEquals(fitting, viewModel.uiState.value.input)
        assertEquals(fitting, savedStateHandle.get<String>("terminal_input"))
        assertFalse(savedStateHandle.contains("terminal_transcript"))
    }

    @Test
    fun emojiInputStraddlingLimit_isTruncatedWholeAndPersistedWithoutTranscriptWrite() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = TerminalViewModel(engine, savedStateHandle)
        val prefix = "x".repeat(TERMINAL_MAX_INPUT_LENGTH - 1)

        viewModel.onInputChange(prefix + "😀tail")

        assertEquals(prefix, viewModel.uiState.value.input)
        assertEquals(prefix, savedStateHandle.get<String>("terminal_input"))
        assertFalse(savedStateHandle.contains("terminal_transcript"))
    }

    @Test
    fun oversizedInputAttemptBeyondLimit_isNoOpAndDoesNotWriteTranscript() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = TerminalViewModel(engine, savedStateHandle)
        val prefix = "x".repeat(TERMINAL_MAX_INPUT_LENGTH - 1)
        viewModel.onInputChange(prefix + "😀")
        val before = viewModel.uiState.value

        viewModel.onInputChange(prefix + "😀tail")

        assertEquals(before, viewModel.uiState.value)
        assertFalse(savedStateHandle.contains("terminal_transcript"))
    }

    @Test
    fun malformedRestoredInput_isSanitised() {
        val viewModel = TerminalViewModel(
            engine,
            SavedStateHandle(
                mapOf(
                    "terminal_input" to "a\uD800b",
                    "terminal_transcript" to "",
                ),
            ),
        )

        assertEquals("ab", viewModel.uiState.value.input)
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
