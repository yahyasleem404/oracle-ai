package com.yahyasleem.oracle.feature.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Immutable state for the disconnected Phase 1 Core composer. */
data class CoreUiState(
    val draft: String = "",
)

class CoreViewModel(
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        CoreUiState(draft = savedStateHandle[KEY_DRAFT] ?: ""),
    )
    val uiState: StateFlow<CoreUiState> = _uiState.asStateFlow()

    fun onDraftChange(draft: String) {
        if (_uiState.value.draft == draft) return
        savedStateHandle[KEY_DRAFT] = draft
        _uiState.value = CoreUiState(draft = draft)
    }

    private companion object {
        const val KEY_DRAFT = "core_draft"
    }
}
