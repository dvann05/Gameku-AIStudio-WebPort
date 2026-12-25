package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LembahAgungColorScheme = lightColorScheme(
    primary = SovereignGold,
    onPrimary = DeepForestBg,
    primaryContainer = SovereignGoldSoft,
    onPrimaryContainer = ParchmentText,
    secondary = MeadowEmerald,
    onSecondary = DeepForestBg,
    secondaryContainer = MeadowEmeraldSoft,
    onSecondaryContainer = MeadowEmeraldDark,
    tertiary = LakeTurquoise,
    onTertiary = DeepForestBg,
    background = DeepForestBg,
    onBackground = ParchmentText,
    surface = ForestPanelSurface,
    onSurface = ParchmentText,
    surfaceVariant = ForestCardSurface,
    onSurfaceVariant = MutedSageText,
    outline = ForestBorder,
    error = CrimsonAlert,
    onError = DeepForestBg
)

@Composable
fun LembahAgungTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LembahAgungColorScheme,
        typography = Typography,
        content = content
    )
}
