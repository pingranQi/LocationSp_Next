package com.vincenthzr.locationspoofer.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Miuix (HyperOS 3/4) × MD3 × COUI 混合调色板
// 深色：OLED 纯黑画布 + 细腻石墨层级，克制且通透
val DarkBg = Color(0xFF000000)
val SurfaceDark = Color(0xFF141518)
val SurfaceCardDark = Color(0xFF18191C)
val SurfaceVariantDark = Color(0xFF23252A)
val DividerColorDark = Color(0x14FFFFFF)
val TextPrimaryDark = Color(0xFFF2F3F5)
val TextSecondaryDark = Color(0xFF8E9299)

// 浅色：中性冷灰画布 + 纯白浮层卡片，靠明度差而非重边框区分层级
val LightBg = Color(0xFFF3F4F6)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceCardLight = Color(0xFFFFFFFF)
val SurfaceCardCustomLight = Color(0xFFECEDF0)
val SurfaceVariantLight = Color(0xFFE9EBEF)
val DividerColorLight = Color(0x0F000000)
val TextPrimaryLight = Color(0xFF191B1F)
val TextSecondaryLight = Color(0xFF6B7078)

// 克制的品牌与语义色
val AccentBlue = Color(0xFF0066FF)
val AccentBlueDark = Color(0xFF3B82FF)
val AccentBlueContainerLight = Color(0xFFE8F0FF)
val AccentBlueContainerDark = Color(0xFF132645)
val AccentGreen = Color(0xFF00A870)
val AccentOrange = Color(0xFFE08200)
val ErrorRed = Color(0xFFFF5252)
val ErrorRedLight = Color(0xFFD93025)
val ErrorContainerLight = Color(0xFFFCE8E6)
val ErrorContainerDark = Color(0xFF3B1513)

// 全局 MD3 配色方案（与 HyperOS/COUI 表面层级对齐）
val AppColorSchemeLight = lightColorScheme(
    primary = AccentBlue,
    onPrimary = Color.White,
    primaryContainer = AccentBlueContainerLight,
    onPrimaryContainer = Color(0xFF0043B3),
    inversePrimary = Color(0xFF80B3FF),

    secondary = AccentGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3F7EF),
    onSecondaryContainer = Color(0xFF005C3D),

    tertiary = AccentOrange,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF1DB),
    onTertiaryContainer = Color(0xFF6E3E00),

    background = LightBg,
    onBackground = TextPrimaryLight,

    surface = SurfaceCardLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    surfaceTint = Color.Transparent,
    inverseSurface = Color(0xFF202226),
    inverseOnSurface = Color(0xFFF3F4F6),

    error = ErrorRedLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF8C1D18),

    outline = Color(0x1F000000),
    outlineVariant = DividerColorLight,
    scrim = Color(0x66000000)
)

val AppColorSchemeDark = darkColorScheme(
    primary = AccentBlueDark,
    onPrimary = Color.White,
    primaryContainer = AccentBlueContainerDark,
    onPrimaryContainer = Color(0xFFB3D1FF),
    inversePrimary = Color(0xFF0052CC),

    secondary = Color(0xFF24C78F),
    onSecondary = Color(0xFF002116),
    secondaryContainer = Color(0xFF0F3326),
    onSecondaryContainer = Color(0xFF8FE8C7),

    tertiary = Color(0xFFF5A623),
    onTertiary = Color(0xFF2B1800),
    tertiaryContainer = Color(0xFF3D2800),
    onTertiaryContainer = Color(0xFFFFD999),

    background = DarkBg,
    onBackground = TextPrimaryDark,

    surface = SurfaceCardDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    surfaceTint = Color.Transparent,
    inverseSurface = Color(0xFFE5E7EB),
    inverseOnSurface = Color(0xFF141518),

    error = ErrorRed,
    onError = Color(0xFF2D0000),
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFFC2BE),

    outline = Color(0x26FFFFFF),
    outlineVariant = DividerColorDark,
    scrim = Color(0x99000000)
)

// 紧凑、自然的字体层级（兼具 HyperOS 大标题张力与 MD3 可读性）
val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 26.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp
    ),
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp
    ),
    titleLarge = TextStyle(
        fontSize = 19.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.15).sp
    ),
    titleMedium = TextStyle(
        fontSize = 15.5.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.1.sp
    ),
    bodySmall = TextStyle(
        fontSize = 12.5.sp,
        lineHeight = 17.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.25.sp
    )
)

object AppColors {
    fun primary(isDark: Boolean) = if (isDark) AccentBlueDark else AccentBlue
    fun textPrimary(isDark: Boolean) = if (isDark) TextPrimaryDark else TextPrimaryLight
    fun textSecondary(isDark: Boolean) = if (isDark) TextSecondaryDark else TextSecondaryLight
    fun surface(isDark: Boolean) = if (isDark) SurfaceDark else SurfaceLight
    fun cardBackground(isDark: Boolean) = if (isDark) SurfaceCardDark else SurfaceCardLight
    fun cardHighlight(isDark: Boolean) = if (isDark) Color(0xFF23252A) else Color(0xFFF5F6F8)
    fun topBarBackground(isDark: Boolean) = if (isDark) DarkBg else LightBg
    fun background(isDark: Boolean) = if (isDark) DarkBg else LightBg
    fun divider(isDark: Boolean) = if (isDark) DividerColorDark else DividerColorLight
    fun cardBorder(isDark: Boolean) = if (isDark) Color(0x0FFFFFFF) else Color(0x08000000)
}

/**
 * HyperOS / COUI 风格的克制按压反馈点击：
 * 无刺眼水波纹，按下时平滑过渡到柔和微灰/微亮底色。
 */
fun Modifier.hybridClickable(
    enabled: Boolean = true,
    isDark: Boolean = false,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val overlayColor by animateColorAsState(
        targetValue = when {
            !isPressed -> Color.Transparent
            isDark -> Color.White.copy(alpha = 0.065f)
            else -> Color.Black.copy(alpha = 0.045f)
        },
        animationSpec = tween(durationMillis = if (isPressed) 60 else 180),
        label = "hybrid_press"
    )
    this
        .background(overlayColor)
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

/**
 * 全局轻量按压反馈扩展（兼容旧调用点）：
 * 自动随当前 MaterialTheme 明暗色渲染柔和微灰/微亮按压过渡，无刺眼水波纹。
 */
fun Modifier.noRippleClickable(onClick: () -> Unit): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val overlayColor by animateColorAsState(
        targetValue = if (isPressed) {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.055f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(durationMillis = if (isPressed) 60 else 180),
        label = "global_soft_press"
    )
    this
        .background(overlayColor)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}
