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
        assertTrue(text.contains("local command interpreter ready"))
        assertFalse(text.contains("shell"))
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

    @Test fun transcriptAndInputBoundsAreEnforcedByProductionEngine() {
        val engine = TerminalEngine(registry)
        val longInput = "x".repeat(TERMINAL_MAX_INPUT_LENGTH + 100)
        val updated = engine.updateInput(TerminalUiState(), longInput)
        assertEquals(TERMINAL_MAX_INPUT_LENGTH, updated.input.length)

        var state = TerminalUiState()
        repeat(40) {
            state = engine.submit(state.copy(input = "help"))
        }
        state = engine.submit(state.copy(input = "status"))

        assertEquals(TERMINAL_MAX_TRANSCRIPT_ENTRIES, state.transcript.size)
        assertEquals(
            TerminalTranscriptEntry.Command("status"),
            state.transcript.last { it is TerminalTranscriptEntry.Command },
        )
        assertEquals(
            TerminalTranscriptEntry.Output("Memory/integrations: unavailable in this phase"),
            state.transcript.last(),
        )
    }

    @Test fun perEntryOutputBoundIsEnforcedByProductionEngine() {
        val longAppNameRegistry = TerminalRegistry(
            runtime.copy(appName = "O".repeat(TERMINAL_MAX_ENTRY_CHARS + 500)),
        )
        val result = TerminalEngine(longAppNameRegistry).submit(TerminalUiState(input = "about"))
        val outputEntries = result.transcript.filterIsInstance<TerminalTranscriptEntry.Output>()
        assertEquals(TERMINAL_MAX_ENTRY_CHARS, outputEntries.first().text.length)
        assertTrue(outputEntries.all { it.text.length <= TERMINAL_MAX_ENTRY_CHARS })
    }

    @Test fun perEntryTextIsBoundedAndErrorsAreSafe() {
        val bounded = TerminalResult.Text(listOf("x".repeat(10_000))).bounded()
        assertEquals(TERMINAL_MAX_ENTRY_CHARS, (bounded as TerminalResult.Text).lines.first().length)
        val error = TerminalResult.Error("s".repeat(10_000)).bounded() as TerminalResult.Error
        assertEquals(TERMINAL_MAX_ENTRY_CHARS, error.message.length)
    }

    @Test fun savedStatePayloadIsConservativelyBoundedAndKeepsNewestEntries() {
        val transcript = (1..TERMINAL_MAX_TRANSCRIPT_ENTRIES).map {
            TerminalTranscriptEntry.Output("entry-$it-" + "x".repeat(TERMINAL_MAX_ENTRY_CHARS))
        }
        val saved = TerminalSavedStateCodec.save(
            TerminalUiState(input = "q".repeat(TERMINAL_MAX_INPUT_LENGTH + 10), transcript = transcript),
        )

        assertTrue(saved[1].length <= TERMINAL_MAX_SAVED_TRANSCRIPT_CHARS)
        assertEquals(TERMINAL_MAX_INPUT_LENGTH, saved[0].length)
        val restored = TerminalSavedStateCodec.restore(saved)
        assertTrue(restored.transcript.isNotEmpty())
        assertTrue(restored.transcript.size <= TERMINAL_MAX_TRANSCRIPT_ENTRIES)
        assertTrue(restored.transcript.all { entry -> entry.textLength() <= TERMINAL_MAX_ENTRY_CHARS })
        assertTrue((restored.transcript.last() as TerminalTranscriptEntry.Output).text.startsWith("entry-200-"))
    }

    @Test fun savedStateRestoreRejectsOversizeAndMalformedPayloadsDefensively() {
        assertTrue(
            TerminalSavedStateCodec.restore(
                listOf("safe", "x".repeat(TERMINAL_MAX_SAVED_TRANSCRIPT_CHARS + 1)),
            ).transcript.isEmpty(),
        )
        assertTrue(TerminalSavedStateCodec.decodeTranscript("O999999\nunsafe\n").isEmpty())
        val restored = TerminalSavedStateCodec.restore(listOf("i".repeat(1000), "C2\nok\n"))
        assertEquals(TERMINAL_MAX_INPUT_LENGTH, restored.input.length)
        assertEquals(listOf(TerminalTranscriptEntry.Command("ok")), restored.transcript)
    }

    private fun TerminalTranscriptEntry.textLength(): Int = when (this) {
        is TerminalTranscriptEntry.Command -> text.length
        is TerminalTranscriptEntry.Output -> text.length
    }

    @Test fun inputTruncationDoesNotSplitSupplementaryEmojiAtLimit() {
        val engine = TerminalEngine(registry)
        val fitting = "x".repeat(TERMINAL_MAX_INPUT_LENGTH - 2) + "😀"
        assertEquals(fitting, engine.updateInput(TerminalUiState(), fitting).input)
        val prefix = "x".repeat(TERMINAL_MAX_INPUT_LENGTH - 1)
        val truncated = engine.updateInput(TerminalUiState(), prefix + "😀tail").input
        assertEquals(prefix, truncated)
        assertWellFormedUtf16(truncated)
    }

    @Test fun inputTruncationDoesNotSplitZwjFlagOrCombiningClustersAtLimit() {
        val engine = TerminalEngine(registry)
        val family = "👨\u200D👩\u200D👧\u200D👦"
        val fittingFamily = "x".repeat(TERMINAL_MAX_INPUT_LENGTH - family.length) + family
        assertEquals(fittingFamily, engine.updateInput(TerminalUiState(), fittingFamily).input)
        val familyPrefix = "x".repeat(TERMINAL_MAX_INPUT_LENGTH - 1)
        assertEquals(
            familyPrefix,
            engine.updateInput(TerminalUiState(), familyPrefix + family).input,
        )

        val flag = "🇺🇸"
        assertEquals(
            "x".repeat(TERMINAL_MAX_INPUT_LENGTH - 3),
            engine.updateInput(
                TerminalUiState(),
                "x".repeat(TERMINAL_MAX_INPUT_LENGTH - 3) + flag,
            ).input,
        )

        val combiningPrefix = "x".repeat(TERMINAL_MAX_INPUT_LENGTH - 1)
        assertEquals(
            combiningPrefix,
            engine.updateInput(TerminalUiState(), combiningPrefix + "e\u0301").input,
        )
    }

    @Test fun inputTruncationDropsUnpairedSurrogates() {
        val engine = TerminalEngine(registry)
        assertEquals("ab", engine.updateInput(TerminalUiState(), "a\uD800b\uDC00").input)
        val prefix = "x".repeat(TERMINAL_MAX_INPUT_LENGTH - 1)
        val atLimit = engine.updateInput(TerminalUiState(), prefix + "\uD800tail").input
        assertEquals(prefix + "t", atLimit)
        assertWellFormedUtf16(atLimit)
    }

    @Test fun entryAndErrorBoundsDoNotSplitSupplementaryCharacters() {
        val atLimitText = "x".repeat(TERMINAL_MAX_ENTRY_CHARS - 2) + "😀"
        val text = TerminalResult.Text(listOf(atLimitText + "tail")).bounded() as TerminalResult.Text
        assertEquals(atLimitText, text.lines.first())
        val prefixText = TerminalResult.Text(
            listOf("x".repeat(TERMINAL_MAX_ENTRY_CHARS - 1) + "😀tail"),
        ).bounded() as TerminalResult.Text
        assertEquals("x".repeat(TERMINAL_MAX_ENTRY_CHARS - 1), prefixText.lines.first())

        val error = TerminalResult.Error(
            "x".repeat(TERMINAL_MAX_ENTRY_CHARS - 1) + "😀tail",
        ).bounded() as TerminalResult.Error
        assertEquals("x".repeat(TERMINAL_MAX_ENTRY_CHARS - 1), error.message)
        assertWellFormedUtf16(error.message)
    }

    @Test fun savedStateCodecDoesNotSplitSurrogatePairsOrKeepMalformedInput() {
        val entryPrefix = "x".repeat(TERMINAL_MAX_ENTRY_CHARS - 1)
        val saved = TerminalSavedStateCodec.save(
            TerminalUiState(
                input = "x".repeat(TERMINAL_MAX_INPUT_LENGTH - 1) + "😀tail",
                transcript = listOf(TerminalTranscriptEntry.Command(entryPrefix + "😀tail")),
            ),
        )
        val restored = TerminalSavedStateCodec.restore(saved)
        assertEquals("x".repeat(TERMINAL_MAX_INPUT_LENGTH - 1), restored.input)
        assertEquals(listOf(TerminalTranscriptEntry.Command(entryPrefix)), restored.transcript)
        assertWellFormedUtf16(restored.input)

        val malformedRestored = TerminalSavedStateCodec.restore(
            listOf("a\uD800b", "C3\na\uD800b\n"),
        )
        assertEquals("ab", malformedRestored.input)
        assertEquals(listOf(TerminalTranscriptEntry.Command("ab")), malformedRestored.transcript)
    }

    @Test fun parserAndSubmitHandleMalformedAndSupplementaryInputSafely() {
        val engine = TerminalEngine(registry)
        val submitted = engine.submit(TerminalUiState(input = "😀"))
        assertEquals(TerminalTranscriptEntry.Command("😀"), submitted.transcript.first())
        submitted.transcript.forEach { entry ->
            assertWellFormedUtf16(
                when (entry) {
                    is TerminalTranscriptEntry.Command -> entry.text
                    is TerminalTranscriptEntry.Output -> entry.text
                },
            )
        }
        val malformed = engine.submit(TerminalUiState(input = "\uD800help"))
        assertEquals(TerminalTranscriptEntry.Command("help"), malformed.transcript.first())
    }

    private fun assertWellFormedUtf16(text: String) {
        var index = 0
        while (index < text.length) {
            val char = text[index]
            when {
                char.isHighSurrogate() -> {
                    assertTrue(
                        "Unpaired high surrogate at $index",
                        index + 1 < text.length && text[index + 1].isLowSurrogate(),
                    )
                    index += 2
                }
                char.isLowSurrogate() -> assertTrue("Unpaired low surrogate at $index", false)
                else -> index++
            }
        }
    }

    @Test fun regionalIndicatorDoesNotGroupOrdinaryFollowingText() {
        val regionalU = "\uD83C\uDDFA" // U+1F1FA
        // RI is its own 2-unit cluster; following ASCII stays separate, so a
        // limit of 2 keeps the indicator instead of dropping both together.
        assertEquals(regionalU, truncateTextToLimit(regionalU + "abc", maxLength = 2))
        assertEquals(regionalU + "a", truncateTextToLimit(regionalU + "abc", maxLength = 3))
        assertEquals(regionalU + "abc", truncateTextToLimit(regionalU + "abc", maxLength = 5))
        // Ordinary supplementary text after a lone RI is likewise separate.
        assertEquals(regionalU, truncateTextToLimit(regionalU + "😀", maxLength = 3))
        assertEquals(regionalU + "😀", truncateTextToLimit(regionalU + "😀", maxLength = 4))
    }

    @Test fun flagPairIsKeptWholeAndFollowedByOrdinaryText() {
        val flag = "\uD83C\uDDFA\uD83C\uDDF8" // U+1F1FA U+1F1F8
        assertEquals(flag, truncateTextToLimit(flag + "abc", maxLength = 4))
        assertEquals(flag + "a", truncateTextToLimit(flag + "abc", maxLength = 5))
        assertEquals(flag + "abc", truncateTextToLimit(flag + "abc", maxLength = 7))
        // Limits inside the pair drop the whole flag rather than splitting it.
        assertEquals("", truncateTextToLimit(flag + "abc", maxLength = 3))
        assertEquals("", truncateTextToLimit(flag + "abc", maxLength = 2))
        assertEquals("", truncateTextToLimit(flag + "abc", maxLength = 1))
    }

    @Test fun flagPairAtTruncationBoundaryIsNeverSplit() {
        val flag = "\uD83C\uDDFA\uD83C\uDDF8"
        val text = "xxx" + flag + "tail"
        assertEquals("xxx" + flag, truncateTextToLimit(text, maxLength = 7))
        assertEquals("xxx", truncateTextToLimit(text, maxLength = 6))
        assertEquals("xxx", truncateTextToLimit(text, maxLength = 5))
        assertEquals("xxx" + flag + "t", truncateTextToLimit(text, maxLength = 8))
        assertEquals("ab", truncateTextToLimit("ab" + flag, maxLength = 5))
        assertEquals("ab" + flag, truncateTextToLimit("ab" + flag, maxLength = 6))
    }

    @Test fun threeRegionalIndicatorsPairThenLeaveOneUnpaired() {
        val first = "\uD83C\uDDFA"
        val second = "\uD83C\uDDF8"
        val third = "\uD83C\uDDE6" // U+1F1E6
        val text = first + second + third + "x"
        // Pair (4 units), then the remaining indicator as its own cluster.
        assertEquals(first + second, truncateTextToLimit(text, maxLength = 4))
        assertEquals(first + second, truncateTextToLimit(text, maxLength = 5))
        assertEquals(first + second + third, truncateTextToLimit(text, maxLength = 6))
        assertEquals(first + second + third + "x", truncateTextToLimit(text, maxLength = 7))
        val atSix = truncateTextToLimit(text, maxLength = 6)
        assertEquals(3, atSix.codePointCount(0, atSix.length))
    }

    @Test fun regionalIndicatorTruncationStaysWithinLimitAndWellFormed() {
        val regionalU = "\uD83C\uDDFA"
        val flag = regionalU + "\uD83C\uDDF8"
        val inputs = listOf(
            regionalU + "abc",
            flag + "abc",
            "xxx" + flag + "tail",
            flag + regionalU + "x",
            regionalU + "😀tail",
        )
        for (input in inputs) {
            for (limit in intArrayOf(1, 2, 3, 4, 5, 6, 7, 8)) {
                val result = truncateTextToLimit(input, maxLength = limit)
                assertTrue("length ${result.length} exceeds limit $limit", result.length <= limit)
                assertWellFormedUtf16(result)
            }
        }
    }

    @Test fun emptySubmissionAddsNothingToTranscript() {
        val engine = TerminalEngine(registry)
        val state = TerminalUiState(input = "   ", transcript = emptyList())
        val next = engine.submit(state)
        assertTrue(next.transcript.isEmpty())
        assertEquals("", next.input)
    }
}
