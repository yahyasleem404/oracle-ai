package com.yahyasleem.oracle.feature.screens

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.yahyasleem.oracle.R
import com.yahyasleem.oracle.domain.ai.AiModel
import com.yahyasleem.oracle.domain.memory.MemoryStatus
import com.yahyasleem.oracle.ui.designsystem.OracleDisclosure
import com.yahyasleem.oracle.ui.designsystem.OracleShapes
import com.yahyasleem.oracle.ui.designsystem.OracleSizes
import com.yahyasleem.oracle.ui.designsystem.OracleTheme
import com.yahyasleem.oracle.ui.designsystem.OracleTypography

internal fun toggleSystemsDisclosure(expanded: Boolean): Boolean = !expanded

private const val MAX_VISIBLE_MODELS = 50

@Composable
fun SystemsScreen(
    viewModel: SystemsViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val appVersion = remember(context.packageName) {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "unknown"
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var pendingMemoryExport by remember { mutableStateOf<String?>(null) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val json = pendingMemoryExport
        pendingMemoryExport = null
        if (uri == null) {
            exportStatus = "Export cancelled."
        } else if (json != null) {
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { output ->
                            output.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error("Unable to open the selected destination.")
                    }
                    exportStatus = "Memory export saved."
                } catch (_: Exception) {
                    exportStatus = "Couldn't save the export. Choose another location and try again."
                }
            }
        }
    }
    SystemsScreenContent(
        state = state,
        appVersion = appVersion,
        packageName = context.packageName,
        onApiKeyInputChange = viewModel::onApiKeyInputChange,
        onSaveKey = viewModel::onSaveKey,
        onValidateKey = viewModel::onValidateKey,
        onDeleteKey = viewModel::onDeleteKey,
        onRefreshModels = viewModel::onRefreshModels,
        onModelSearchChange = viewModel::onModelSearchChange,
        onSelectModel = viewModel::onSelectModel,
        onMemoryDraftChange = viewModel::onMemoryDraftChange,
        onSaveMemory = viewModel::onSaveMemory,
        onEditMemory = viewModel::onEditMemory,
        onCancelMemoryEdit = viewModel::onCancelMemoryEdit,
        onApproveMemory = viewModel::onApproveMemory,
        onRejectMemory = viewModel::onRejectMemory,
        onDeleteMemory = viewModel::onDeleteMemory,
        onExportMemories = { viewModel.onPrepareMemoryExport { json ->
            pendingMemoryExport = json
            exportStatus = null
            exportLauncher.launch("oracle-memory-export.json")
        } },
        exportStatus = exportStatus,
        modifier = modifier,
    )
}

@Composable
private fun SystemsScreenContent(
    state: SystemsUiState,
    appVersion: String,
    packageName: String,
    onApiKeyInputChange: (String) -> Unit,
    onSaveKey: () -> Unit,
    onValidateKey: () -> Unit,
    onDeleteKey: () -> Unit,
    onRefreshModels: () -> Unit,
    onModelSearchChange: (String) -> Unit,
    onSelectModel: (String) -> Unit,
    onMemoryDraftChange: (String) -> Unit,
    onSaveMemory: () -> Unit,
    onEditMemory: (String) -> Unit,
    onCancelMemoryEdit: () -> Unit,
    onApproveMemory: (String) -> Unit,
    onRejectMemory: (String) -> Unit,
    onDeleteMemory: (String) -> Unit,
    onExportMemories: () -> Unit,
    exportStatus: String?,
    modifier: Modifier = Modifier,
) {
    val spacing = OracleTheme.spacing
    val colors = OracleTheme.colors
    var deviceExpanded by rememberSaveable { mutableStateOf(false) }
    var intelligenceExpanded by rememberSaveable { mutableStateOf(false) }
    var integrationsExpanded by rememberSaveable { mutableStateOf(false) }
    var appearanceExpanded by rememberSaveable { mutableStateOf(false) }
    var aboutExpanded by rememberSaveable { mutableStateOf(false) }
    var memoryExpanded by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.xl, vertical = spacing.xl),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        ScreenHeader(title = stringResource(R.string.nav_systems), status = stringResource(R.string.systems_status))

        ScreenCard(title = stringResource(R.string.systems_overview_title)) {
            RegisterLine(
                "Provider",
                if (state.hasStoredKey) {
                    stringResource(R.string.ai_provider_openrouter)
                } else {
                    stringResource(R.string.ai_not_configured)
                },
            )
            RegisterLine(
                "Model",
                state.selectedModelId ?: stringResource(R.string.ai_not_configured),
            )
            RegisterLine("Appearance", "D-016 green on black")
        }

        OracleDisclosure(
            title = stringResource(R.string.systems_device_title),
            expanded = deviceExpanded,
            onToggle = { deviceExpanded = toggleSystemsDisclosure(deviceExpanded) },
        ) {
            RegisterLine("App", "ORACLE")
            RegisterLine("Version", appVersion)
            RegisterLine("Package", packageName)
            RegisterLine("Android", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            RegisterLine("Device", "${Build.MANUFACTURER} ${Build.MODEL}".trim())
        }

        OracleDisclosure(
            title = stringResource(R.string.systems_intelligence_title),
            expanded = intelligenceExpanded,
            onToggle = { intelligenceExpanded = toggleSystemsDisclosure(intelligenceExpanded) },
        ) {
            RegisterLine(
                "Provider",
                if (state.hasStoredKey) {
                    stringResource(R.string.ai_provider_openrouter)
                } else {
                    stringResource(R.string.ai_not_configured)
                },
            )
            RegisterLine(
                "Model",
                state.selectedModelId ?: stringResource(R.string.ai_not_configured),
            )
            RegisterLine("API key", if (state.hasStoredKey) stringResource(R.string.ai_key_saved) else stringResource(R.string.ai_key_not_saved))
            RegisterLine("Memory", "${state.memories.count { it.status == MemoryStatus.APPROVED }} approved · ${state.memories.count { it.status == MemoryStatus.PENDING }} pending")
            RegisterLine("Skills", "Unavailable in this phase")

            Text(
                text = stringResource(R.string.ai_key_title),
                style = OracleTypography.titleMedium,
                color = colors.textPrimary,
            )
            OutlinedTextField(
                value = state.apiKeyInput,
                onValueChange = onApiKeyInputChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(R.string.ai_key_title)) },
                placeholder = { Text(text = stringResource(R.string.ai_key_placeholder)) },
                supportingText = { Text(text = stringResource(R.string.ai_key_note)) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedBorderColor = colors.focus,
                    unfocusedBorderColor = colors.border,
                    focusedPlaceholderColor = colors.textDisabled,
                    unfocusedPlaceholderColor = colors.textDisabled,
                    cursorColor = colors.accent,
                ),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Button(
                    onClick = onSaveKey,
                    enabled = state.apiKeyInput.isNotBlank(),
                    modifier = Modifier.heightIn(min = OracleSizes.minTouchTarget),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent,
                        disabledContainerColor = colors.surfaceVariant,
                        disabledContentColor = colors.textDisabled,
                    ),
                ) {
                    Text(text = stringResource(R.string.ai_save_key))
                }
                OutlinedButton(
                    onClick = onValidateKey,
                    enabled = !state.isValidatingKey &&
                        (state.apiKeyInput.isNotBlank() || state.hasStoredKey),
                    modifier = Modifier.heightIn(min = OracleSizes.minTouchTarget),
                ) {
                    Text(text = stringResource(R.string.ai_validate_key))
                }
                OutlinedButton(
                    onClick = onDeleteKey,
                    enabled = state.hasStoredKey,
                    modifier = Modifier.heightIn(min = OracleSizes.minTouchTarget),
                ) {
                    Text(text = stringResource(R.string.ai_delete_key))
                }
            }
            if (state.isValidatingKey) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    CircularProgressIndicator(color = colors.accent)
                    Text(
                        text = stringResource(R.string.ai_validating),
                        style = OracleTypography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
            }
            state.keyStatusMessage?.let { message ->
                Text(
                    text = message,
                    style = OracleTypography.bodyMedium,
                    color = colors.accent,
                )
            }
            state.keyErrorMessage?.let { message ->
                Text(
                    text = message,
                    style = OracleTypography.bodyMedium,
                    color = colors.error,
                )
            }
            state.validationInfo?.let { info ->
                info.label?.let { RegisterLine(stringResource(R.string.ai_validation_label), it) }
                info.usageUsd?.let {
                    RegisterLine(
                        stringResource(R.string.ai_validation_usage),
                        formatUsd(it),
                    )
                }
                info.limitRemainingUsd?.let {
                    RegisterLine(
                        stringResource(R.string.ai_validation_limit_remaining),
                        formatUsd(it),
                    )
                }
                info.isFreeTier?.let {
                    RegisterLine(
                        "Account",
                        stringResource(
                            if (it) R.string.ai_free_tier_yes else R.string.ai_free_tier_no,
                        ),
                    )
                }
            }

            Text(
                text = stringResource(R.string.ai_models_title),
                style = OracleTypography.titleMedium,
                color = colors.textPrimary,
            )
            OutlinedTextField(
                value = state.modelSearchQuery,
                onValueChange = onModelSearchChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(R.string.ai_model_search_label)) },
                placeholder = { Text(text = stringResource(R.string.ai_model_search_placeholder)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedBorderColor = colors.focus,
                    unfocusedBorderColor = colors.border,
                    focusedPlaceholderColor = colors.textDisabled,
                    unfocusedPlaceholderColor = colors.textDisabled,
                    cursorColor = colors.accent,
                ),
            )
            when {
                state.isLoadingModels -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    CircularProgressIndicator(color = colors.accent)
                    Text(
                        text = stringResource(R.string.ai_models_loading),
                        style = OracleTypography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
                state.modelsErrorMessage != null -> Column(
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Text(
                        text = state.modelsErrorMessage,
                        style = OracleTypography.bodyMedium,
                        color = colors.error,
                    )
                    OutlinedButton(
                        onClick = onRefreshModels,
                        modifier = Modifier.heightIn(min = OracleSizes.minTouchTarget),
                    ) {
                        Text(text = stringResource(R.string.ai_models_retry))
                    }
                }
                state.models.isEmpty() -> Text(
                    text = stringResource(R.string.ai_models_no_match),
                    style = OracleTypography.bodyMedium,
                    color = colors.textSecondary,
                )
                else -> Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    state.models.take(MAX_VISIBLE_MODELS).forEach { model ->
                        ModelRow(
                            model = model,
                            isSelected = model.id == state.selectedModelId,
                            onSelect = { onSelectModel(model.id) },
                        )
                    }
                    if (state.models.size > MAX_VISIBLE_MODELS) {
                        Text(
                            text = stringResource(
                                R.string.ai_models_showing,
                                state.models.size,
                                state.totalModelCount,
                            ),
                            style = OracleTypography.bodyMedium,
                            color = colors.textSecondary,
                        )
                    }
                }
            }
        }

        OracleDisclosure(
            title = "Memory",
            expanded = memoryExpanded,
            onToggle = { memoryExpanded = toggleSystemsDisclosure(memoryExpanded) },
        ) {
            Text("Save a fact or preference. New entries stay pending until you approve them.", style = OracleTypography.bodyMedium, color = colors.textSecondary)
            OutlinedTextField(
                value = state.memoryDraft,
                onValueChange = onMemoryDraftChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Memory") },
                placeholder = { Text("e.g. I prefer concise explanations") },
                minLines = 2,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedBorderColor = colors.focus,
                    unfocusedBorderColor = colors.border,
                    cursorColor = colors.accent,
                ),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Button(onClick = onSaveMemory, enabled = state.memoryDraft.isNotBlank()) {
                    Text(if (state.editingMemoryId == null) "Save for review" else "Save changes")
                }
                if (state.editingMemoryId != null) OutlinedButton(onClick = onCancelMemoryEdit) { Text("Cancel") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                OutlinedButton(
                    onClick = onExportMemories,
                    enabled = state.memories.isNotEmpty() && !state.isExportingMemories,
                ) {
                    Text(if (state.isExportingMemories) "Preparing export…" else "Export all memories")
                }
            }
            exportStatus?.let { Text(it, color = colors.accent, style = OracleTypography.bodyMedium) }
            state.memoryErrorMessage?.let { Text(it, color = colors.error, style = OracleTypography.bodyMedium) }
            if (state.memories.isEmpty()) {
                Text("No memories saved yet.", style = OracleTypography.bodyMedium, color = colors.textSecondary)
            } else {
                state.memories.forEach { memory ->
                    ScreenCard(title = memory.status.name.lowercase().replaceFirstChar { it.uppercase() }) {
                        Text(memory.content, style = OracleTypography.bodyMedium, color = colors.textPrimary)
                        RegisterLine("Category", memory.category.name.lowercase().replace('_', ' '))
                        RegisterLine(
                            "Origin",
                            when (memory.origin) {
                                com.yahyasleem.oracle.domain.memory.MemoryOrigin.USER_SUBMITTED -> "Added manually"
                                com.yahyasleem.oracle.domain.memory.MemoryOrigin.AI_EXTRACTED -> "Suggested from a conversation"
                            },
                        )
                        memory.sourceConversationId?.let { sourceId ->
                            RegisterLine("Source conversation", sourceId)
                        }
                        memory.sourceMessageId?.let { sourceId ->
                            RegisterLine("Source message", sourceId)
                        }
                        RegisterLine(
                            "Updated",
                            java.text.DateFormat.getDateTimeInstance(
                                java.text.DateFormat.MEDIUM,
                                java.text.DateFormat.SHORT,
                            ).format(java.util.Date(memory.updatedAtMillis)),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            if (memory.status == MemoryStatus.PENDING) {
                                OutlinedButton(onClick = { onEditMemory(memory.id) }) { Text("Edit") }
                                Button(onClick = { onApproveMemory(memory.id) }) { Text("Approve") }
                                OutlinedButton(onClick = { onRejectMemory(memory.id) }) { Text("Reject") }
                            }
                            OutlinedButton(onClick = { onDeleteMemory(memory.id) }) { Text("Delete") }
                        }
                    }
                }
            }
        }
        OracleDisclosure(
            title = stringResource(R.string.systems_integrations_title),
            expanded = integrationsExpanded,
            onToggle = { integrationsExpanded = toggleSystemsDisclosure(integrationsExpanded) },
        ) {
            RegisterLine("Obsidian", "Planned — not available")
            RegisterLine("Other integrations", "Planned — not available")
        }

        OracleDisclosure(
            title = stringResource(R.string.systems_appearance_title),
            expanded = appearanceExpanded,
            onToggle = { appearanceExpanded = toggleSystemsDisclosure(appearanceExpanded) },
        ) {
            RegisterLine("Appearance", "D-016 green on black")
            RegisterLine("Theme selector", "Not present")
        }

        OracleDisclosure(
            title = stringResource(R.string.systems_about_title),
            expanded = aboutExpanded,
            onToggle = { aboutExpanded = toggleSystemsDisclosure(aboutExpanded) },
        ) {
            Text(
                text = stringResource(R.string.systems_about_message),
                style = OracleTypography.bodyMedium,
                color = OracleTheme.colors.textSecondary,
            )
        }
    }
}

@Composable
private fun ModelRow(model: AiModel, isSelected: Boolean, onSelect: () -> Unit) {
    val colors = OracleTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onSelect),
        shape = OracleShapes.small,
        color = colors.surfaceVariant,
        contentColor = colors.textPrimary,
        border = BorderStroke(
            OracleSizes.hairline,
            if (isSelected) colors.accentMuted else colors.border,
        ),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = OracleTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(OracleTheme.spacing.sm),
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onSelect,
                colors = RadioButtonDefaults.colors(
                    selectedColor = colors.accent,
                    unselectedColor = colors.textSecondary,
                ),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(OracleTheme.spacing.xs),
            ) {
                Text(text = model.displayName, style = OracleTypography.bodyMedium, color = colors.textPrimary)
                Text(text = model.id, style = OracleTypography.labelMedium, color = colors.textSecondary)
                model.contextLength?.let { contextLength ->
                    Text(
                        text = stringResource(R.string.ai_model_context, formatCount(contextLength)),
                        style = OracleTypography.labelMedium,
                        color = colors.textSecondary,
                    )
                }
                if (isSelected) {
                    Text(
                        text = stringResource(R.string.ai_model_selected),
                        style = OracleTypography.labelMedium,
                        color = colors.accent,
                    )
                }
            }
        }
    }
}

@Composable
private fun RegisterLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(OracleTheme.spacing.xs)) {
        Text(text = label, style = OracleTypography.labelMedium, color = OracleTheme.colors.textSecondary)
        Text(text = value, style = OracleTypography.bodyMedium, color = OracleTheme.colors.textPrimary)
    }
}

private fun formatCount(value: Long): String =
    java.text.NumberFormat.getInstance(java.util.Locale.US).format(value)

private fun formatUsd(value: Double): String =
    String.format(java.util.Locale.US, "$%.2f", value)

@Preview(showBackground = true, backgroundColor = 0xFF070A08)
@Composable
private fun SystemsScreenPreview() {
    OracleTheme {
        SystemsScreenContent(
            state = SystemsUiState(),
            appVersion = "0.1.0",
            packageName = "com.yahyasleem.oracle",
            onApiKeyInputChange = {},
            onSaveKey = {},
            onValidateKey = {},
            onDeleteKey = {},
            onRefreshModels = {},
            onModelSearchChange = {},
            onSelectModel = {},
            onMemoryDraftChange = {},
            onSaveMemory = {},
            onEditMemory = {},
            onCancelMemoryEdit = {},
            onApproveMemory = {},
            onRejectMemory = {},
            onDeleteMemory = {},
            onExportMemories = {},
            exportStatus = null,
        )
    }
}
