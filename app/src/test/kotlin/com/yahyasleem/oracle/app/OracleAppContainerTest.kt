package com.yahyasleem.oracle.app

import com.yahyasleem.oracle.domain.terminal.TerminalRuntimeInfo
import com.yahyasleem.oracle.domain.terminal.TerminalTranscriptEntry
import com.yahyasleem.oracle.domain.terminal.TerminalUiState
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class OracleAppContainerTest {
    private val runtime = TerminalRuntimeInfo(
        appName = "Container Oracle",
        applicationId = "com.example.container",
        versionName = "1.2.3",
        versionCode = 7,
    )

    @Test
    fun terminalEngine_isApplicationScopedAndUsesInjectedRuntime() {
        val container = OracleAppContainer(runtime)

        assertSame(container.terminalEngine, container.terminalEngine)
        val result = container.terminalEngine.submit(TerminalUiState(input = "about"))
        val output = result.transcript
            .filterIsInstance<TerminalTranscriptEntry.Output>()
            .joinToString("\n") { it.text }

        assertTrue(output.contains("Container Oracle"))
        assertTrue(output.contains("Application: com.example.container"))
        assertTrue(output.contains("Version: 1.2.3"))
        assertTrue(output.contains("Version code: 7"))
    }
}
