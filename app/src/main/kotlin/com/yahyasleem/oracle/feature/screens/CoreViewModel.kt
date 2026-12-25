package com.yahyasleem.oracle.feature.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.yahyasleem.oracle.domain.terminal.truncateTextToLimit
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
 *
 * Truncation is grapheme-cluster safe (see `truncateTextToLimit` in the
 * terminal domain): a draft at the limit may therefore be shorter than
 * 4,000 code units when the cluster straddling the limit is dropped whole.
 */
const val CORE_MAX_DRAFT_LENGTH = 4_000

/**
 * Truncates without splitting a grapheme cluster such as an emoji surrogate
 * pair, a ZWJ sequence, a regional-indicator flag, or a base character plus
 * combining marks, and never emits an unpaired surrogate.
 */
internal fun truncateCoreDraft(
    draft: String,
    maxLength: Int = CORE_MAX_DRAFT_LENGTH,
): String = truncateTextToLimit(draft, maxLength)

/** Immutable state for the disconnected Phase 1 Core composer. */
data class CoreUiState(
    val draft: String = "",
    /**
     * True when the most recent draft input (or a restored draft) actually
     * exceeded the limit and text was dropped. This is tracked from the
     * attempted input, not inferred from `draft.length`, because
     * grapheme-safe truncation can leave fewer than [CORE_MAX_DRAFT_LENGTH]
     * code units while still having discarded a cluster.
     */
    val isDraftTruncated: Boolean = false,
)

class CoreViewModel(
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        CoreUiState(
            draft = truncateCoreDraft(savedStateHandle.get<String>(KEY_DRAFT).orEmpty()),
            isDraftTruncated = savedStateHandle.get<Boolean>(KEY_DRAFT_TRUNCATED)
                ?: (savedStateHandle.get<String>(KEY_DRAFT).orEmpty().length >
                    CORE_MAX_DRAFT_LENGTH),
        ),
    )
    val uiState: StateFlow<CoreUiState> = _uiState.asStateFlow()

    fun onDraftChange(draft: String) {
        val boundedDraft = truncateCoreDraft(draft)
        val truncated = draft.length > CORE_MAX_DRAFT_LENGTH
        val current = _uiState.value
        if (current.draft == boundedDraft && current.isDraftTruncated == truncated) return
        if (current.draft != boundedDraft) {
            savedStateHandle[KEY_DRAFT] = boundedDraft
        }
        savedStateHandle[KEY_DRAFT_TRUNCATED] = truncated
        _uiState.value = CoreUiState(draft = boundedDraft, isDraftTruncated = truncated)
    }

    private companion object {
        const val KEY_DRAFT = "core_draft"
        const val KEY_DRAFT_TRUNCATED = "core_draft_truncated"
    }
}
