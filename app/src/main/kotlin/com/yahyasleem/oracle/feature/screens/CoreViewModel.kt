package com.yahyasleem.oracle.feature.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import java.text.BreakIterator
import java.util.Locale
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

/**
 * Truncates without splitting a grapheme cluster such as an emoji surrogate
 * pair or a base character plus combining marks.
 */
internal fun truncateCoreDraft(
    draft: String,
    maxLength: Int = CORE_MAX_DRAFT_LENGTH,
): String {
    if (draft.length <= maxLength) return draft
    val iterator = BreakIterator.getCharacterInstance(Locale.ROOT)
    iterator.setText(draft)
    val end = iterator.preceding(maxLength + 1)
    return if (end <= 0) "" else draft.substring(0, end)
}

/** Immutable state for the disconnected Phase 1 Core composer. */
data class CoreUiState(
    val draft: String = "",
)

class CoreViewModel(
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        CoreUiState(
            draft = truncateCoreDraft(savedStateHandle.get<String>(KEY_DRAFT).orEmpty()),
        ),
    )
    val uiState: StateFlow<CoreUiState> = _uiState.asStateFlow()

    fun onDraftChange(draft: String) {
        val boundedDraft = truncateCoreDraft(draft)
        if (_uiState.value.draft == boundedDraft) return
        savedStateHandle[KEY_DRAFT] = boundedDraft
        _uiState.value = CoreUiState(draft = boundedDraft)
    }

    private companion object {
        const val KEY_DRAFT = "core_draft"
    }
}
