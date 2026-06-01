package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

import androidx.compose.ui.graphics.Color

private val CosmicDarkColorScheme = darkColorScheme(
    primary = InprepPrimaryDark,
    secondary = InprepSecondaryDark,
    tertiary = InprepTertiaryDark,
    background = InprepBackgroundDark,
    surface = InprepSurfaceDark,
    onPrimary = InprepOnPrimaryDark,
    onSecondary = InprepOnSecondaryDark,
    onTertiary = InprepOnTertiaryDark,
    onBackground = InprepOnBackgroundDark,
    onSurface = InprepOnSurfaceDark,
    primaryContainer = InprepPrimaryContainerDark,
    onPrimaryContainer = InprepOnPrimaryContainerDark,
    surfaceVariant = InprepSurfaceVariantDark,
    onSurfaceVariant = SlateGray,
    outline = InprepOutlineDark
)

private val VividLightColorScheme = lightColorScheme(
    primary = InprepPrimaryLight,
    secondary = InprepSecondaryLight,
    tertiary = InprepTertiaryLight,
    background = InprepBackgroundLight,
    surface = InprepSurfaceLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    primaryContainer = InprepPrimaryLight.copy(alpha = 0.10f),
    onPrimaryContainer = InprepPrimaryLight,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = InprepSurfaceVariantLight,
    onSurfaceVariant = Color(0xFF64748B),
    outline = Color(0xFFE2E8F0)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CosmicDarkColorScheme else VividLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
