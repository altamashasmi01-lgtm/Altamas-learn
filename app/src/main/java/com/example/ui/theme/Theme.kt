package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class AppThemeMode(val storageKey: String, val labelHi: String, val labelEn: String) {
    AURORA_DARK("aurora_dark", "औरोरा डार्क", "Aurora Dark"),
    WARM_PAPER("warm_paper", "वॉर्म पेपर", "Warm Paper"),
    OCEAN_SLATE("ocean_slate", "ओशन स्लेट", "Ocean Slate");

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.storageKey == key } ?: AURORA_DARK
    }
}

@Immutable
data class AdhyayanVisualTokens(
    val mode: AppThemeMode,
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val glassCard: Color,
    val glassCardStrong: Color,
    val glassBorder: Color,
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val warmGlow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val correct: Color,
    val wrong: Color,
)

private val AuroraTokens = AdhyayanVisualTokens(
    mode = AppThemeMode.AURORA_DARK,
    isDark = true,
    background = AuroraBg,
    surface = AuroraSurface,
    glassCard = AuroraGlassCard,
    glassCardStrong = AuroraGlassCardStrong,
    glassBorder = AuroraBorder,
    primaryGlow = AuroraTeal,
    secondaryGlow = AuroraViolet,
    warmGlow = AuroraGold,
    textPrimary = AuroraTextPrimary,
    textSecondary = AuroraTextSecondary,
    correct = AuroraCorrect,
    wrong = AuroraWrong,
)

private val PaperTokens = AdhyayanVisualTokens(
    mode = AppThemeMode.WARM_PAPER,
    isDark = false,
    background = PaperBg,
    surface = PaperSurface,
    glassCard = PaperCard,
    glassCardStrong = PaperCardStrong,
    glassBorder = PaperBorder,
    primaryGlow = PaperTeal,
    secondaryGlow = PaperViolet,
    warmGlow = PaperGold,
    textPrimary = PaperTextPrimary,
    textSecondary = PaperTextSecondary,
    correct = PaperCorrect,
    wrong = PaperWrong,
)

private val OceanTokens = AdhyayanVisualTokens(
    mode = AppThemeMode.OCEAN_SLATE,
    isDark = true,
    background = OceanBg,
    surface = OceanSurface,
    glassCard = OceanCard,
    glassCardStrong = OceanCardStrong,
    glassBorder = OceanBorder,
    primaryGlow = OceanTeal,
    secondaryGlow = OceanViolet,
    warmGlow = OceanGold,
    textPrimary = OceanTextPrimary,
    textSecondary = OceanTextSecondary,
    correct = OceanCorrect,
    wrong = OceanWrong,
)

val LocalAdhyayanTokens = staticCompositionLocalOf { AuroraTokens }

private fun tokensFor(mode: AppThemeMode): AdhyayanVisualTokens = when (mode) {
    AppThemeMode.AURORA_DARK -> AuroraTokens
    AppThemeMode.WARM_PAPER -> PaperTokens
    AppThemeMode.OCEAN_SLATE -> OceanTokens
}

private fun colorSchemeFor(tokens: AdhyayanVisualTokens): ColorScheme {
    return if (tokens.isDark) {
        darkColorScheme(
            primary = tokens.primaryGlow,
            onPrimary = Color(0xFF04201C),
            secondary = tokens.secondaryGlow,
            onSecondary = Color.White,
            tertiary = tokens.warmGlow,
            onTertiary = Color(0xFF231502),
            background = tokens.background,
            onBackground = tokens.textPrimary,
            surface = tokens.surface,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.glassCard,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.glassBorder,
            error = tokens.wrong,
            onError = Color.White,
        )
    } else {
        lightColorScheme(
            primary = tokens.primaryGlow,
            onPrimary = Color.White,
            secondary = tokens.secondaryGlow,
            onSecondary = Color.White,
            tertiary = tokens.warmGlow,
            onTertiary = Color.White,
            background = tokens.background,
            onBackground = tokens.textPrimary,
            surface = tokens.surface,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.glassCard,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.glassBorder,
            error = tokens.wrong,
            onError = Color.White,
        )
    }
}

@Composable
fun AdhyayanTheme(
    themeMode: AppThemeMode = AppThemeMode.AURORA_DARK,
    isHindi: Boolean = true,
    content: @Composable () -> Unit,
) {
    val tokens = tokensFor(themeMode)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !tokens.isDark
                controller.isAppearanceLightNavigationBars = !tokens.isDark
            }
        }
    }

    CompositionLocalProvider(LocalAdhyayanTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorSchemeFor(tokens),
            typography = appTypographyFor(isHindi),
            content = content,
        )
    }
}
