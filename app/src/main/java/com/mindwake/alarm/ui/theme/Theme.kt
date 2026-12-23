package com.mindwake.alarm.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object MindWakeColors {
    val MidnightBg = Color(0xFF090D16)
    val CardSurface = Color(0xFF131A2A)
    val CardSurfaceElevated = Color(0xFF1B2438)
    val BorderSubtle = Color(0xFF26324B)
    val SunriseCoral = Color(0xFFFF7A45)
    val SunriseGold = Color(0xFFFFB84D)
    val ElectricIndigo = Color(0xFF6366F1)
    val MintSuccess = Color(0xFF34D399)
    val RoseError = Color(0xFFFB7185)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
}

private val MindWakeColorScheme = darkColorScheme(
    primary = MindWakeColors.SunriseCoral,
    onPrimary = Color(0xFF140A04),
    primaryContainer = Color(0xFF3A1D12),
    onPrimaryContainer = MindWakeColors.SunriseGold,
    secondary = MindWakeColors.ElectricIndigo,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF1E224A),
    onSecondaryContainer = Color(0xFFC7D2FE),
    background = MindWakeColors.MidnightBg,
    onBackground = MindWakeColors.TextPrimary,
    surface = MindWakeColors.CardSurface,
    onSurface = MindWakeColors.TextPrimary,
    surfaceVariant = MindWakeColors.CardSurfaceElevated,
    onSurfaceVariant = MindWakeColors.TextSecondary,
    outline = MindWakeColors.BorderSubtle,
    error = MindWakeColors.RoseError
)

private val MindWakeTypography = Typography(
    displayLarge = TextStyle(
        fontSize = 54.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1.5).sp
    ),
    headlineMedium = TextStyle(
        fontSize = 26.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.5).sp
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.5.sp
    )
)

@Composable
fun MindWakeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MindWakeColorScheme,
        typography = MindWakeTypography,
        content = content
    )
}
