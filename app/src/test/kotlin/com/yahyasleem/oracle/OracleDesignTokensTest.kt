package com.yahyasleem.oracle

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yahyasleem.oracle.ui.designsystem.OracleDarkColors
import com.yahyasleem.oracle.ui.designsystem.OracleShapes
import com.yahyasleem.oracle.ui.designsystem.OracleSizes
import com.yahyasleem.oracle.ui.designsystem.OracleSpacing
import com.yahyasleem.oracle.ui.designsystem.OracleTypography
import com.yahyasleem.oracle.ui.designsystem.toMaterialColorScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class OracleDesignTokensTest {

    @Test
    fun foregroundTokens_meetWcagAaOnEveryDarkSurface() {
        val backgrounds = listOf(
            "canvas" to OracleDarkColors.canvas,
            "surface" to OracleDarkColors.surface,
            "surfaceVariant" to OracleDarkColors.surfaceVariant,
        )
        val foregrounds = listOf(
            "textPrimary" to OracleDarkColors.textPrimary,
            "textSecondary" to OracleDarkColors.textSecondary,
            "textDisabled" to OracleDarkColors.textDisabled,
            "accent" to OracleDarkColors.accent,
            "focus" to OracleDarkColors.focus,
            "error" to OracleDarkColors.error,
        )
        for ((fgName, fg) in foregrounds) {
            for ((bgName, bg) in backgrounds) {
                val ratio = contrastRatio(fg, bg)
                assertTrue(
                    "$fgName on $bgName must meet WCAG AA 4.5:1, was ${"%.2f".format(ratio)}",
                    ratio >= 4.5,
                )
            }
        }
    }

    @Test
    fun componentStatePairs_meetAccessibleContrast() {
        val pairs = listOf(
            "onAccent on accent" to (OracleDarkColors.onAccent to OracleDarkColors.accent),
            "onAccentContainer on accentContainer" to (OracleDarkColors.onAccentContainer to OracleDarkColors.accentContainer),
            "onError on error" to (OracleDarkColors.onError to OracleDarkColors.error),
            "onErrorContainer on errorContainer" to (OracleDarkColors.onErrorContainer to OracleDarkColors.errorContainer),
        )
        for ((name, pair) in pairs) {
            val ratio = contrastRatio(pair.first, pair.second)
            assertTrue(
                "$name must meet 4.5:1, was ${"%.2f".format(ratio)}",
                ratio >= 4.5,
            )
        }
    }

    @Test
    fun surfaces_areNearBlackAndAccentIsRestrainedPhosphorGreen() {
        for ((name, surface) in listOf(
            "canvas" to OracleDarkColors.canvas,
            "surface" to OracleDarkColors.surface,
            "surfaceVariant" to OracleDarkColors.surfaceVariant,
        )) {
            assertTrue("$name must be near-black", relativeLuminance(surface) < 0.02)
        }
        val accent = OracleDarkColors.accent
        assertTrue("accent must be green-dominant", accent.green > accent.red && accent.green > accent.blue)
        val accentLuminance = relativeLuminance(accent)
        assertTrue("accent should be legible phosphor, not dim", accentLuminance > 0.35)
        assertTrue("accent should be restrained, not glowing white", accentLuminance < 0.75)
        assertTrue("border must stay subtle", relativeLuminance(OracleDarkColors.border) < 0.05)
    }

    @Test
    fun materialColorScheme_mapsOracleTokensWithoutDefaultTint() {
        val scheme = OracleDarkColors.toMaterialColorScheme()
        assertEquals(OracleDarkColors.canvas, scheme.background)
        assertEquals(OracleDarkColors.surface, scheme.surface)
        assertEquals(OracleDarkColors.surfaceVariant, scheme.surfaceVariant)
        assertEquals(OracleDarkColors.textPrimary, scheme.onBackground)
        assertEquals(OracleDarkColors.textPrimary, scheme.onSurface)
        assertEquals(OracleDarkColors.accent, scheme.primary)
        assertEquals(OracleDarkColors.accentMuted, scheme.secondary)
        assertEquals(OracleDarkColors.border, scheme.outline)
        assertEquals(Color.Transparent, scheme.surfaceTint)
    }

    @Test
    fun typography_isReadableScalableAndMonospaceIsSelective() {
        val uiStyles = listOf(
            "displaySmall" to OracleTypography.displaySmall,
            "headlineSmall" to OracleTypography.headlineSmall,
            "titleLarge" to OracleTypography.titleLarge,
            "titleMedium" to OracleTypography.titleMedium,
            "bodyLarge" to OracleTypography.bodyLarge,
            "bodyMedium" to OracleTypography.bodyMedium,
            "labelLarge" to OracleTypography.labelLarge,
            "labelMedium" to OracleTypography.labelMedium,
        )
        for ((name, style) in uiStyles) {
            assertEquals("$name uses readable sans-serif", FontFamily.SansSerif, style.fontFamily)
            assertScalableLineHeight(name, style)
        }
        assertEquals(FontFamily.Monospace, OracleTypography.monoStatus.fontFamily)
        assertScalableLineHeight("monoStatus", OracleTypography.monoStatus)

        assertTrue("body text must be at least 16.sp", OracleTypography.bodyLarge.fontSize >= 16.sp)
        assertTrue("smallest label must be at least 12.sp", OracleTypography.monoStatus.fontSize >= 12.sp)
        assertEquals(OracleTypography.displaySmall, OracleTypography.material.displaySmall)
        assertEquals(OracleTypography.bodyLarge, OracleTypography.material.bodyLarge)
        assertEquals(OracleTypography.labelLarge, OracleTypography.material.labelLarge)
    }

    @Test
    fun spacing_shapesAndTouchTargets_followConsistentGrid() {
        val steps = listOf(
            OracleSpacing.xs,
            OracleSpacing.sm,
            OracleSpacing.md,
            OracleSpacing.lg,
            OracleSpacing.xl,
            OracleSpacing.xxl,
        )
        for (value in steps) {
            assertEquals("spacing must stay on 4.dp grid", 0f, (value.value % 4f))
        }
        for (i in 1 until steps.size) {
            assertTrue("spacing must increase monotonically", steps[i] > steps[i - 1])
        }
        assertEquals(1.dp, OracleSizes.hairline)
        assertTrue("touch targets must be >= 48.dp", OracleSizes.minTouchTarget >= 48.dp)
        assertTrue("small corner radius must stay subtle", OracleShapes.smallRadius <= 8.dp)
        assertTrue("medium corner radius must stay subtle", OracleShapes.mediumRadius <= 12.dp)
        assertTrue("small shape is rounded", OracleShapes.small is androidx.compose.foundation.shape.RoundedCornerShape)
        assertTrue("medium shape is rounded", OracleShapes.medium is androidx.compose.foundation.shape.RoundedCornerShape)
    }

    private fun assertScalableLineHeight(name: String, style: TextStyle) {
        assertEquals("$name font size must use sp", TextUnitType.Sp, style.fontSize.type)
        assertEquals("$name line height must use sp for font scaling", TextUnitType.Sp, style.lineHeight.type)
        assertTrue("$name lineHeight must be >= fontSize", style.lineHeight >= style.fontSize)
    }

    private fun relativeLuminance(color: Color): Double {
        fun channel(value: Float): Double {
            val v = value.toDouble()
            return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)
    }

    private fun contrastRatio(foreground: Color, background: Color): Double {
        val a = relativeLuminance(foreground)
        val b = relativeLuminance(background)
        val (lighter, darker) = if (a > b) a to b else b to a
        return (lighter + 0.05) / (darker + 0.05)
    }
}
