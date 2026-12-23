package com.yahyasleem.oracle.feature.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.yahyasleem.oracle.R
import com.yahyasleem.oracle.ui.designsystem.OracleTheme
import com.yahyasleem.oracle.ui.designsystem.OracleTypography

@Composable
fun TerminalScreen(modifier: Modifier = Modifier) {
    val colors = OracleTheme.colors
    val spacing = OracleTheme.spacing
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.xl, vertical = spacing.xl),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        ScreenHeader(title = stringResource(R.string.nav_terminal), status = stringResource(R.string.terminal_unavailable_status))
        Text(
            text = stringResource(R.string.terminal_unavailable_message),
            style = OracleTypography.bodyMedium,
            color = colors.textSecondary,
        )

        ScreenCard(title = stringResource(R.string.terminal_empty_title)) {
            Text(
                text = stringResource(R.string.terminal_empty_message),
                style = OracleTypography.monoStatus,
                color = colors.textSecondary,
            )
        }

        ScreenCard(title = stringResource(R.string.terminal_reserved_title)) {
            Text(
                text = "help  ·  status  ·  about  ·  clear",
                style = OracleTypography.monoStatus,
                color = colors.accent,
            )
            Text(
                text = stringResource(R.string.terminal_reserved_message),
                style = OracleTypography.bodyMedium,
                color = colors.textSecondary,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF070A08)
@Composable
private fun TerminalScreenPreview() {
    OracleTheme { TerminalScreen() }
}
