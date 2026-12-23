package com.yahyasleem.oracle.feature.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yahyasleem.oracle.R
import com.yahyasleem.oracle.navigation.OracleDestination
import com.yahyasleem.oracle.ui.designsystem.OracleSizes
import com.yahyasleem.oracle.ui.designsystem.OracleSurface
import com.yahyasleem.oracle.ui.designsystem.OracleTheme
import com.yahyasleem.oracle.ui.designsystem.OracleTypography

@Composable
fun HomeScreen(
    onNavigate: (OracleDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OracleTheme.colors
    val spacing = OracleTheme.spacing
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.xl, vertical = spacing.xl),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        ScreenHeader(title = stringResource(R.string.app_name), status = stringResource(R.string.home_status))
        Text(
            text = stringResource(R.string.home_greeting),
            style = OracleTypography.bodyLarge,
            color = colors.textSecondary,
        )

        ScreenCard(title = stringResource(R.string.home_ready_title)) {
            Text(
                text = stringResource(R.string.home_ready_message),
                style = OracleTypography.bodyMedium,
                color = colors.textSecondary,
            )
        }

        ScreenCard(title = stringResource(R.string.home_open_title)) {
            ShortcutButton("Core", stringResource(R.string.home_core_shortcut), onClick = { onNavigate(OracleDestination.CORE) })
            ShortcutButton("Terminal", stringResource(R.string.home_terminal_shortcut), onClick = { onNavigate(OracleDestination.TERMINAL) })
            ShortcutButton("Systems", stringResource(R.string.home_systems_shortcut), onClick = { onNavigate(OracleDestination.SYSTEMS) })
        }

        ScreenCard(title = stringResource(R.string.home_available_title)) {
            Text(
                text = stringResource(R.string.home_available_message),
                style = OracleTypography.bodyMedium,
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
private fun ShortcutButton(
    name: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    androidx.compose.material3.Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = OracleSizes.minTouchTarget)
            .semantics(mergeDescendants = true) { role = Role.Button },
        onClick = onClick,
        shape = OracleTheme.shapes.small,
        color = OracleTheme.colors.surface,
        contentColor = OracleTheme.colors.textPrimary,
        border = androidx.compose.foundation.BorderStroke(
            OracleSizes.hairline,
            OracleTheme.colors.border,
        ),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = OracleTheme.spacing.md, vertical = OracleTheme.spacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(OracleTheme.spacing.xs)) {
                Text(text = name, style = OracleTypography.labelLarge)
                Text(text = subtitle, style = OracleTypography.bodyMedium, color = OracleTheme.colors.textSecondary)
            }
            Text(text = "›", style = OracleTypography.titleLarge, color = OracleTheme.colors.accent)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF070A08)
@Composable
private fun HomeScreenPreview() {
    OracleTheme { HomeScreen(onNavigate = {}) }
}
