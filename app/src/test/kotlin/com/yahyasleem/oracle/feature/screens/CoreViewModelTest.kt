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
    fun draft_isRestoredFromSavedStateHandle() {
        val savedStateHandle = SavedStateHandle()
        val original = CoreViewModel(savedStateHandle)

        original.onDraftChange("Keep this draft")
        val restored = CoreViewModel(savedStateHandle)

        assertEquals("Keep this draft", restored.uiState.value.draft)
    }
}
