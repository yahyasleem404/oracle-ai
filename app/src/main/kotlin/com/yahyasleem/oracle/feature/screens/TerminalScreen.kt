package com.yahyasleem.oracle.feature.screens

import android.os.Build
import android.util.Base64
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import com.yahyasleem.oracle.R
import com.yahyasleem.oracle.domain.terminal.TerminalEngine
import com.yahyasleem.oracle.domain.terminal.TerminalRegistry
import com.yahyasleem.oracle.domain.terminal.TerminalRuntimeInfo
import com.yahyasleem.oracle.domain.terminal.TerminalTranscriptEntry
import com.yahyasleem.oracle.domain.terminal.TerminalUiState
import com.yahyasleem.oracle.ui.designsystem.OracleSizes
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

    LaunchedEffect(state.transcript.size) {
        if (state.transcript.isNotEmpty()) {
            listState.animateScrollToItem(state.transcript.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = spacing.xl, vertical = spacing.xl),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        ScreenHeader(
            title = "Terminal",
            status = "Local commands available",
        )
        Text(
            text = "Application command interpreter · no shell execution",
            style = OracleTypography.bodyMedium,
            color = colors.textSecondary,
        )

        ScreenCard(
            title = "Transcript",
            modifier = Modifier.weight(1f),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                if (state.transcript.isEmpty()) {
                    item {
                        Text(
                            text = "Ready. Type 'help' for supported commands.",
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
                label = { Text("Command") },
                supportingText = { Text("One command; no arguments") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedBorderColor = colors.focus,
                    unfocusedBorderColor = colors.border,
                    cursorColor = colors.accent,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            )
            Button(
                onClick = onSubmit,
                enabled = state.input.isNotBlank(),
                modifier = Modifier.heightIn(min = OracleSizes.minTouchTarget),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.onAccent,
                    disabledContainerColor = colors.surfaceVariant,
                    disabledContentColor = colors.textDisabled,
                ),
            ) { Text("Run") }
        }

        androidx.compose.material3.TextButton(
            onClick = onClear,
            enabled = state.transcript.isNotEmpty(),
        ) { Text("Clear transcript") }
    }
}

private val TerminalUiStateSaver = androidx.compose.runtime.saveable.Saver<TerminalUiState, List<Any>>(
    save = { state ->
        val encoded = state.transcript.joinToString("\u001F") { entry ->
            val (type, text) = when (entry) {
                is TerminalTranscriptEntry.Command -> "C" to entry.text
                is TerminalTranscriptEntry.Output -> (if (entry.isError) "E" else "O") to entry.text
            }
            "$type:${Base64.encodeToString(text.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)}"
        }
        listOf(state.input, encoded)
    },
    restore = { saved ->
        val input = saved.firstOrNull()?.toString().orEmpty().take(256)
        val encoded = saved.getOrNull(1)?.toString().orEmpty()
        val entries = if (encoded.isBlank()) emptyList() else encoded.split("\u001F").mapNotNull { item ->
            val parts = item.split(':', limit = 2)
            if (parts.size != 2) return@mapNotNull null
            val text = runCatching {
                String(Base64.decode(parts[1], Base64.NO_WRAP), Charsets.UTF_8)
            }.getOrElse { "" }
            when (parts[0]) {
                "C" -> TerminalTranscriptEntry.Command(text)
                "E" -> TerminalTranscriptEntry.Output(text, isError = true)
                "O" -> TerminalTranscriptEntry.Output(text)
                else -> null
            }
        }.take(200)
        TerminalUiState(input = input, transcript = entries)
    },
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
