package com.yahyasleem.oracle.feature.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.yahyasleem.oracle.ui.designsystem.OracleShapes
import com.yahyasleem.oracle.ui.designsystem.OracleSizes
import com.yahyasleem.oracle.ui.designsystem.OracleStatusTag
import com.yahyasleem.oracle.ui.designsystem.OracleTheme
import com.yahyasleem.oracle.ui.designsystem.OracleTypography

@Composable
fun ScreenHeader(
    title: String,
    status: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(OracleTheme.spacing.sm),
    ) {
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            style = OracleTypography.headlineSmall,
            color = OracleTheme.colors.textPrimary,
        )
        OracleStatusTag(text = status)
    }
}

@Composable
fun ScreenCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    androidx.compose.material3.Surface(
        modifier = modifier.fillMaxWidth(),
        shape = OracleShapes.medium,
        color = OracleTheme.colors.surface,
        contentColor = OracleTheme.colors.textPrimary,
        border = BorderStroke(OracleSizes.hairline, OracleTheme.colors.border),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(OracleTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(OracleTheme.spacing.sm),
        ) {
            Text(
                text = title,
                style = OracleTypography.titleMedium,
                color = OracleTheme.colors.textPrimary,
            )
            content()
        }
    }
}
