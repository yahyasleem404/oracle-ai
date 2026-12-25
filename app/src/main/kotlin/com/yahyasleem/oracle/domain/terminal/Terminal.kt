package com.yahyasleem.oracle.domain.terminal

import java.util.Locale

const val TERMINAL_MAX_INPUT_LENGTH = 256
const val TERMINAL_MAX_TRANSCRIPT_ENTRIES = 200
const val TERMINAL_MAX_ENTRY_CHARS = 4_000
val APPROVED_COMMAND_NAMES: Set<String> = setOf("help", "status", "about", "clear")

sealed interface ParsedCommand {
    data object Empty : ParsedCommand
    data class Unknown(val name: String) : ParsedCommand
    data class InvalidUsage(val name: String) : ParsedCommand
    data class Executable(val name: String) : ParsedCommand
}

object TerminalParser {
    fun parse(input: String): ParsedCommand {
        val trimmed = truncateTextToLimit(input, TERMINAL_MAX_INPUT_LENGTH).trim()
        if (trimmed.isEmpty()) return ParsedCommand.Empty
        val tokens = trimmed.split(Regex("\\s+"))
        val name = tokens.first().lowercase(Locale.ROOT)
        if (tokens.size > 1) return ParsedCommand.InvalidUsage(name)
        if (name !in APPROVED_COMMAND_NAMES) return ParsedCommand.Unknown(name)
        return ParsedCommand.Executable(name)
    }
}

sealed interface TerminalResult {
    data class Text(val lines: List<String>) : TerminalResult
    data class Error(val message: String) : TerminalResult
}

data class TerminalRuntimeInfo(
    val appName: String,
    val applicationId: String,
    val versionName: String,
    val versionCode: Int,
)

fun interface TerminalHandler {
    fun execute(): TerminalResult
}

class TerminalRegistry(private val runtime: TerminalRuntimeInfo) {
    private val handlers: Map<String, TerminalHandler> = mapOf(
        "help" to TerminalHandler { helpResult() },
        "status" to TerminalHandler {
            TerminalResult.Text(listOf("ORACLE Phase 1 — local command interpreter ready", "AI provider: not connected", "Terminal: available", "Memory/integrations: unavailable in this phase"))
        },
        "about" to TerminalHandler {
            TerminalResult.Text(listOf("${runtime.appName}", "Application: ${runtime.applicationId}", "Version: ${runtime.versionName}", "Version code: ${runtime.versionCode}"))
        },
        "clear" to TerminalHandler {
            TerminalResult.Text(emptyList())
        },
    )

    fun has(name: String): Boolean = name in handlers

    fun execute(parsed: ParsedCommand): TerminalResult = when (parsed) {
        ParsedCommand.Empty -> TerminalResult.Text(emptyList())
        is ParsedCommand.Unknown -> TerminalResult.Error("Unknown command: ${safeName(parsed.name)}. Type 'help' for available commands.")
        is ParsedCommand.InvalidUsage -> TerminalResult.Error("Usage: ${safeName(parsed.name)} takes no arguments.")
        is ParsedCommand.Executable -> {
            val handler = handlers[parsed.name]
            if (handler == null) {
                TerminalResult.Error("Unknown command. Type 'help' for available commands.")
            } else {
                try {
                    handler.execute().bounded()
                } catch (_: Exception) {
                    TerminalResult.Error("Command failed safely. No result was applied.")
                }
            }
        }
    }

    fun helpEntries(): List<String> = listOf(
        "help — list supported commands",
        "status — report local app readiness",
        "about — show app identity and build information",
        "clear — clear the visible transcript",
    )

    private fun helpResult(): TerminalResult =
        TerminalResult.Text(listOf("Supported commands:") + helpEntries())

    private fun safeName(name: String): String =
        truncateTextToLimit(name, 64).filter { it.isLetterOrDigit() || it == '_' || it == '-' }

    companion object
}

fun TerminalResult.bounded(): TerminalResult = when (this) {
    is TerminalResult.Text -> TerminalResult.Text(
        lines.take(TERMINAL_MAX_TRANSCRIPT_ENTRIES).map {
            truncateTextToLimit(it, TERMINAL_MAX_ENTRY_CHARS)
        },
    )
    is TerminalResult.Error ->
        TerminalResult.Error(truncateTextToLimit(message, TERMINAL_MAX_ENTRY_CHARS))
}
