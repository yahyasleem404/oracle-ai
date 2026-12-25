package com.yahyasleem.oracle.feature.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yahyasleem.oracle.R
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
        modifier = modifier,
    )
}

@Composable
private fun CoreScreenContent(
    state: CoreUiState,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onCancel: () -> Unit,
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
            .padding(horizontal = spacing.xl, vertical = spacing.xl),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        ScreenHeader(
            title = stringResource(R.string.nav_core),
            status = if (state.selectedModelId != null) {
                stringResource(R.string.core_connected_status, state.selectedModelId)
            } else {
                stringResource(R.string.core_disconnected_status)
            },
        )

        when {
            !state.hasApiKey -> ScreenCard(title = stringResource(R.string.core_empty_title)) {
                Text(
                    text = stringResource(R.string.core_no_key_message),
                    style = OracleTypography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
            state.selectedModelId == null -> ScreenCard(
                title = stringResource(R.string.core_empty_title),
            ) {
                Text(
                    text = stringResource(R.string.core_no_model_message),
                    style = OracleTypography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
            else -> Unit
        }

        if (state.messages.isEmpty()) {
            ScreenCard(title = stringResource(R.string.core_empty_title)) {
                Text(
                    text = stringResource(R.string.core_empty_message),
                    style = OracleTypography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                itemsIndexed(state.messages, key = { index, _ -> index }) { _, message ->
                    ChatMessageBubble(message = message)
                }
            }
        }

        state.errorMessage?.let { error ->
            Text(
                text = error,
                style = OracleTypography.bodyMedium,
                color = colors.error,
                modifier = Modifier.semantics {
                    contentDescription = error
                },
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

        ScreenCard(title = stringResource(R.string.core_composer_title)) {
            OutlinedTextField(
                value = state.draft,
                onValueChange = onDraftChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 72.dp),
                label = { Text(text = stringResource(R.string.core_composer_title)) },
                placeholder = { Text(text = stringResource(R.string.core_composer_placeholder)) },
                supportingText = { Text(text = stringResource(R.string.core_draft_note)) },
                minLines = 2,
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
}

@Composable
private fun ChatMessageBubble(message: ChatUiMessage) {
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
        )
    }
}
