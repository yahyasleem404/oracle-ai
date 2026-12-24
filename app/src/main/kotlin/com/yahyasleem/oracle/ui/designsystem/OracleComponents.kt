package com.yahyasleem.oracle.ui.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.yahyasleem.oracle.R

/** Flat, near-black container with a subtle hairline border; no shadow or tint. */
@Composable
fun OracleSurface(
    modifier: Modifier = Modifier,
    color: Color = OracleTheme.colors.surface,
    borderColor: Color = OracleTheme.colors.border,
    shape: Shape = OracleShapes.medium,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        color = color,
        contentColor = OracleTheme.colors.textPrimary,
        shape = shape,
        border = BorderStroke(OracleSizes.hairline, borderColor),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        content = content,
    )
}

/** Compact monospaced status tag. The text carries the meaning; color is not the only cue. */
@Composable
fun OracleStatusTag(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = OracleShapes.small,
        color = OracleTheme.colors.accentContainer,
        contentColor = OracleTheme.colors.onAccentContainer,
        border = BorderStroke(OracleSizes.hairline, OracleTheme.colors.accentMuted),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = OracleSpacing.sm,
                vertical = OracleSpacing.xs,
            ),
            style = OracleTypography.monoStatus,
        )
    }
}

/**
 * Progressive-disclosure primitive: primary label is always visible, secondary
 * details are hidden until the operator explicitly expands the row.
 *
 * Uses a >= 48.dp touch target, accessible heading/role/state semantics, and a
 * visible border change for the selected/expanded state.
 */
@Composable
fun OracleDisclosure(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = OracleTheme.colors
    val stateDescription = stringResource(
        if (expanded) R.string.disclosure_expanded else R.string.disclosure_collapsed,
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = OracleSizes.minTouchTarget)
                .semantics(mergeDescendants = true) {
                    heading()
                    contentDescription = title
                    this.stateDescription = stateDescription
                },
            onClick = onToggle,
            shape = OracleShapes.small,
            color = colors.surface,
            contentColor = colors.textPrimary,
            border = BorderStroke(
                OracleSizes.hairline,
                if (expanded) colors.accentMuted else colors.border,
            ),
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = OracleSpacing.md, vertical = OracleSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = title, style = OracleTypography.labelLarge)
                Text(
                    text = if (expanded) "−" else "+",
                    style = OracleTypography.monoStatus,
                    color = colors.accent,
                    modifier = Modifier.clearAndSetSemantics {},
                )
            }
        }
        if (expanded) {
            OracleSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = OracleSpacing.xs),
                borderColor = colors.border,
            ) {
                Column(modifier = Modifier.padding(OracleSpacing.md)) {
                    content()
                }
            }
        }
    }
}
