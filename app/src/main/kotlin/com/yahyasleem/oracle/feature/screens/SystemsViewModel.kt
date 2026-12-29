package com.yahyasleem.oracle.feature.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yahyasleem.oracle.domain.ai.AiModel
import com.yahyasleem.oracle.domain.ai.AiProvider
import com.yahyasleem.oracle.domain.ai.AiProviderException
import com.yahyasleem.oracle.domain.ai.ApiKeyInfo
import com.yahyasleem.oracle.domain.ai.ApiKeyStore
import com.yahyasleem.oracle.domain.ai.SelectedModelStore
import com.yahyasleem.oracle.data.memory.MemoryExportFormatter
import com.yahyasleem.oracle.domain.memory.MemoryCategory
import com.yahyasleem.oracle.domain.memory.MemoryOrigin
import com.yahyasleem.oracle.domain.memory.MemoryQuery
import com.yahyasleem.oracle.domain.memory.MemoryRecord
import com.yahyasleem.oracle.domain.memory.MemoryRepository
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SystemsUiState(
    val hasStoredKey: Boolean = false,
    /** Typed but not yet saved key material. Never persisted in UI state beyond input. */
    val apiKeyInput: String = "",
    val isValidatingKey: Boolean = false,
    val keyStatusMessage: String? = null,
    val keyErrorMessage: String? = null,
    val validationInfo: ApiKeyInfo? = null,
    val models: List<AiModel> = emptyList(),
    val totalModelCount: Int = 0,
    val isLoadingModels: Boolean = false,
    val modelsErrorMessage: String? = null,
    val modelSearchQuery: String = "",
    val selectedModelId: String? = null,
    val memories: List<MemoryRecord> = emptyList(),
    val memoryDraft: String = "",
    val editingMemoryId: String? = null,
    val memoryErrorMessage: String? = null,
    val isExportingMemories: Boolean = false,
)

class SystemsViewModel(
    private val provider: AiProvider,
    private val apiKeyStore: ApiKeyStore,
    private val selectedModelStore: SelectedModelStore,
    private val memoryRepository: MemoryRepository? = null,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        SystemsUiState(
            hasStoredKey = apiKeyStore.hasApiKey(),
            selectedModelId = selectedModelStore.selectedModelId(),
        ),
    )
    val uiState: StateFlow<SystemsUiState> = _uiState.asStateFlow()

    private var allModels: List<AiModel> = emptyList()
    private var modelsJob: Job? = null
    private var validateJob: Job? = null

    init {
        loadModels()
        memoryRepository?.let { repository ->
            viewModelScope.launch {
                repository.observeMemories(MemoryQuery(limit = 100)).collect { records ->
                    _uiState.update { it.copy(memories = records) }
                }
            }
        }
    }

    fun onApiKeyInputChange(value: String) {
        _uiState.update {
            it.copy(apiKeyInput = value.take(MAX_KEY_INPUT_LENGTH), keyErrorMessage = null)
        }
    }

    /** Encrypts and stores the entered key without contacting the provider. */
    fun onSaveKey() {
        val key = _uiState.value.apiKeyInput.trim()
        if (key.isEmpty()) {
            _uiState.update {
                it.copy(
                    keyErrorMessage = "Enter an OpenRouter API key first.",
                    keyStatusMessage = null,
                )
            }
            return
        }
        apiKeyStore.saveApiKey(key)
        _uiState.update {
            it.copy(
                hasStoredKey = true,
                apiKeyInput = "",
                keyErrorMessage = null,
                keyStatusMessage = "Key saved encrypted on this device. " +
                    "Use Validate to confirm it with OpenRouter.",
            )
        }
    }

    /**
     * Validates the entered key (or the stored key when the field is blank)
     * against the provider. A successfully validated entered key is saved
     * encrypted; a failed validation never overwrites stored credentials.
     */
    fun onValidateKey() {
        if (_uiState.value.isValidatingKey) return
        val enteredKey = _uiState.value.apiKeyInput.trim()
        val effectiveKey = enteredKey.ifEmpty { apiKeyStore.loadApiKey().orEmpty() }
        if (effectiveKey.isEmpty()) {
            _uiState.update {
                it.copy(
                    keyErrorMessage = "Enter or save an OpenRouter API key to validate.",
                    keyStatusMessage = null,
                )
            }
            return
        }
        validateJob = viewModelScope.launch {
            _uiState.update { it.copy(isValidatingKey = true, keyErrorMessage = null) }
            try {
                val info = provider.validateApiKey(effectiveKey)
                if (enteredKey.isNotEmpty()) {
                    apiKeyStore.saveApiKey(enteredKey)
                }
                _uiState.update { current ->
                    current.copy(
                        isValidatingKey = false,
                        hasStoredKey = apiKeyStore.hasApiKey(),
                        apiKeyInput = if (enteredKey.isNotEmpty()) "" else current.apiKeyInput,
                        validationInfo = info,
                        keyErrorMessage = null,
                        keyStatusMessage = validationSummary(info),
                    )
                }
            } catch (e: CancellationException) {
                _uiState.update { it.copy(isValidatingKey = false) }
                throw e
            } catch (e: AiProviderException) {
                _uiState.update {
                    it.copy(
                        isValidatingKey = false,
                        keyStatusMessage = null,
                        keyErrorMessage = friendlyAiErrorMessage(e),
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isValidatingKey = false,
                        keyStatusMessage = null,
                        keyErrorMessage = "Validation failed. Try again.",
                    )
                }
            }
        }
    }

    fun onDeleteKey() {
        apiKeyStore.clearApiKey()
        _uiState.update {
            it.copy(
                hasStoredKey = false,
                apiKeyInput = "",
                validationInfo = null,
                keyErrorMessage = null,
                keyStatusMessage = "Saved API key deleted from this device.",
            )
        }
    }

    fun onRefreshModels() {
        loadModels()
    }

    fun onModelSearchChange(query: String) {
        _uiState.update { current ->
            current.copy(
                modelSearchQuery = query,
                models = filterModels(allModels, query),
            )
        }
    }

    fun onSelectModel(modelId: String) {
        selectedModelStore.setSelectedModelId(modelId)
        _uiState.update { it.copy(selectedModelId = modelId) }
    }

    fun onEditMemory(id: String) {
        val record = _uiState.value.memories.firstOrNull { it.id == id } ?: return
        if (record.status != com.yahyasleem.oracle.domain.memory.MemoryStatus.PENDING) return
        _uiState.update { it.copy(memoryDraft = record.content, editingMemoryId = id, memoryErrorMessage = null) }
    }

    fun onCancelMemoryEdit() {
        _uiState.update { it.copy(memoryDraft = "", editingMemoryId = null, memoryErrorMessage = null) }
    }

    fun onMemoryDraftChange(value: String) {
        _uiState.update { it.copy(memoryDraft = value.take(1000), memoryErrorMessage = null) }
    }

    fun onSaveMemory() {
        val repository = memoryRepository ?: return
        val content = _uiState.value.memoryDraft.trim()
        if (content.isBlank()) {
            _uiState.update { it.copy(memoryErrorMessage = "Enter a memory first.") }
            return
        }
        viewModelScope.launch {
            try {
                val editingId = _uiState.value.editingMemoryId
                if (editingId == null) {
                    repository.saveCandidate(content, MemoryCategory.OTHER, MemoryOrigin.USER_SUBMITTED)
                } else {
                    repository.updatePendingCandidate(editingId, content, MemoryCategory.OTHER)
                }
                _uiState.update { it.copy(memoryDraft = "", editingMemoryId = null, memoryErrorMessage = null) }
            } catch (_: Exception) {
                _uiState.update { it.copy(memoryErrorMessage = "Couldn't save this memory. Try again.") }
            }
        }
    }

    fun onApproveMemory(id: String) {
        viewModelScope.launch { memoryRepository?.approve(id, System.currentTimeMillis()) }
    }

    fun onRejectMemory(id: String) {
        viewModelScope.launch { memoryRepository?.reject(id, System.currentTimeMillis()) }
    }

    fun onDeleteMemory(id: String) {
        viewModelScope.launch {
            try {
                memoryRepository?.delete(id)
            } catch (_: Exception) {
                _uiState.update { it.copy(memoryErrorMessage = "Couldn't delete this memory. Try again.") }
            }
        }
    }

    /** Prepares a complete, read-only JSON export and returns it to the UI for SAF saving. */
    fun onPrepareMemoryExport(onReady: (String) -> Unit) {
        val repository = memoryRepository ?: return
        if (_uiState.value.isExportingMemories) return
        viewModelScope.launch {
            _uiState.update { it.copy(isExportingMemories = true, memoryErrorMessage = null) }
            try {
                val json = MemoryExportFormatter.toJson(repository.getAllMemories())
                onReady(json)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(memoryErrorMessage = "Couldn't prepare the memory export. Try again.") }
            } finally {
                _uiState.update { it.copy(isExportingMemories = false) }
            }
        }
    }
    override fun onCleared() {
        modelsJob?.cancel()
        validateJob?.cancel()
        super.onCleared()
    }

    private fun loadModels() {
        modelsJob?.cancel()
        modelsJob = viewModelScope.launch {
            _uiState.update {
                it.copy(isLoadingModels = true, modelsErrorMessage = null)
            }
            try {
                val models = provider.listModels(apiKeyStore.loadApiKey())
                allModels = models
                _uiState.update { current ->
                    current.copy(
                        isLoadingModels = false,
                        modelsErrorMessage = null,
                        models = filterModels(models, current.modelSearchQuery),
                        totalModelCount = models.size,
                    )
                }
            } catch (e: CancellationException) {
                _uiState.update { it.copy(isLoadingModels = false) }
                throw e
            } catch (e: AiProviderException) {
                _uiState.update {
                    it.copy(
                        isLoadingModels = false,
                        modelsErrorMessage = friendlyAiErrorMessage(e),
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingModels = false,
                        modelsErrorMessage = "Couldn't load the model catalogue. Try again.",
                    )
                }
            }
        }
    }

    private fun filterModels(models: List<AiModel>, query: String): List<AiModel> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return models
        return models.filter { model ->
            model.id.contains(trimmed, ignoreCase = true) ||
                model.displayName.contains(trimmed, ignoreCase = true)
        }
    }

    private fun validationSummary(info: ApiKeyInfo): String {
        val parts = mutableListOf("Validated with OpenRouter.")
        info.label?.takeIf { it.isNotBlank() }?.let { parts += "Key label: $it." }
        info.usageUsd?.let { parts += "Usage so far: ${formatUsd(it)}." }
        info.limitRemainingUsd?.let { parts += "Limit remaining: ${formatUsd(it)}." }
        info.isFreeTier?.let { parts += if (it) "Free tier account." else "Paid account." }
        return parts.joinToString(" ")
    }

    private fun formatUsd(value: Double): String =
        String.format(Locale.US, "$%.2f", value)

    private companion object {
        const val MAX_KEY_INPUT_LENGTH = 512
    }
}
