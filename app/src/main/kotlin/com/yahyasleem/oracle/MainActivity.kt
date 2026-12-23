package com.yahyasleem.oracle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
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
import com.yahyasleem.oracle.ui.designsystem.OracleColors
import com.yahyasleem.oracle.ui.designsystem.OracleDarkColors
import com.yahyasleem.oracle.ui.designsystem.OracleDisclosure
import com.yahyasleem.oracle.ui.designsystem.OracleSizes
import com.yahyasleem.oracle.ui.designsystem.OracleSpacing
import com.yahyasleem.oracle.ui.designsystem.OracleStatusTag
import com.yahyasleem.oracle.ui.designsystem.OracleTheme
import com.yahyasleem.oracle.ui.designsystem.OracleTypography

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OracleTheme {
                FoundationScreen(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                )
            }
        }
    }
}

@Composable
fun FoundationScreen(modifier: Modifier = Modifier) {
    var detailsExpanded by rememberSaveable { mutableStateOf(false) }
    FoundationContent(
        detailsExpanded = detailsExpanded,
        onToggleDetails = { detailsExpanded = !detailsExpanded },
        modifier = modifier,
    )
}

@Composable
private fun FoundationContent(
    detailsExpanded: Boolean,
    onToggleDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OracleTheme.colors
    val spacing = OracleTheme.spacing
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .padding(horizontal = spacing.xl, vertical = spacing.xxl),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            BrandMark(colors = colors, spacing = spacing)
            Spacer(modifier = Modifier.height(spacing.xl))
            Text(
                text = stringResource(R.string.foundation_title),
                style = OracleTypography.displaySmall,
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            OracleStatusTag(text = stringResource(R.string.foundation_status))
            Spacer(modifier = Modifier.height(spacing.md))
            Text(
                text = stringResource(R.string.foundation_message),
                style = OracleTypography.bodyLarge,
                color = colors.textSecondary,
            )
        }
        Column {
            HorizontalDivider(thickness = OracleSizes.hairline, color = colors.border)
            Spacer(modifier = Modifier.height(spacing.md))
            OracleDisclosure(
                title = stringResource(R.string.foundation_details_title),
                expanded = detailsExpanded,
                onToggle = onToggleDetails,
            ) {
                Text(
                    text = stringResource(R.string.foundation_identity),
                    style = OracleTypography.monoStatus,
                    color = colors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun BrandMark(colors: OracleColors, spacing: OracleSpacing) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(width = OracleSizes.brandRuleWidth, height = OracleSizes.brandRuleHeight)
                .background(colors.accent),
        )
        Text(
            text = stringResource(R.string.foundation_brand),
            style = OracleTypography.monoStatus,
            color = colors.accent,
        )
    }
}

@Preview(name = "Foundation - details collapsed", showBackground = true, backgroundColor = 0xFF070A08)
@Composable
private fun FoundationScreenPreview() {
    OracleTheme {
        FoundationContent(
            detailsExpanded = false,
            onToggleDetails = {},
            modifier = Modifier.background(OracleDarkColors.canvas),
        )
    }
}

@Preview(name = "Foundation - details expanded", showBackground = true, backgroundColor = 0xFF070A08)
@Composable
private fun FoundationScreenExpandedPreview() {
    OracleTheme {
        FoundationContent(
            detailsExpanded = true,
            onToggleDetails = {},
            modifier = Modifier.background(OracleDarkColors.canvas),
        )
    }
}
