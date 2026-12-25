package com.yahyasleem.oracle.feature.screens

import com.yahyasleem.oracle.ai.FakeAiProvider
import com.yahyasleem.oracle.ai.InMemoryApiKeyStore
import com.yahyasleem.oracle.ai.InMemorySelectedModelStore
import com.yahyasleem.oracle.domain.ai.AiErrorKind
import com.yahyasleem.oracle.domain.ai.AiProviderException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SystemsViewModelTest {

    @Before
    fun setUpMainDispatcher() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun resetMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun init_loadsModelsAndStoredConfiguration() = runTest {
        val provider = FakeAiProvider()
        val viewModel = SystemsViewModel(
            provider = provider,
            apiKeyStore = InMemoryApiKeyStore("test-key-value"),
            selectedModelStore = InMemorySelectedModelStore("test/model-b"),
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.hasStoredKey)
        assertEquals("test/model-b", state.selectedModelId)
        assertEquals(2, state.models.size)
        assertEquals(2, state.totalModelCount)
        assertFalse(state.isLoadingModels)
        assertNull(state.modelsErrorMessage)
    }

    @Test
    fun modelsFailure_showsErrorAndRefreshRecovers() = runTest {
        val provider = FakeAiProvider().apply {
            modelsError = AiProviderException(AiErrorKind.CONNECTIVITY_FAILED)
        }
        val viewModel = SystemsViewModel(
            provider = provider,
            apiKeyStore = InMemoryApiKeyStore(),
            selectedModelStore = InMemorySelectedModelStore(),
        )
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoadingModels)
        assertTrue(viewModel.uiState.value.modelsErrorMessage!!.contains("reach OpenRouter"))
        assertTrue(viewModel.uiState.value.models.isEmpty())

        provider.modelsError = null
        viewModel.onRefreshModels()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.modelsErrorMessage)
        assertEquals(2, viewModel.uiState.value.models.size)
    }

    @Test
    fun modelSearch_filtersByNameAndId() = runTest {
        val viewModel = SystemsViewModel(
            provider = FakeAiProvider(),
            apiKeyStore = InMemoryApiKeyStore(),
            selectedModelStore = InMemorySelectedModelStore(),
        )
        advanceUntilIdle()

        viewModel.onModelSearchChange("model-b")
        assertEquals(listOf("test/model-b"), viewModel.uiState.value.models.map { it.id })

        viewModel.onModelSearchChange("MODEL A")
        assertEquals(listOf("test/model-a"), viewModel.uiState.value.models.map { it.id })

        viewModel.onModelSearchChange("")
        assertEquals(2, viewModel.uiState.value.models.size)
    }

    @Test
    fun selectModel_persistsSelection() = runTest {
        val selectedModelStore = InMemorySelectedModelStore()
        val viewModel = SystemsViewModel(
            provider = FakeAiProvider(),
            apiKeyStore = InMemoryApiKeyStore(),
            selectedModelStore = selectedModelStore,
        )
        advanceUntilIdle()

        viewModel.onSelectModel("test/model-a")

        assertEquals("test/model-a", selectedModelStore.storedModelId)
        assertEquals("test/model-a", viewModel.uiState.value.selectedModelId)
    }

    @Test
    fun saveKey_storesTrimmedKeyAndClearsInput() = runTest {
        val apiKeyStore = InMemoryApiKeyStore()
        val viewModel = SystemsViewModel(
            provider = FakeAiProvider(),
            apiKeyStore = apiKeyStore,
            selectedModelStore = InMemorySelectedModelStore(),
        )
        advanceUntilIdle()
        viewModel.onApiKeyInputChange("  test-key-value  ")

        viewModel.onSaveKey()

        assertEquals("test-key-value", apiKeyStore.storedKey)
        val state = viewModel.uiState.value
        assertTrue(state.hasStoredKey)
        assertEquals("", state.apiKeyInput)
        assertTrue(state.keyStatusMessage!!.contains("saved encrypted"))
        assertFalse(state.toString().contains("test-key-value"))
    }

    @Test
    fun validateEnteredKey_success_savesKeyAndShowsValidationInfo() = runTest {
        val apiKeyStore = InMemoryApiKeyStore()
        val provider = FakeAiProvider()
        val viewModel = SystemsViewModel(
            provider = provider,
            apiKeyStore = apiKeyStore,
            selectedModelStore = InMemorySelectedModelStore(),
        )
        advanceUntilIdle()
        viewModel.onApiKeyInputChange("test-key-value")

        viewModel.onValidateKey()
        advanceUntilIdle()

        assertEquals(listOf("test-key-value"), provider.validatedKeys)
        assertEquals("test-key-value", apiKeyStore.storedKey)
        val state = viewModel.uiState.value
        assertEquals("", state.apiKeyInput)
        assertEquals("test-key...abcd", state.validationInfo?.label)
        assertTrue(state.keyStatusMessage!!.contains("Validated with OpenRouter"))
        assertTrue(state.keyStatusMessage!!.contains("test-key...abcd"))
    }

    @Test
    fun validateInvalidKey_showsAuthErrorAndDoesNotStoreKey() = runTest {
        val apiKeyStore = InMemoryApiKeyStore()
        val provider = FakeAiProvider().apply {
            validateError = AiProviderException(
                AiErrorKind.AUTHENTICATION_FAILED,
                httpStatus = 401,
            )
        }
        val viewModel = SystemsViewModel(
            provider = provider,
            apiKeyStore = apiKeyStore,
            selectedModelStore = InMemorySelectedModelStore(),
        )
        advanceUntilIdle()
        viewModel.onApiKeyInputChange("bad-test-key")

        viewModel.onValidateKey()
        advanceUntilIdle()

        assertNull(apiKeyStore.storedKey)
        val state = viewModel.uiState.value
        assertTrue(state.keyErrorMessage!!.contains("rejected the saved API key"))
        assertFalse(state.keyErrorMessage!!.contains("bad-test-key"))
        assertFalse(state.isValidatingKey)
    }

    @Test
    fun validateStoredKey_whenInputIsBlank() = runTest {
        val provider = FakeAiProvider()
        val viewModel = SystemsViewModel(
            provider = provider,
            apiKeyStore = InMemoryApiKeyStore("stored-test-key"),
            selectedModelStore = InMemorySelectedModelStore(),
        )
        advanceUntilIdle()

        viewModel.onValidateKey()
        advanceUntilIdle()

        assertEquals(listOf("stored-test-key"), provider.validatedKeys)
        assertEquals("test-key...abcd", viewModel.uiState.value.validationInfo?.label)
    }

    @Test
    fun deleteKey_clearsStoreAndState() = runTest {
        val apiKeyStore = InMemoryApiKeyStore("test-key-value")
        val viewModel = SystemsViewModel(
            provider = FakeAiProvider(),
            apiKeyStore = apiKeyStore,
            selectedModelStore = InMemorySelectedModelStore(),
        )
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.hasStoredKey)

        viewModel.onDeleteKey()

        assertNull(apiKeyStore.storedKey)
        val state = viewModel.uiState.value
        assertFalse(state.hasStoredKey)
        assertEquals("", state.apiKeyInput)
        assertTrue(state.keyStatusMessage!!.contains("deleted"))
    }

    @Test
    fun saveKey_blankInput_setsError() = runTest {
        val viewModel = SystemsViewModel(
            provider = FakeAiProvider(),
            apiKeyStore = InMemoryApiKeyStore(),
            selectedModelStore = InMemorySelectedModelStore(),
        )
        advanceUntilIdle()

        viewModel.onSaveKey()

        assertTrue(viewModel.uiState.value.keyErrorMessage!!.contains("Enter an OpenRouter API key"))
    }
}
