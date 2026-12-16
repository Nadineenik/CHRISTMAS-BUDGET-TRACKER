package com.nadinee.christmasbudgettracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ChristmasLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = DeepGreen,
    onPrimaryContainer = Cream,
    secondary = Champagne,
    onSecondary = Color(0xFF251A00),
    secondaryContainer = ChampagneTint,
    onSecondaryContainer = OnChampagneContainer,
    tertiary = DeepGreen,
    onTertiary = Color.White,
    background = Cream,
    onBackground = OnSurfaceDark,
    surface = Cream,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceLow,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceContainer = SurfaceWhite,
    surfaceContainerLow = SurfaceLow,
    surfaceContainerHigh = SoftGray,
    outline = OutlineMuted,
    outlineVariant = SoftGray,
    error = FestiveCrimson,
    onError = Color.White,
    errorContainer = WarmRedTint,
    onErrorContainer = OnErrorContainer
)

@Composable
fun ChristmasBudgetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ChristmasLightColorScheme,
        typography = ChristmasTypography,
        content = content
    )
}
