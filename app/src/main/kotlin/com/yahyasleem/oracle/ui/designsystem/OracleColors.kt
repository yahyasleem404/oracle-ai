package com.yahyasleem.oracle.ui.designsystem

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Semantic color tokens for ORACLE's green-on-black interface (D-016).
 *
 * All text/background pairings are designed to meet WCAG AA (4.5:1) or better.
 * Values are plain Kotlin so token invariants can be verified by JVM unit tests.
 */
data class OracleColors(
    val canvas: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textDisabled: Color,
    val accent: Color,
    val accentMuted: Color,
    val accentContainer: Color,
    val onAccent: Color,
    val onAccentContainer: Color,
    val focus: Color,
    val error: Color,
    val errorContainer: Color,
    val onError: Color,
    val onErrorContainer: Color,
)

/** Single dark palette: no light theme or theme selector in Phase 1. */
val OracleDarkColors = OracleColors(
    canvas = Color(0xFF070A08),
    surface = Color(0xFF0E1410),
    surfaceVariant = Color(0xFF151D18),
    border = Color(0xFF25332A),
    textPrimary = Color(0xFFE6F2E9),
    textSecondary = Color(0xFF9BB5A2),
    textDisabled = Color(0xFF758B7C),
    accent = Color(0xFF6EE7A0),
    accentMuted = Color(0xFF4BA874),
    accentContainer = Color(0xFF12291B),
    onAccent = Color(0xFF061008),
    onAccentContainer = Color(0xFFB9F5CC),
    focus = Color(0xFFB8FFD0),
    error = Color(0xFFF2A2A2),
    errorContainer = Color(0xFF2B1414),
    onError = Color(0xFF1A0707),
    onErrorContainer = Color(0xFFF2A2A2),
)

/** Maps ORACLE tokens onto Material 3 roles without introducing default Material tinting. */
fun OracleColors.toMaterialColorScheme() = darkColorScheme(
    primary = accent,
    onPrimary = onAccent,
    primaryContainer = accentContainer,
    onPrimaryContainer = onAccentContainer,
    secondary = accentMuted,
    onSecondary = onAccent,
    secondaryContainer = surfaceVariant,
    onSecondaryContainer = textPrimary,
    tertiary = textSecondary,
    onTertiary = onAccent,
    tertiaryContainer = surfaceVariant,
    onTertiaryContainer = textPrimary,
    error = error,
    onError = onError,
    errorContainer = errorContainer,
    onErrorContainer = onErrorContainer,
    background = canvas,
    onBackground = textPrimary,
    surface = surface,
    onSurface = textPrimary,
    surfaceVariant = surfaceVariant,
    onSurfaceVariant = textSecondary,
    surfaceTint = Color.Transparent,
    outline = border,
    outlineVariant = border,
    scrim = Color.Black,
    inverseSurface = textPrimary,
    inverseOnSurface = canvas,
    inversePrimary = accentMuted,
)
