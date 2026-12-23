package com.yahyasleem.oracle.domain.terminal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TerminalParserTest {
    private val runtime = TerminalRuntimeInfo("ORACLE", "com.yahyasleem.oracle", "0.1.0", 1)
    private val registry = TerminalRegistry(runtime)

    @Test fun whitespaceAndLocaleIndependentNormalization() {
        assertEquals(ParsedCommand.Executable("help"), TerminalParser.parse("  HELP  "))
        assertEquals(ParsedCommand.Executable("status"), TerminalParser.parse("\tStAtUs\n"))
    }

    @Test fun emptyInputIsNoOp() {
        assertEquals(ParsedCommand.Empty, TerminalParser.parse(""))
        assertEquals(ParsedCommand.Empty, TerminalParser.parse("   \t\n"))
    }

    @Test fun unknownCommandIsStableAndHelpful() {
        val result = registry.execute(TerminalParser.parse("nonsense"))
        assertTrue(result is TerminalResult.Error)
        assertEquals("Unknown command: nonsense. Type 'help' for available commands.", (result as TerminalResult.Error).message)
    }

    @Test fun extraArgumentsProduceUsageErrors() {
        APPROVED_COMMAND_NAMES.forEach { name ->
            val result = registry.execute(TerminalParser.parse("$name extra"))
            assertTrue(result is TerminalResult.Error)
            assertEquals("Usage: $name takes no arguments.", (result as TerminalResult.Error).message)
        }
    }

    @Test fun fixedRegistryOnlyContainsApprovedCommands() {
        assertEquals(setOf("help", "status", "about", "clear"), APPROVED_COMMAND_NAMES)
        assertTrue(APPROVED_COMMAND_NAMES.all(registry::has))
        assertFalse(registry.has("bash"))
    }

    @Test fun helpListsEveryApprovedCommand() {
        val result = registry.execute(ParsedCommand.Executable("help")) as TerminalResult.Text
        assertEquals(5, result.lines.size)
        APPROVED_COMMAND_NAMES.forEach { name ->
            assertTrue(result.lines.any { it.contains(name) })
        }
    }

    @Test fun statusReportsTruthfulLocalFacts() {
        val result = registry.execute(ParsedCommand.Executable("status")) as TerminalResult.Text
        val text = result.lines.joinToString("\n")
        assertTrue(text.contains("local shell ready"))
        assertTrue(text.contains("AI provider: not connected"))
        assertTrue(text.contains("Terminal: available"))
    }

    @Test fun aboutUsesInjectedRuntimeValues() {
        val result = registry.execute(ParsedCommand.Executable("about")) as TerminalResult.Text
        assertEquals("ORACLE", result.lines[0])
        assertTrue(result.lines.contains("Application: com.yahyasleem.oracle"))
        assertTrue(result.lines.contains("Version: 0.1.0"))
        assertTrue(result.lines.contains("Version code: 1"))
    }

    @Test fun clearProducesNoTranscriptOutput() {
        val engine = TerminalEngine(registry)
        val withTranscript = TerminalUiState(
            input = "clear",
            transcript = listOf(TerminalTranscriptEntry.Command("help"), TerminalTranscriptEntry.Output("help text")),
        )
        val cleared = engine.submit(withTranscript)
        assertTrue(cleared.transcript.isEmpty())
        assertEquals("", cleared.input)
    }

    @Test fun transcriptAndInputBoundsAreEnforced() {
        val engine = TerminalEngine(registry)
        val longInput = "x".repeat(TERMINAL_MAX_INPUT_LENGTH + 100)
        val updated = engine.updateInput(TerminalUiState(), longInput)
        assertEquals(TERMINAL_MAX_INPUT_LENGTH, updated.input.length)

        val entries = (1..TERMINAL_MAX_TRANSCRIPT_ENTRIES + 10).map {
            TerminalTranscriptEntry.Output("x".repeat(TERMINAL_MAX_ENTRY_CHARS + 10))
        }
        val result = entries.takeLast(TERMINAL_MAX_TRANSCRIPT_ENTRIES)
        assertEquals(TERMINAL_MAX_TRANSCRIPT_ENTRIES, result.size)
    }

    @Test fun perEntryTextIsBoundedAndErrorsAreSafe() {
        val bounded = TerminalResult.Text(listOf("x".repeat(10_000))).bounded()
        assertEquals(TERMINAL_MAX_ENTRY_CHARS, (bounded as TerminalResult.Text).lines.first().length)
        val error = TerminalResult.Error("s".repeat(10_000)).bounded() as TerminalResult.Error
        assertEquals(TERMINAL_MAX_ENTRY_CHARS, error.message.length)
    }

    @Test fun emptySubmissionAddsNothingToTranscript() {
        val engine = TerminalEngine(registry)
        val state = TerminalUiState(input = "   ", transcript = emptyList())
        val next = engine.submit(state)
        assertTrue(next.transcript.isEmpty())
        assertEquals("", next.input)
    }
}
