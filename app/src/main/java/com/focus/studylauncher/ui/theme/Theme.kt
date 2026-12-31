package com.focus.studylauncher.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

@Immutable
data class FocusPalette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val bgAmbientGlow: Color,
    val cardFill: Color,
    val cardFillElevated: Color,
    val cardBorder: Color,
    val pillFill: Color,
    val pillBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val divider: Color,
    val danger: Color,
    val handlePill: Color,
    val iconScrim: Color
)

private val LightFocusPalette = FocusPalette(
    isDark = false,
    bgTop = Color(0xFFF6F8FB),
    bgMid = Color(0xFFEDF2F8),
    bgBottom = Color(0xFFE4ECF3),
    bgAmbientGlow = Color(0xFFD8E4F0),
    cardFill = Color.White.copy(alpha = 0.64f),
    cardFillElevated = Color.White.copy(alpha = 0.80f),
    cardBorder = Color.White.copy(alpha = 0.82f),
    pillFill = Color.White.copy(alpha = 0.56f),
    pillBorder = Color(0xFFCBD6E2).copy(alpha = 0.65f),
    textPrimary = Color(0xFF141B26),
    textSecondary = Color(0xFF526072),
    textTertiary = Color(0xFF7A889B),
    accent = Color(0xFF23384F),
    accentSoft = Color(0xFF23384F).copy(alpha = 0.10f),
    onAccent = Color(0xFFF7FAFC),
    divider = Color(0xFF141B26).copy(alpha = 0.08f),
    danger = Color(0xFFB33A3A),
    handlePill = Color(0xFF141B26).copy(alpha = 0.22f),
    iconScrim = Color(0xFFEDF2F7)
)

private val AmoledFocusPalette = FocusPalette(
    isDark = true,
    bgTop = Color(0xFF000000),
    bgMid = Color(0xFF000000),
    bgBottom = Color(0xFF000000),
    bgAmbientGlow = Color(0xFF000000),
    cardFill = Color(0xFF0A0A0A),
    cardFillElevated = Color(0xFF121212),
    cardBorder = Color.White.copy(alpha = 0.14f),
    pillFill = Color(0xFF0D0D0D),
    pillBorder = Color.White.copy(alpha = 0.16f),
    textPrimary = Color(0xFFF5F5F7),
    textSecondary = Color(0xFFA1A1AA),
    textTertiary = Color(0xFF71717A),
    accent = Color(0xFFF4F4F5),
    accentSoft = Color.White.copy(alpha = 0.12f),
    onAccent = Color(0xFF000000),
    divider = Color.White.copy(alpha = 0.10f),
    danger = Color(0xFFEF6B6B),
    handlePill = Color.White.copy(alpha = 0.24f),
    iconScrim = Color(0xFF18181B)
)

val LocalFocusPalette = staticCompositionLocalOf { LightFocusPalette }

private val FocusTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 68.sp,
        lineHeight = 72.sp,
        letterSpacing = (-2.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 44.sp,
        lineHeight = 48.sp,
        letterSpacing = (-1.2).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp
    )
)

private val FocusShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FocusOSTheme(
    amoledDarkMode: Boolean,
    content: @Composable () -> Unit
) {
    val palette = if (amoledDarkMode) AmoledFocusPalette else LightFocusPalette

    val colorScheme = if (amoledDarkMode) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            background = palette.bgTop,
            onBackground = palette.textPrimary,
            surface = palette.cardFill,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.cardFillElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.cardBorder,
            error = palette.danger
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            background = palette.bgTop,
            onBackground = palette.textPrimary,
            surface = palette.cardFill,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.cardFillElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.cardBorder,
            error = palette.danger
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !amoledDarkMode
            insetsController.isAppearanceLightNavigationBars = !amoledDarkMode
        }
    }

    CompositionLocalProvider(LocalFocusPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FocusTypography,
            shapes = FocusShapes,
            content = content
        )
    }
}
