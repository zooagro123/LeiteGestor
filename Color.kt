package com.leitegestor.presentation.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Green-based color palette for Leite Gestor
private val DarkGreen = Color(0xFF1B5E20)       // Primary - Verde escuro
private val MediumGreen = Color(0xFF2E7D32)     // Primary Variant - Verde médio
private val LightGreen = Color(0xFF4CAF50)      // Secondary - Verde claro
private val VeryLightGreen = Color(0xFFE8F5E9)  // Surface Variant - Verde muito claro
private val White = Color.White
private val LightGray = Color(0xFFFAFAFA)       // Background - Cinza muito claro
private val DarkGray = Color(0xFF212121)        // OnBackground - Cinza escuro
private val MediumGray = Color(0xFF757575)      // OnSurface Variant - Cinza médio
private val ErrorRed = Color(0xFFC62828)
private val WarningOrange = Color(0xFFEF6C00)
private val InfoBlue = Color(0xFF1565C0)

val LightColorScheme = ColorScheme(
    primary = DarkGreen,
    primaryContainer = VeryLightGreen,
    secondary = MediumGreen,
    secondaryContainer = VeryLightGreen,
    tertiary = LightGreen,
    tertiaryContainer = VeryLightGreen,
    surface = White,
    surfaceVariant = VeryLightGreen,
    surfaceBright = White,
    surfaceDim = Color(0xFFF5F5F5),
    surfaceContainer = Color(0xFFF0F0F0),
    surfaceContainerHigh = Color(0xFFE0E0E0),
    surfaceContainerHighest = Color(0xFFD0D0D0),
    background = LightGray,
    onPrimary = White,
    onPrimaryContainer = DarkGreen,
    onSecondary = White,
    onSecondaryContainer = DarkGreen,
    onTertiary = White,
    onTertiaryContainer = DarkGreen,
    onSurface = DarkGray,
    onSurfaceVariant = MediumGray,
    onBackground = DarkGray,
    outline = Color(0xFFB0B0B0),
    outlineVariant = Color(0xFFD0D0D0),
    error = ErrorRed,
    onError = White,
    errorContainer = Color(0xFFFFEBEE),
    onErrorContainer = ErrorRed,
    inverseSurface = DarkGray,
    inverseOnSurface = White,
    inversePrimary = LightGreen,
    shadow = Color.Black,
    scrim = Color.Black,
    surfaceTint = DarkGreen
)

val DarkColorScheme = ColorScheme(
    primary = LightGreen,
    primaryContainer = Color(0xFF1B5E20),
    secondary = MediumGreen,
    secondaryContainer = Color(0xFF2E7D32),
    tertiary = LightGreen,
    tertiaryContainer = Color(0xFF2E7D32),
    surface = Color(0xFF1E1E1E),
    surfaceVariant = Color(0xFF2E2E2E),
    surfaceBright = Color(0xFF3E3E3E),
    surfaceDim = Color(0xFF121212),
    surfaceContainer = Color(0xFF252525),
    surfaceContainerHigh = Color(0xFF2D2D2D),
    surfaceContainerHighest = Color(0xFF383838),
    background = Color(0xFF121212),
    onPrimary = DarkGray,
    onPrimaryContainer = VeryLightGreen,
    onSecondary = DarkGray,
    onSecondaryContainer = VeryLightGreen,
    onTertiary = DarkGray,
    onTertiaryContainer = VeryLightGreen,
    onSurface = White,
    onSurfaceVariant = Color(0xFFB0B0B0),
    onBackground = White,
    outline = Color(0xFF505050),
    outlineVariant = Color(0xFF404040),
    error = Color(0xFFEF5350),
    onError = DarkGray,
    errorContainer = Color(0xFF3E1A1A),
    onErrorContainer = Color(0xFFFFEBEE),
    inverseSurface = White,
    inverseOnSurface = DarkGray,
    inversePrimary = DarkGreen,
    shadow = Color.Black,
    scrim = Color.Black,
    surfaceTint = LightGreen
)

@Composable
fun provideColorScheme(isSystemInDarkTheme: Boolean): ColorScheme {
    return if (isSystemInDarkTheme) DarkColorScheme else LightColorScheme
}