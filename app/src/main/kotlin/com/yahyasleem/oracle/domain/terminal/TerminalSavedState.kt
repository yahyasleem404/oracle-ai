package com.yahyasleem.oracle.domain.terminal

/**
 * Conservative Bundle/SavedStateRegistry payload codec. The transcript is
 * capped by UTF-16 character count independently from the in-memory 200-entry
 * limit. At two bytes per character, the 10,000-character transcript plus
 * bounded input and framing stays comfortably below an approximately 32 KB
 * saved-state budget.
 */
const val TERMINAL_MAX_SAVED_TRANSCRIPT_CHARS = 10_000

object TerminalSavedStateCodec {
    fun save(state: TerminalUiState): List<String> = listOf(
        truncateTextToLimit(state.input, TERMINAL_MAX_INPUT_LENGTH),
        encodeTranscript(state.transcript),
    )

    fun restore(saved: List<String>): TerminalUiState {
        val input = truncateTextToLimit(
            saved.getOrNull(0).orEmpty(),
            TERMINAL_MAX_INPUT_LENGTH,
        )
        val encoded = saved.getOrNull(1).orEmpty()
        val transcript = decodeTranscript(encoded)
        return TerminalUiState(input = input, transcript = transcript)
    }

    fun encodeTranscript(entries: List<TerminalTranscriptEntry>): String {
        val newestFirst = mutableListOf<String>()
        var usedChars = 0

        for (entry in entries.asReversed().take(TERMINAL_MAX_TRANSCRIPT_ENTRIES)) {
            val record = when (entry) {
                is TerminalTranscriptEntry.Command -> record('C', entry.text)
                is TerminalTranscriptEntry.Output -> record(
                    if (entry.isError) 'E' else 'O',
                    entry.text,
                )
            }
            if (usedChars + record.length > TERMINAL_MAX_SAVED_TRANSCRIPT_CHARS) break
            newestFirst += record
            usedChars += record.length
        }

        return newestFirst.asReversed().joinToString(separator = "")
    }

    fun decodeTranscript(encoded: String): List<TerminalTranscriptEntry> {
        if (encoded.length > TERMINAL_MAX_SAVED_TRANSCRIPT_CHARS) return emptyList()

        val entries = mutableListOf<TerminalTranscriptEntry>()
        var cursor = 0
        while (cursor < encoded.length && entries.size < TERMINAL_MAX_TRANSCRIPT_ENTRIES) {
            val kind = encoded[cursor]
            if (kind !in setOf('C', 'O', 'E')) break

            val lengthStart = cursor + 1
            val separator = encoded.indexOf('\n', startIndex = lengthStart)
            if (separator < 0) break
            val textLength = encoded.substring(lengthStart, separator).toIntOrNull() ?: break
            if (textLength !in 0..TERMINAL_MAX_ENTRY_CHARS) break

            val textStart = separator + 1
            val textEnd = textStart + textLength
            if (textEnd >= encoded.length || encoded[textEnd] != '\n') break
            val text = truncateTextToLimit(
                encoded.substring(textStart, textEnd),
                TERMINAL_MAX_ENTRY_CHARS,
            )
            entries += when (kind) {
                'C' -> TerminalTranscriptEntry.Command(text)
                'E' -> TerminalTranscriptEntry.Output(text, isError = true)
                else -> TerminalTranscriptEntry.Output(text)
            }
            cursor = textEnd + 1
        }
        return entries
    }

    private fun record(kind: Char, text: String): String {
        val boundedText = truncateTextToLimit(text, TERMINAL_MAX_ENTRY_CHARS)
        return "$kind${boundedText.length}\n$boundedText\n"
    }
}
