package com.yahyasleem.oracle.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.yahyasleem.oracle.R
import com.yahyasleem.oracle.ui.designsystem.OracleDisclosure
import com.yahyasleem.oracle.ui.designsystem.OracleSizes
import com.yahyasleem.oracle.ui.designsystem.OracleStatusTag
import com.yahyasleem.oracle.ui.designsystem.OracleTheme
import com.yahyasleem.oracle.ui.designsystem.OracleTypography

/**
 * Minimal, truthful placeholder for a top-level destination.
 *
 * P1-IMPL-04 establishes navigation only; the full screen designs belong to
 * P1-IMPL-05. Each placeholder names its destination and states what is not
 * available yet, without implying that a later capability is active.
 */
@Composable
fun DestinationPlaceholder(
    destination: OracleDestination,
    modifier: Modifier = Modifier,
) {
    val colors = OracleTheme.colors
    val spacing = OracleTheme.spacing
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .padding(horizontal = spacing.xl, vertical = spacing.xl),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(
                            width = OracleSizes.brandRuleWidth,
                            height = OracleSizes.brandRuleHeight,
                        )
                        .background(colors.accent),
                )
                Text(
                    text = stringResource(R.string.placeholder_brand),
                    style = OracleTypography.monoStatus,
                    color = colors.accent,
                )
            }
            Spacer(modifier = Modifier.height(spacing.xl))
            Text(
                text = stringResource(destination.labelRes),
                style = OracleTypography.headlineSmall,
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            OracleStatusTag(text = stringResource(destination.statusRes))
            Spacer(modifier = Modifier.height(spacing.md))
            Text(
                text = stringResource(destination.messageRes),
                style = OracleTypography.bodyLarge,
                color = colors.textSecondary,
            )
            if (destination == OracleDestination.HOME) {
                Spacer(modifier = Modifier.height(spacing.lg))
                HomeTechnicalDetails()
            }
        }
        Column {
            HorizontalDivider(thickness = OracleSizes.hairline, color = colors.border)
            Spacer(modifier = Modifier.height(spacing.sm))
            Text(
                text = stringResource(R.string.placeholder_footer),
                style = OracleTypography.monoStatus,
                color = colors.textDisabled,
            )
        }
    }
}

@Composable
private fun HomeTechnicalDetails() {
    var expanded by rememberSaveable { mutableStateOf(false) }
    OracleDisclosure(
        title = stringResource(R.string.details_title),
        expanded = expanded,
        onToggle = { expanded = !expanded },
    ) {
        Text(
            text = stringResource(R.string.details_identity),
            style = OracleTypography.monoStatus,
            color = OracleTheme.colors.textSecondary,
        )
    }
}

private val OracleDestination.statusRes: Int
    get() = when (this) {
        OracleDestination.HOME -> R.string.placeholder_home_status
        OracleDestination.CORE -> R.string.placeholder_core_status
        OracleDestination.TERMINAL -> R.string.placeholder_terminal_status
        OracleDestination.SYSTEMS -> R.string.placeholder_systems_status
    }

private val OracleDestination.messageRes: Int
    get() = when (this) {
        OracleDestination.HOME -> R.string.placeholder_home_message
        OracleDestination.CORE -> R.string.placeholder_core_message
        OracleDestination.TERMINAL -> R.string.placeholder_terminal_message
        OracleDestination.SYSTEMS -> R.string.placeholder_systems_message
    }

@Preview(name = "Home placeholder", showBackground = true, backgroundColor = 0xFF070A08)
@Composable
private fun HomePlaceholderPreview() {
    OracleTheme {
        DestinationPlaceholder(destination = OracleDestination.HOME)
    }
}

@Preview(name = "Core placeholder", showBackground = true, backgroundColor = 0xFF070A08)
@Composable
private fun CorePlaceholderPreview() {
    OracleTheme {
        DestinationPlaceholder(destination = OracleDestination.CORE)
    }
}
