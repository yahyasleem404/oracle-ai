package com.yahyasleem.oracle.feature.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yahyasleem.oracle.R
import com.yahyasleem.oracle.ui.designsystem.OracleSizes
import com.yahyasleem.oracle.ui.designsystem.OracleStatusTag
import com.yahyasleem.oracle.ui.designsystem.OracleTheme
import com.yahyasleem.oracle.ui.designsystem.OracleTypography

@Composable
fun CoreScreen(
    viewModel: CoreViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CoreScreenContent(
        draft = state.draft,
        isDraftTruncated = state.isDraftTruncated,
        onDraftChange = viewModel::onDraftChange,
        modifier = modifier,
    )
}

@Composable
private fun CoreScreenContent(
    draft: String,
    onDraftChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isDraftTruncated: Boolean = false,
) {
    val colors = OracleTheme.colors
    val spacing = OracleTheme.spacing
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.xl, vertical = spacing.xl),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        ScreenHeader(title = stringResource(R.string.nav_core), status = stringResource(R.string.core_disconnected_status))
        Text(
            text = stringResource(R.string.core_disconnected_message),
            style = OracleTypography.bodyMedium,
            color = colors.textSecondary,
        )

        ScreenCard(title = stringResource(R.string.core_empty_title)) {
            Text(
                text = stringResource(R.string.core_empty_message),
                style = OracleTypography.bodyMedium,
                color = colors.textSecondary,
            )
        }

        ScreenCard(title = stringResource(R.string.core_composer_title)) {
            OutlinedTextField(
                value = draft,
                onValueChange = onDraftChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                label = { Text(text = stringResource(R.string.core_composer_title)) },
                placeholder = { Text(text = stringResource(R.string.core_composer_placeholder)) },
                supportingText = {
                    Text(
                        text = stringResource(
                            if (isDraftTruncated) {
                                R.string.core_draft_limit
                            } else {
                                R.string.core_draft_note
                            },
                        ),
                    )
                },
                minLines = 4,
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

            Button(
                onClick = {},
                enabled = false,
                modifier = Modifier
                    .heightIn(min = OracleSizes.minTouchTarget)
                    .semantics { disabled() },
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = colors.surfaceVariant,
                    disabledContentColor = colors.textDisabled,
                ),
            ) {
                Text(text = stringResource(R.string.core_send_disabled))
            }
            OracleStatusTag(text = stringResource(R.string.core_send_explanation))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF070A08)
@Composable
private fun CoreScreenPreview() {
    OracleTheme { CoreScreenContent(draft = "", onDraftChange = {}) }
}
