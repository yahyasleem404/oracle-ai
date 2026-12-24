package com.yahyasleem.oracle.feature.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.yahyasleem.oracle.domain.terminal.TerminalEngine
import com.yahyasleem.oracle.domain.terminal.TerminalSavedStateCodec
import com.yahyasleem.oracle.domain.terminal.TerminalUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TerminalViewModel(
    private val engine: TerminalEngine,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _uiState = MutableStateFlow(restoreState())
    val uiState: StateFlow<TerminalUiState> = _uiState.asStateFlow()

    fun onInputChange(input: String) {
        updateState(engine.updateInput(_uiState.value, input))
    }

    fun onSubmit() {
        updateState(engine.submit(_uiState.value))
    }

    fun onClear() {
        updateState(engine.clear(_uiState.value))
    }

    private fun restoreState(): TerminalUiState =
        TerminalSavedStateCodec.restore(
            listOf(
                savedStateHandle.get<String>(KEY_INPUT).orEmpty(),
                savedStateHandle.get<String>(KEY_TRANSCRIPT).orEmpty(),
            ),
        )

    private fun updateState(next: TerminalUiState) {
        val current = _uiState.value
        if (next == current) return

        if (next.input != current.input) {
            savedStateHandle[KEY_INPUT] = next.input
        }
        if (next.transcript != current.transcript) {
            savedStateHandle[KEY_TRANSCRIPT] =
                TerminalSavedStateCodec.encodeTranscript(next.transcript)
        }
        _uiState.value = next
    }

    private companion object {
        const val KEY_INPUT = "terminal_input"
        const val KEY_TRANSCRIPT = "terminal_transcript"
    }
}
