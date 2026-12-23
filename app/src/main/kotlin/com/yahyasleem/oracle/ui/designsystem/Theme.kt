package com.yahyasleem.oracle.ui.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/** Dark-only ORACLE palette; no light theme or selector in Phase 1 (D-016). */
val LocalOracleColors = staticCompositionLocalOf { OracleDarkColors }

/** Applies ORACLE's green-on-black tokens to Material 3 and exposes semantic roles. */
@Composable
fun OracleTheme(content: @Composable () -> Unit) {
    val colors = LocalOracleColors.current
    MaterialTheme(
        colorScheme = colors.toMaterialColorScheme(),
        typography = OracleTypography.material,
        content = content,
    )
}

object OracleTheme {
    val colors: OracleColors
        @Composable get() = LocalOracleColors.current

    val typography: OracleTypography get() = OracleTypography
    val spacing: OracleSpacing get() = OracleSpacing
    val shapes: OracleShapes get() = OracleShapes
    val sizes: OracleSizes get() = OracleSizes
}
