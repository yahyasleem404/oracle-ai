package com.yahyasleem.oracle.feature.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Maximum Core draft length in UTF-16 code units.
 *
 * 4,000 matches the terminal's per-entry bound and keeps the draft comfortably
 * within Android saved-state limits without introducing durable document
 * storage. [SavedStateHandle] exists only for activity-recreation/restoration;
 * it is not durable document storage.
 */
const val CORE_MAX_DRAFT_LENGTH = 4_000

/** Immutable state for the disconnected Phase 1 Core composer. */
data class CoreUiState(
    val draft: String = "",
)

class CoreViewModel(
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        CoreUiState(
            draft = savedStateHandle.get<String>(KEY_DRAFT).orEmpty()
                .take(CORE_MAX_DRAFT_LENGTH),
        ),
    )
    val uiState: StateFlow<CoreUiState> = _uiState.asStateFlow()

    fun onDraftChange(draft: String) {
        val boundedDraft = draft.take(CORE_MAX_DRAFT_LENGTH)
        if (_uiState.value.draft == boundedDraft) return
        savedStateHandle[KEY_DRAFT] = boundedDraft
        _uiState.value = CoreUiState(draft = boundedDraft)
    }

    private companion object {
        const val KEY_DRAFT = "core_draft"
    }
}
