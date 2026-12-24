package com.yahyasleem.oracle.feature.screens

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Test

class CoreViewModelTest {

    @Test
    fun initialState_hasEmptyDraft() {
        val viewModel = CoreViewModel(SavedStateHandle())

        assertEquals(CoreUiState(draft = ""), viewModel.uiState.value)
    }

    @Test
    fun onDraftChange_updatesStateWithNewDraft() {
        val viewModel = CoreViewModel(SavedStateHandle())
        val initialState = viewModel.uiState.value

        viewModel.onDraftChange("Draft message")

        assertEquals("Draft message", viewModel.uiState.value.draft)
        assertEquals("", initialState.draft)
    }

    @Test
    fun onDraftChange_preservesMultilineDraftText() {
        val viewModel = CoreViewModel(SavedStateHandle())
        val draft = "Line one\nLine two"

        viewModel.onDraftChange(draft)

        assertEquals(draft, viewModel.uiState.value.draft)
    }

    @Test
    fun onDraftChange_acceptsDraftAtMaximumLength() {
        val viewModel = CoreViewModel(SavedStateHandle())
        val draft = "x".repeat(CORE_MAX_DRAFT_LENGTH)

        viewModel.onDraftChange(draft)

        assertEquals(CORE_MAX_DRAFT_LENGTH, viewModel.uiState.value.draft.length)
        assertEquals(draft, viewModel.uiState.value.draft)
    }

    @Test
    fun onDraftChange_truncatesDraftOverMaximumLength() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = CoreViewModel(savedStateHandle)
        val oversizedDraft = "x".repeat(CORE_MAX_DRAFT_LENGTH + 50)

        viewModel.onDraftChange(oversizedDraft)

        assertEquals(CORE_MAX_DRAFT_LENGTH, viewModel.uiState.value.draft.length)
        assertEquals(oversizedDraft.take(CORE_MAX_DRAFT_LENGTH), viewModel.uiState.value.draft)
        val restored = CoreViewModel(savedStateHandle)
        assertEquals(viewModel.uiState.value.draft, restored.uiState.value.draft)
    }

    @Test
    fun onDraftChange_doesNotSplitEmojiAtMaximumLength() {
        val viewModel = CoreViewModel(SavedStateHandle())
        val prefix = "x".repeat(CORE_MAX_DRAFT_LENGTH - 1)

        viewModel.onDraftChange(prefix + "😀tail")

        assertEquals(prefix, viewModel.uiState.value.draft)
    }

    @Test
    fun onDraftChange_doesNotSplitCombiningCharacterAtMaximumLength() {
        val viewModel = CoreViewModel(SavedStateHandle())
        val prefix = "x".repeat(CORE_MAX_DRAFT_LENGTH - 1)

        viewModel.onDraftChange(prefix + "e\u0301tail")

        assertEquals(prefix, viewModel.uiState.value.draft)
    }

    @Test
    fun draft_isRestoredFromSavedStateHandle() {
        val savedStateHandle = SavedStateHandle()
        val original = CoreViewModel(savedStateHandle)

        original.onDraftChange("Keep this draft")
        val restored = CoreViewModel(savedStateHandle)

        assertEquals("Keep this draft", restored.uiState.value.draft)
    }

    @Test
    fun restoredDraft_isBoundedToMaximumLength() {
        val oversizedDraft = "y".repeat(CORE_MAX_DRAFT_LENGTH + 25)
        val restored = CoreViewModel(
            SavedStateHandle(mapOf("core_draft" to oversizedDraft)),
        )

        assertEquals(CORE_MAX_DRAFT_LENGTH, restored.uiState.value.draft.length)
        assertEquals(oversizedDraft.take(CORE_MAX_DRAFT_LENGTH), restored.uiState.value.draft)
    }
}
