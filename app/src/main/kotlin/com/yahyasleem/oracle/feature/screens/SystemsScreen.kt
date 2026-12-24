package com.yahyasleem.oracle.feature.screens

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.yahyasleem.oracle.R
import com.yahyasleem.oracle.ui.designsystem.OracleDisclosure
import com.yahyasleem.oracle.ui.designsystem.OracleTheme
import com.yahyasleem.oracle.ui.designsystem.OracleTypography

internal fun toggleSystemsDisclosure(expanded: Boolean): Boolean = !expanded

@Composable
fun SystemsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val appVersion = remember(context.packageName) {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "unknown"
    }
    val spacing = OracleTheme.spacing
    var deviceExpanded by rememberSaveable { mutableStateOf(false) }
    var intelligenceExpanded by rememberSaveable { mutableStateOf(false) }
    var integrationsExpanded by rememberSaveable { mutableStateOf(false) }
    var appearanceExpanded by rememberSaveable { mutableStateOf(false) }
    var aboutExpanded by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.xl, vertical = spacing.xl),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        ScreenHeader(title = stringResource(R.string.nav_systems), status = stringResource(R.string.systems_status))

        ScreenCard(title = stringResource(R.string.systems_overview_title)) {
            RegisterLine("Provider", "Not connected")
            RegisterLine("Appearance", "D-016 green on black")
        }

        OracleDisclosure(
            title = stringResource(R.string.systems_device_title),
            expanded = deviceExpanded,
            onToggle = { deviceExpanded = toggleSystemsDisclosure(deviceExpanded) },
        ) {
            RegisterLine("App", "ORACLE")
            RegisterLine("Version", appVersion)
            RegisterLine("Package", context.packageName)
            RegisterLine("Android", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            RegisterLine("Device", "${Build.MANUFACTURER} ${Build.MODEL}".trim())
        }

        OracleDisclosure(
            title = stringResource(R.string.systems_intelligence_title),
            expanded = intelligenceExpanded,
            onToggle = { intelligenceExpanded = toggleSystemsDisclosure(intelligenceExpanded) },
        ) {
            RegisterLine("Provider", "Not connected")
            RegisterLine("Model", "Not configured")
            RegisterLine("Memory", "Unavailable in this phase")
            RegisterLine("Skills", "Unavailable in this phase")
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
private fun RegisterLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(OracleTheme.spacing.xs)) {
        Text(text = label, style = OracleTypography.labelMedium, color = OracleTheme.colors.textSecondary)
        Text(text = value, style = OracleTypography.bodyMedium, color = OracleTheme.colors.textPrimary)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF070A08)
@Composable
private fun SystemsScreenPreview() {
    OracleTheme { SystemsScreen() }
}
