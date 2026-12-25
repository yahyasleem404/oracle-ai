package com.yahyasleem.oracle.domain.terminal

sealed interface TerminalTranscriptEntry {
    data class Command(val text: String) : TerminalTranscriptEntry
    data class Output(val text: String, val isError: Boolean = false) : TerminalTranscriptEntry
}

data class TerminalUiState(
    val input: String = "",
    val transcript: List<TerminalTranscriptEntry> = emptyList(),
)

class TerminalEngine(private val registry: TerminalRegistry) {
    fun submit(state: TerminalUiState): TerminalUiState {
        val rawInput = truncateTextToLimit(state.input, TERMINAL_MAX_INPUT_LENGTH)
        val parsed = TerminalParser.parse(rawInput)
        if (parsed is ParsedCommand.Empty) return state.copy(input = "")

        if (parsed is ParsedCommand.Executable && parsed.name == "clear") {
            val result = registry.execute(parsed)
            if (result is TerminalResult.Text) {
                return state.copy(input = "", transcript = emptyList())
            }
        }

        val commandEntry = TerminalTranscriptEntry.Command(rawInput.trim())
            .bounded()
        val result = registry.execute(parsed)
        val outputEntries = when (result) {
            is TerminalResult.Text -> result.lines.map {
                TerminalTranscriptEntry.Output(
                    truncateTextToLimit(it, TERMINAL_MAX_ENTRY_CHARS),
                ).bounded()
            }
            is TerminalResult.Error -> listOf(
                TerminalTranscriptEntry.Output(
                    truncateTextToLimit(result.message, TERMINAL_MAX_ENTRY_CHARS),
                    isError = true,
                ).bounded(),
            )
        }

        val next = (state.transcript + commandEntry + outputEntries)
            .takeLast(TERMINAL_MAX_TRANSCRIPT_ENTRIES)
        return state.copy(input = "", transcript = next)
    }

    fun updateInput(state: TerminalUiState, input: String): TerminalUiState =
        state.copy(input = truncateTextToLimit(input, TERMINAL_MAX_INPUT_LENGTH))

    fun clear(state: TerminalUiState): TerminalUiState =
        state.copy(input = "", transcript = emptyList())
}

private fun TerminalTranscriptEntry.Command.bounded(): TerminalTranscriptEntry.Command =
    copy(text = truncateTextToLimit(text, TERMINAL_MAX_ENTRY_CHARS))

private fun TerminalTranscriptEntry.Output.bounded(): TerminalTranscriptEntry.Output =
    copy(text = truncateTextToLimit(text, TERMINAL_MAX_ENTRY_CHARS))
