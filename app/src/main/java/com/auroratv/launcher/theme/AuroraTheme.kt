package com.auroratv.launcher.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auroratv.launcher.data.LauncherSettings
import com.auroratv.launcher.model.AnimationIntensity
import com.auroratv.launcher.model.ThemeMode

object AuroraPalette {
    val DeepSpace = Color(0xFF050816)
    val MidnightNavy = Color(0xFF0B1220)
    val SurfaceDark = Color(0xFF111827)
    val SurfaceElevated = Color(0xFF1B2336)

    val PrimaryPurple = Color(0xFF6D5DFC)
    val ElectricViolet = Color(0xFF8B5CF6)
    val Cyan = Color(0xFF38BDF8)
    val AccentPurple = Color(0xFFA855F7)

    val TextLight = Color(0xFFF8FAFC)
    val TextMutedLight = Color(0xFF94A3B8)

    val LightBg = Color(0xFFEAF0FA)
    val LightSurface = Color(0xFFF8FAFC)
    val TextDark = Color(0xFF0B1220)
    val TextMutedDark = Color(0xFF475569)

    val Success = Color(0xFF34D399)
    val Warning = Color(0xFFFBBF24)
    val Danger = Color(0xFFFB7185)
}

@Immutable
data class AuroraTokens(
    val isDark: Boolean,
    val background: Color,
    val secondaryBackground: Color,
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val glassBorder: Color,
    val glassHighlight: Color,
    val primary: Color,
    val secondary: Color,
    val glow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val cornerRadius: Dp,
    val glassAlpha: Float,
    val blurIntensity: Float,
    val backgroundDimming: Float,
    val animationIntensity: AnimationIntensity,
    val performanceMode: Boolean,
    val minecraftMode: Boolean
) {
    val effectiveAnimations: AnimationIntensity
        get() = if (performanceMode) AnimationIntensity.OFF else animationIntensity

    val effectiveBlur: Float
        get() = if (performanceMode) 0f else blurIntensity

    val focusScale: Float
        get() = when (effectiveAnimations) {
            AnimationIntensity.FULL -> 1.055f
            AnimationIntensity.SUBTLE -> 1.022f
            AnimationIntensity.OFF -> 1.0f
        }

    val focusAnimDurationMs: Int
        get() = when (effectiveAnimations) {
            AnimationIntensity.FULL -> 210
            AnimationIntensity.SUBTLE -> 130
            AnimationIntensity.OFF -> 0
        }
}

val LocalAuroraTokens = staticCompositionLocalOf {
    AuroraTokens(
        isDark = true,
        background = AuroraPalette.DeepSpace,
        secondaryBackground = AuroraPalette.MidnightNavy,
        glassFillTop = Color(0xFF151C2F).copy(alpha = 0.68f),
        glassFillBottom = Color(0xFF0B1220).copy(alpha = 0.56f),
        glassBorder = Color.White.copy(alpha = 0.16f),
        glassHighlight = Color.White.copy(alpha = 0.24f),
        primary = AuroraPalette.PrimaryPurple,
        secondary = AuroraPalette.Cyan,
        glow = AuroraPalette.AccentPurple,
        textPrimary = AuroraPalette.TextLight,
        textSecondary = AuroraPalette.TextMutedLight,
        cornerRadius = 18.dp,
        glassAlpha = 0.62f,
        blurIntensity = 0.35f,
        backgroundDimming = 0.34f,
        animationIntensity = AnimationIntensity.FULL,
        performanceMode = false,
        minecraftMode = false
    )
}

private val AuroraTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 46.sp,
        lineHeight = 50.sp,
        letterSpacing = (-1.0).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 19.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.8.sp
    )
)

@Composable
fun AuroraTheme(
    settings: LauncherSettings,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (settings.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.AUTO -> systemDark
    }

    val primary = Color(settings.accentPreset.primaryHex)
    val secondary = Color(settings.accentPreset.secondaryHex)
    val glow = Color(settings.accentPreset.glowHex)
    val glassAlpha = settings.glassTransparency.coerceIn(0.25f, 0.92f)

    val tokens = if (useDark) {
        AuroraTokens(
            isDark = true,
            background = AuroraPalette.DeepSpace,
            secondaryBackground = AuroraPalette.MidnightNavy,
            glassFillTop = Color(0xFF172038).copy(alpha = (glassAlpha + 0.08f).coerceAtMost(0.95f)),
            glassFillBottom = Color(0xFF0A1020).copy(alpha = (glassAlpha - 0.06f).coerceAtLeast(0.22f)),
            glassBorder = Color.White.copy(alpha = 0.16f),
            glassHighlight = Color.White.copy(alpha = 0.28f),
            primary = primary,
            secondary = secondary,
            glow = glow,
            textPrimary = AuroraPalette.TextLight,
            textSecondary = AuroraPalette.TextMutedLight,
            cornerRadius = settings.cornerRadiusDp.dp,
            glassAlpha = glassAlpha,
            blurIntensity = settings.blurIntensity,
            backgroundDimming = settings.backgroundDimming,
            animationIntensity = settings.animationIntensity,
            performanceMode = settings.performanceMode,
            minecraftMode = settings.minecraftMode
        )
    } else {
        AuroraTokens(
            isDark = false,
            background = AuroraPalette.LightBg,
            secondaryBackground = Color(0xFFDCE6F5),
            glassFillTop = Color.White.copy(alpha = (glassAlpha + 0.24f).coerceAtMost(0.96f)),
            glassFillBottom = Color(0xFFF3F6FC).copy(alpha = (glassAlpha + 0.16f).coerceAtMost(0.94f)),
            glassBorder = Color(0xFF0F172A).copy(alpha = 0.13f),
            glassHighlight = Color.White.copy(alpha = 0.90f),
            primary = primary,
            secondary = secondary,
            glow = glow,
            textPrimary = AuroraPalette.TextDark,
            textSecondary = AuroraPalette.TextMutedDark,
            cornerRadius = settings.cornerRadiusDp.dp,
            glassAlpha = glassAlpha,
            blurIntensity = settings.blurIntensity,
            backgroundDimming = settings.backgroundDimming * 0.42f,
            animationIntensity = settings.animationIntensity,
            performanceMode = settings.performanceMode,
            minecraftMode = settings.minecraftMode
        )
    }

    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = primary,
            secondary = secondary,
            tertiary = glow,
            background = AuroraPalette.DeepSpace,
            surface = AuroraPalette.SurfaceDark,
            onPrimary = AuroraPalette.TextLight,
            onSecondary = AuroraPalette.DeepSpace,
            onBackground = AuroraPalette.TextLight,
            onSurface = AuroraPalette.TextLight
        )
    } else {
        lightColorScheme(
            primary = primary,
            secondary = secondary,
            tertiary = glow,
            background = AuroraPalette.LightBg,
            surface = AuroraPalette.LightSurface,
            onPrimary = Color.White,
            onSecondary = AuroraPalette.TextDark,
            onBackground = AuroraPalette.TextDark,
            onSurface = AuroraPalette.TextDark
        )
    }

    CompositionLocalProvider(LocalAuroraTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AuroraTypography,
            content = content
        )
    }
}
