package com.sudokukids.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ─── KIDS PALETTE ────────────────────────────────────────────────────────────
// Bright, cheerful colors designed for children

// Primary: Vivid Purple
val Purple80 = Color(0xFFD0BCFF)
val Purple40 = Color(0xFF6750A4)
val KidsPurple = Color(0xFF7C3AED)
val KidsPurpleLight = Color(0xFFEDE9FE)

// Accent: Electric Orange
val KidsOrange = Color(0xFFF97316)
val KidsOrangeLight = Color(0xFFFFF7ED)

// Secondary: Sky Blue
val KidsBlue = Color(0xFF0EA5E9)
val KidsBlueLight = Color(0xFFE0F2FE)

// Success: Fresh Green
val KidsGreen = Color(0xFF22C55E)
val KidsGreenLight = Color(0xFFF0FDF4)

// Error: Soft Red
val KidsRed = Color(0xFFEF4444)
val KidsRedLight = Color(0xFFFEF2F2)

// Warning: Sunny Yellow
val KidsYellow = Color(0xFFFACC15)
val KidsYellowLight = Color(0xFFFFFBEB)

// Pink
val KidsPink = Color(0xFFEC4899)
val KidsPinkLight = Color(0xFFFDF2F8)

// Neutral backgrounds
val KidsBgLight = Color(0xFFF8F7FF)
val KidsBgDark = Color(0xFF1A1033)
val KidsCardLight = Color(0xFFFFFFFF)
val KidsCardDark = Color(0xFF2D2050)
val KidsSurface = Color(0xFFF0EEFF)

// Grid colors
val GridLineLight = Color(0xFFDDD6FE)
val GridLineDark = Color(0xFF4C3A8A)
val GridBoxLine = Color(0xFF7C3AED)

// Cell state colors
val CellSelected = Color(0xFF7C3AED)
val CellHighlighted = Color(0xFFEDE9FE)
val CellGiven = Color(0xFFF3F0FF)
val CellCorrect = Color(0xFFDCFCE7)
val CellWrong = Color(0xFFFEE2E2)
val CellHinted = Color(0xFFFFF3CD)

private val LightColorScheme = lightColorScheme(
    primary = KidsPurple,
    onPrimary = Color.White,
    primaryContainer = KidsPurpleLight,
    onPrimaryContainer = KidsPurple,
    secondary = KidsBlue,
    onSecondary = Color.White,
    secondaryContainer = KidsBlueLight,
    tertiary = KidsOrange,
    onTertiary = Color.White,
    tertiaryContainer = KidsOrangeLight,
    background = KidsBgLight,
    onBackground = Color(0xFF1A1033),
    surface = KidsCardLight,
    onSurface = Color(0xFF1A1033),
    surfaceVariant = KidsSurface,
    onSurfaceVariant = Color(0xFF4A3F6B),
    error = KidsRed,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFB39DDB),
    onPrimary = Color(0xFF1A1033),
    primaryContainer = Color(0xFF4527A0),
    onPrimaryContainer = Color(0xFFEDE9FE),
    secondary = Color(0xFF80CBC4),
    background = KidsBgDark,
    onBackground = Color(0xFFF3F0FF),
    surface = KidsCardDark,
    onSurface = Color(0xFFF3F0FF),
    surfaceVariant = Color(0xFF332060),
    onSurfaceVariant = Color(0xFFB39DDB),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF1A1033),
)

@Composable
fun SudokuKidsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
