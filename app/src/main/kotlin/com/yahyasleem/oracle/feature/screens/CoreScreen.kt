package com.yahyasleem.oracle.feature.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.DateFormat
import java.util.Date
import com.yahyasleem.oracle.R
import com.yahyasleem.oracle.domain.conversation.Conversation
import com.yahyasleem.oracle.ui.designsystem.OracleShapes
import com.yahyasleem.oracle.ui.designsystem.OracleSizes
import com.yahyasleem.oracle.ui.designsystem.OracleTheme
import com.yahyasleem.oracle.ui.designsystem.OracleTypography

@Composable
fun CoreScreen(
    viewModel: CoreViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refreshConfiguration() }
    CoreScreenContent(
        state = state,
        onDraftChange = viewModel::onDraftChange,
        onSend = viewModel::onSend,
        onCancel = viewModel::onCancel,
        onRetry = viewModel::onRetry,
        onShowHistory = viewModel::onShowHistory,
        onDismissHistory = viewModel::onDismissHistory,
        onNewConversation = viewModel::onNewConversation,
        onOpenConversation = viewModel::onOpenConversation,
        onHistorySearchChange = viewModel::onHistorySearchChange,
        onRenameConversation = viewModel::onRenameConversation,
        onSetArchived = viewModel::onSetArchived,
        onRequestDeleteConversation = viewModel::onRequestDeleteConversation,
        onDismissDeleteConversation = viewModel::onDismissDeleteConversation,
        onConfirmDeleteConversation = viewModel::onConfirmDeleteConversation,
        modifier = modifier,
    )
}

@Composable
private fun CoreScreenContent(
    state: CoreUiState,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onCancel: () -> Unit,
    onRetry: (String) -> Unit,
    onShowHistory: () -> Unit,
    onDismissHistory: () -> Unit,
    onNewConversation: () -> Unit,
    onOpenConversation: (String) -> Unit,
    onHistorySearchChange: (String) -> Unit,
    onRenameConversation: (String, String) -> Unit,
    onSetArchived: (String, Boolean) -> Unit,
    onRequestDeleteConversation: (String) -> Unit,
    onDismissDeleteConversation: () -> Unit,
    onConfirmDeleteConversation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OracleTheme.colors
    val spacing = OracleTheme.spacing
    val listState = rememberLazyListState()
    val lastMessage = state.messages.lastOrNull()

    LaunchedEffect(state.messages.size, lastMessage?.content?.length ?: 0) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = spacing.md, vertical = spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        ScreenHeader(
            title = stringResource(R.string.nav_core),
            status = if (state.selectedModelId != null) {
                stringResource(R.string.core_connected_status, state.selectedModelId)
            } else {
                stringResource(R.string.core_disconnected_status)
            },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onNewConversation,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = OracleSizes.minTouchTarget),
            ) {
                Text(
                    text = stringResource(R.string.core_new_conversation),
                    maxLines = 1,
                    softWrap = false,
                )
            }
            OutlinedButton(
                onClick = onShowHistory,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = OracleSizes.minTouchTarget),
            ) {
                Text(
                    text = stringResource(R.string.core_conversations_short),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }

        state.conversationTitle?.let { title ->
            Text(
                text = title,
                style = OracleTypography.titleMedium,
                color = colors.textPrimary,
                maxLines = 1,
            )
        }

        // The transcript owns the flexible space. It must never compete with
        // the composer for a fixed-height viewport.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = if (state.messages.isEmpty()) Alignment.Center else Alignment.TopStart,
        ) {
            if (state.messages.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    Text(
                        text = stringResource(R.string.core_empty_title),
                        style = OracleTypography.titleMedium,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = stringResource(R.string.core_empty_message),
                        style = OracleTypography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    itemsIndexed(
                        state.messages,
                        key = { _, message -> message.id.ifBlank { "${message.hashCode()}" } },
                    ) { _, message ->
                        ChatMessageBubble(
                            message = message,
                            onRetry = if (message.isFailed && !state.isSending) onRetry else null,
                        )
                    }
                }
            }
        }

        if (!state.hasApiKey || state.selectedModelId == null) {
            Text(
                text = stringResource(
                    if (!state.hasApiKey) R.string.core_no_key_message
                    else R.string.core_no_model_message,
                ),
                style = OracleTypography.bodySmall,
                color = colors.textSecondary,
            )
        }

        state.errorMessage?.let { error ->
            Text(
                text = error,
                style = OracleTypography.bodySmall,
                color = colors.error,
                modifier = Modifier.semantics { contentDescription = error },
            )
        }

        if (state.isSending) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                CircularProgressIndicator(color = colors.accent)
                Text(
                    text = stringResource(R.string.core_generating),
                    style = OracleTypography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
        }

        // Compact, fixed composer: one-line by default, expands only as the
        // user writes. The obsolete in-memory-history note is intentionally gone.
        ScreenCard(title = stringResource(R.string.core_composer_title)) {
            OutlinedTextField(
                value = state.draft,
                onValueChange = onDraftChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp, max = 128.dp),
                placeholder = { Text(text = stringResource(R.string.core_composer_placeholder)) },
                minLines = 1,
                maxLines = 4,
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
                    onClick = onSend,
                    enabled = state.draft.isNotBlank() && !state.isSending,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = OracleSizes.minTouchTarget),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent,
                        disabledContainerColor = colors.surfaceVariant,
                        disabledContentColor = colors.textDisabled,
                    ),
                ) {
                    Text(text = stringResource(R.string.core_send))
                }
                if (state.isSending) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.heightIn(min = OracleSizes.minTouchTarget),
                    ) {
                        Text(text = stringResource(R.string.core_cancel))
                    }
                }
            }
        }
    }

    if (state.isHistoryVisible) {
        ConversationHistoryDialog(
            state = state,
            onDismiss = onDismissHistory,
            onSearchChange = onHistorySearchChange,
            onOpen = onOpenConversation,
            onRename = onRenameConversation,
            onSetArchived = onSetArchived,
            onRequestDelete = onRequestDeleteConversation,
        )
    }
    state.pendingDeleteConversationId?.let { pendingId ->
        val pendingTitle = state.historyConversations
            .firstOrNull { it.id == pendingId }?.title
            ?: stringResource(R.string.core_conversations)
        AlertDialog(
            onDismissRequest = onDismissDeleteConversation,
            title = { Text(text = stringResource(R.string.core_delete_title)) },
            text = {
                Text(
                    text = stringResource(R.string.core_delete_message, pendingTitle),
                    style = OracleTypography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmDeleteConversation) {
                    Text(text = stringResource(R.string.core_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteConversation) {
                    Text(text = stringResource(R.string.core_cancel))
                }
            },
        )
    }
}

@Composable
private fun ConversationHistoryDialog(
    state: CoreUiState,
    onDismiss: () -> Unit,
    onSearchChange: (String) -> Unit,
    onOpen: (String) -> Unit,
    onRename: (String, String) -> Unit,
    onSetArchived: (String, Boolean) -> Unit,
    onRequestDelete: (String) -> Unit,
) {
    val colors = OracleTheme.colors
    var editingId by remember { mutableStateOf<String?>(null) }
    var renameText by remember { mutableStateOf("") }
    val isSearching = state.historySearchQuery.isNotBlank()
    val conversations = if (isSearching) {
        state.historySearchResults.map { it.conversation }
    } else {
        state.historyConversations
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.core_conversations)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(OracleTheme.spacing.sm)) {
                OutlinedTextField(
                    value = state.historySearchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.core_history_search_label)) },
                    placeholder = { Text(text = stringResource(R.string.core_history_search_placeholder)) },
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
                if (conversations.isEmpty()) {
                    Text(
                        text = stringResource(
                            if (isSearching) R.string.core_no_search_results else R.string.core_no_conversations,
                        ),
                        style = OracleTypography.bodyMedium,
                        color = colors.textSecondary,
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(OracleTheme.spacing.sm),
                    ) {
                        itemsIndexed(conversations, key = { _, conversation -> conversation.id }) { _, conversation ->
                            val snippet = if (isSearching) {
                                state.historySearchResults
                                    .firstOrNull { it.conversation.id == conversation.id }
                                    ?.snippet
                            } else {
                                null
                            }
                            ConversationHistoryRow(
                                conversation = conversation,
                                snippet = snippet,
                                isCurrent = conversation.id == state.conversationId,
                                isEditing = editingId == conversation.id,
                                renameText = renameText,
                                onRenameTextChange = { renameText = it },
                                onOpen = { onOpen(conversation.id) },
                                onStartRename = {
                                    editingId = conversation.id
                                    renameText = conversation.title
                                },
                                onSaveRename = {
                                    onRename(conversation.id, renameText)
                                    editingId = null
                                },
                                onCancelRename = { editingId = null },
                                onToggleArchived = {
                                    onSetArchived(conversation.id, !conversation.isArchived)
                                },
                                onRequestDelete = { onRequestDelete(conversation.id) },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.core_close))
            }
        },
    )
}

@Composable
private fun ConversationHistoryRow(
    conversation: Conversation,
    snippet: String?,
    isCurrent: Boolean,
    isEditing: Boolean,
    renameText: String,
    onRenameTextChange: (String) -> Unit,
    onOpen: () -> Unit,
    onStartRename: () -> Unit,
    onSaveRename: () -> Unit,
    onCancelRename: () -> Unit,
    onToggleArchived: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    val colors = OracleTheme.colors
    val updatedText = remember(conversation.updatedAtMillis) {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
            .format(Date(conversation.updatedAtMillis))
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() }
            .padding(vertical = OracleTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(OracleTheme.spacing.xs),
    ) {
        Text(
            text = conversation.title,
            style = OracleTypography.titleMedium,
            color = colors.textPrimary,
        )
        Text(
            text = buildString {
                append(updatedText)
                if (conversation.isArchived) append(" · ").append(
                    stringResource(R.string.core_archived_label),
                )
                if (isCurrent) append(" · ").append(
                    stringResource(R.string.core_current_conversation),
                )
            },
            style = OracleTypography.labelMedium,
            color = colors.textSecondary,
        )
        snippet?.let { text ->
            Text(
                text = text,
                style = OracleTypography.bodyMedium,
                color = colors.textSecondary,
                maxLines = 2,
            )
        }
        if (isEditing) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(OracleTheme.spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = onRenameTextChange,
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        focusedBorderColor = colors.focus,
                        unfocusedBorderColor = colors.border,
                        cursorColor = colors.accent,
                    ),
                )
                TextButton(onClick = onSaveRename) {
                    Text(text = stringResource(R.string.core_save))
                }
                TextButton(onClick = onCancelRename) {
                    Text(text = stringResource(R.string.core_cancel))
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(OracleTheme.spacing.sm)) {
                TextButton(onClick = onStartRename) {
                    Text(text = stringResource(R.string.core_rename))
                }
                TextButton(onClick = onToggleArchived) {
                    Text(
                        text = stringResource(
                            if (conversation.isArchived) R.string.core_unarchive else R.string.core_archive,
                        ),
                    )
                }
                TextButton(onClick = onRequestDelete) {
                    Text(text = stringResource(R.string.core_delete), color = colors.error)
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(message: ChatUiMessage, onRetry: ((String) -> Unit)? = null) {
    val colors = OracleTheme.colors
    val isUser = message.role == ChatUiRole.USER
    val roleLabel = stringResource(
        if (isUser) R.string.core_role_user else R.string.core_role_assistant,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(if (isUser) 0.85f else 1f)
                .semantics {
                    contentDescription = "$roleLabel: ${message.content}"
                },
            shape = OracleShapes.small,
            color = when {
                message.isError -> colors.errorContainer
                isUser -> colors.accentContainer
                else -> colors.surfaceVariant
            },
            contentColor = when {
                message.isError -> colors.onError
                isUser -> colors.onAccentContainer
                else -> colors.textPrimary
            },
            border = BorderStroke(
                OracleSizes.hairline,
                if (isUser) colors.accentMuted else colors.border,
            ),
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = OracleTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(OracleTheme.spacing.xs),
            ) {
                Text(
                    text = roleLabel,
                    style = OracleTypography.labelMedium,
                    color = if (message.isError) colors.onError else colors.textSecondary,
                )
                Box(modifier = Modifier.padding(bottom = OracleTheme.spacing.sm)) {
                    Text(
                        text = message.content,
                        style = OracleTypography.bodyMedium,
                        color = if (message.isError) colors.onError else colors.textPrimary,
                    )
                }
                if (message.isFailed && onRetry != null) {
                    TextButton(onClick = { onRetry(message.id) }) {
                        Text(text = stringResource(R.string.core_retry))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF070A08)
@Composable
private fun CoreScreenPreview() {
    OracleTheme {
        CoreScreenContent(
            state = CoreUiState(),
            onDraftChange = {},
            onSend = {},
            onCancel = {},
            onRetry = {},
            onShowHistory = {},
            onDismissHistory = {},
            onNewConversation = {},
            onOpenConversation = {},
            onHistorySearchChange = {},
            onRenameConversation = { _, _ -> },
            onSetArchived = { _, _ -> },
            onRequestDeleteConversation = {},
            onDismissDeleteConversation = {},
            onConfirmDeleteConversation = {},
        )
    }
}