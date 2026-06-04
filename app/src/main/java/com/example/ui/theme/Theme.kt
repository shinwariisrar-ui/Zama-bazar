package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = ZamaGreenAccent,
    secondary = ZamaGreenDark,
    tertiary = ZamaGold,
    background = ZamaBlack,
    surface = ZamaDarkGrey,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = ZamaTextPrimary,
    onSurface = ZamaTextPrimary,
    surfaceVariant = ZamaCardBackground,
    onSurfaceVariant = ZamaTextSecondary,
    error = ZamaError
)

private val LightColorScheme = lightColorScheme(
    primary = ZamaGreenDark,
    secondary = ZamaGreenAccent,
    tertiary = ZamaGold,
    background = Color(0xFFF8FAFC),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF64748B),
    error = ZamaError
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force default dark theme for that professional premium black & emerald green signature look
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
