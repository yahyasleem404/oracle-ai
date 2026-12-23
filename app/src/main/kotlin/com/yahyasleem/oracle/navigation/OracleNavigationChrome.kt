package com.yahyasleem.oracle.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.yahyasleem.oracle.R
import com.yahyasleem.oracle.ui.designsystem.OracleSizes
import com.yahyasleem.oracle.ui.designsystem.OracleSpacing
import com.yahyasleem.oracle.ui.designsystem.OracleTheme
import com.yahyasleem.oracle.ui.designsystem.OracleTypography

/**
 * Labelled bottom navigation for compact phone widths.
 *
 * Window insets are handled once by the app shell, so the bar itself consumes
 * none. Selection is exposed semantically by Material's selectable tab
 * semantics; the monogram is decorative and hidden from assistive technology.
 */
@Composable
fun OracleBottomNavigation(
    selected: OracleDestination,
    onDestinationSelected: (OracleDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OracleTheme.colors
    Column(modifier = modifier) {
        HorizontalDivider(thickness = OracleSizes.hairline, color = colors.border)
        NavigationBar(
            containerColor = colors.canvas,
            contentColor = colors.textPrimary,
            windowInsets = WindowInsets(0, 0, 0, 0),
        ) {
            OracleDestination.entries.forEach { destination ->
                NavigationBarItem(
                    selected = destination == selected,
                    onClick = { onDestinationSelected(destination) },
                    icon = { DestinationMonogram(destination) },
                    label = { Text(text = stringResource(destination.labelRes)) },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.accent,
                        selectedTextColor = colors.accent,
                        indicatorColor = colors.accentContainer,
                        unselectedIconColor = colors.textSecondary,
                        unselectedTextColor = colors.textSecondary,
                        disabledIconColor = colors.textDisabled,
                        disabledTextColor = colors.textDisabled,
                    ),
                )
            }
        }
    }
}

/** Navigation rail for wider windows (D-012); same destinations and source of truth. */
@Composable
fun OracleNavigationRail(
    selected: OracleDestination,
    onDestinationSelected: (OracleDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OracleTheme.colors
    Row(modifier = modifier.fillMaxHeight()) {
        NavigationRail(
            containerColor = colors.canvas,
            contentColor = colors.textPrimary,
            windowInsets = WindowInsets(0, 0, 0, 0),
            header = { RailHeader() },
        ) {
            OracleDestination.entries.forEach { destination ->
                NavigationRailItem(
                    selected = destination == selected,
                    onClick = { onDestinationSelected(destination) },
                    icon = { DestinationMonogram(destination) },
                    label = { Text(text = stringResource(destination.labelRes)) },
                    alwaysShowLabel = true,
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = colors.accent,
                        selectedTextColor = colors.accent,
                        indicatorColor = colors.accentContainer,
                        unselectedIconColor = colors.textSecondary,
                        unselectedTextColor = colors.textSecondary,
                        disabledIconColor = colors.textDisabled,
                        disabledTextColor = colors.textDisabled,
                    ),
                )
            }
        }
        Box(
            modifier = Modifier
                .width(OracleSizes.hairline)
                .fillMaxHeight()
                .background(colors.border),
        )
    }
}

@Composable
private fun RailHeader() {
    val colors = OracleTheme.colors
    Column(
        modifier = Modifier.padding(vertical = OracleSpacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(OracleSpacing.sm),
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
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Decorative monogram: the visible label carries the destination name, so the
 * glyph is cleared from the semantics tree to avoid duplicate announcements.
 */
@Composable
private fun DestinationMonogram(destination: OracleDestination) {
    val glyph = when (destination) {
        OracleDestination.HOME -> "H"
        OracleDestination.CORE -> "C"
        OracleDestination.TERMINAL -> "T"
        OracleDestination.SYSTEMS -> "S"
    }
    Text(
        text = glyph,
        modifier = Modifier.clearAndSetSemantics {},
        style = OracleTypography.monoStatus,
    )
}

@Preview(name = "Bottom navigation", showBackground = true, backgroundColor = 0xFF070A08)
@Composable
private fun BottomNavigationPreview() {
    OracleTheme {
        OracleBottomNavigation(
            selected = OracleDestination.HOME,
            onDestinationSelected = {},
        )
    }
}

@Preview(name = "Navigation rail", showBackground = true, backgroundColor = 0xFF070A08, widthDp = 96, heightDp = 480)
@Composable
private fun NavigationRailPreview() {
    OracleTheme {
        OracleNavigationRail(
            selected = OracleDestination.CORE,
            onDestinationSelected = {},
        )
    }
}
