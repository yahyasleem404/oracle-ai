package com.yahyasleem.oracle.feature.screens

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yahyasleem.oracle.R
import com.yahyasleem.oracle.domain.terminal.TerminalEngine
import com.yahyasleem.oracle.domain.terminal.TerminalRegistry
import com.yahyasleem.oracle.domain.terminal.TerminalRuntimeInfo
import com.yahyasleem.oracle.domain.terminal.TerminalSavedStateCodec
import com.yahyasleem.oracle.domain.terminal.TerminalTranscriptEntry
import com.yahyasleem.oracle.domain.terminal.TerminalUiState
import com.yahyasleem.oracle.ui.designsystem.OracleSizes
import com.yahyasleem.oracle.ui.designsystem.OracleSurface
import com.yahyasleem.oracle.ui.designsystem.OracleTheme
import com.yahyasleem.oracle.ui.designsystem.OracleTypography

@Composable
fun TerminalScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
    val runtime = TerminalRuntimeInfo(
        appName = "ORACLE",
        applicationId = context.packageName,
        versionName = packageInfo.versionName ?: "unknown",
        versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode.toInt()
        } else {
            @Suppress("DEPRECATION") packageInfo.versionCode
        },
    )
    val engine = TerminalEngine(TerminalRegistry(runtime))
    var state by rememberSaveable(stateSaver = TerminalUiStateSaver) {
        mutableStateOf(TerminalUiState())
    }

    TerminalScreenContent(
        state = state,
        onInputChange = { state = engine.updateInput(state, it) },
        onSubmit = { state = engine.submit(state) },
        onClear = { state = engine.clear(state) },
        modifier = modifier,
    )
}

@Composable
private fun TerminalScreenContent(
    state: TerminalUiState,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OracleTheme.colors
    val spacing = OracleTheme.spacing
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val submitAndDismissKeyboard: () -> Unit = {
        onSubmit()
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    LaunchedEffect(state.transcript.size) {
        if (state.transcript.isNotEmpty()) {
            // Command grammar and transcript heading precede transcript rows.
            listState.animateScrollToItem(state.transcript.size + 3)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = OracleTheme.spacing.xl, vertical = spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        ScreenHeader(
            title = stringResource(R.string.nav_terminal),
            status = stringResource(R.string.terminal_unavailable_status),
        )
        OracleSurface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                item {
                    Text(
                        text = stringResource(R.string.terminal_unavailable_message),
                        style = OracleTypography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
                item {
                    Text(
                        text = stringResource(R.string.terminal_reserved_title),
                        style = OracleTypography.titleMedium,
                        color = colors.textPrimary,
                    )
                }
                item {
                    Text(
                        text = stringResource(R.string.terminal_reserved_message),
                        style = OracleTypography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
                item {
                    Text(
                        text = stringResource(R.string.terminal_empty_title),
                        style = OracleTypography.titleMedium,
                        color = colors.textPrimary,
                    )
                }

                if (state.transcript.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.terminal_empty_message),
                            style = OracleTypography.monoStatus,
                            color = colors.textDisabled,
                        )
                    }
                } else {
                    items(state.transcript) { entry ->
                        when (entry) {
                            is TerminalTranscriptEntry.Command -> Text(
                                text = "> ${entry.text}",
                                style = OracleTypography.monoStatus,
                                color = colors.accent,
                            )
                            is TerminalTranscriptEntry.Output -> Text(
                                text = entry.text,
                                style = OracleTypography.monoStatus,
                                color = if (entry.isError) colors.error else colors.textPrimary,
                            )
                        }
                    }
                }

                item {
                    androidx.compose.material3.TextButton(
                        onClick = onClear,
                        modifier = Modifier.heightIn(min = OracleSizes.minTouchTarget),
                        enabled = state.transcript.isNotEmpty(),
                    ) {
                        Text(stringResource(R.string.terminal_clear_transcript))
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.Bottom,
        ) {
            OutlinedTextField(
                value = state.input,
                onValueChange = onInputChange,
                modifier = Modifier.weight(1f),
                label = { Text(stringResource(R.string.terminal_command_label)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedBorderColor = colors.focus,
                    unfocusedBorderColor = colors.border,
                    cursorColor = colors.accent,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submitAndDismissKeyboard() }),
            )
            Button(
                onClick = submitAndDismissKeyboard,
                enabled = state.input.isNotBlank(),
                modifier = Modifier.heightIn(min = OracleSizes.minTouchTarget),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.onAccent,
                    disabledContainerColor = colors.surfaceVariant,
                    disabledContentColor = colors.textDisabled,
                ),
            ) {
                Text(stringResource(R.string.terminal_run_command))
            }
        }
    }
}

private val TerminalUiStateSaver = androidx.compose.runtime.saveable.Saver<TerminalUiState, List<String>>(
    save = { state -> TerminalSavedStateCodec.save(state) },
    restore = { saved -> TerminalSavedStateCodec.restore(saved) },
)

@Preview(showBackground = true, backgroundColor = 0xFF070A08)
@Composable
private fun TerminalScreenPreview() {
    OracleTheme {
        TerminalScreenContent(
            state = TerminalUiState(),
            onInputChange = {},
            onSubmit = {},
            onClear = {},
        )
    }
}
