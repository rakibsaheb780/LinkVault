package com.linkvault.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import android.app.Activity

val DeepIndigo = Color(0xFF283593)
val ElectricBlue = Color(0xFF2979FF)
val NavyDark = Color(0xFF0A1128)

private val LightColors = lightColorScheme(
    primary = DeepIndigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E4FF),
    onPrimaryContainer = Color(0xFF0D1250),
    secondary = ElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6E6FF),
    onSecondaryContainer = Color(0xFF001B3F),
    background = Color(0xFFF2F4F9),
    onBackground = Color(0xFF111827),
    surface = Color.White,
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFE7EAF3),
    onSurfaceVariant = Color(0xFF4B5563),
    outline = Color(0xFFB6BCCB),
    outlineVariant = Color(0xFFDDE1EA)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8E9CFF),
    onPrimary = Color(0xFF0B1030),
    primaryContainer = Color(0xFF2A2F8F),
    onPrimaryContainer = Color(0xFFDDE1FF),
    secondary = Color(0xFF5C9DFF),
    onSecondary = Color(0xFF00214D),
    secondaryContainer = Color(0xFF123C80),
    onSecondaryContainer = Color(0xFFD6E6FF),
    background = NavyDark,
    onBackground = Color(0xFFE6E9F5),
    surface = Color(0xFF131C38),
    onSurface = Color(0xFFE6E9F5),
    surfaceVariant = Color(0xFF1E294A),
    onSurfaceVariant = Color(0xFFA9B2CC),
    outline = Color(0xFF45507A),
    outlineVariant = Color(0xFF2A3560)
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun LinkVaultTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
