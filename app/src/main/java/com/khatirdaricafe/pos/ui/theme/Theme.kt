package com.khatirdaricafe.pos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val KhatirdariColorScheme = lightColorScheme(
    primary = RoyalMaroon,
    onPrimary = White,
    primaryContainer = RoyalMaroonLight,
    onPrimaryContainer = White,
    secondary = WarmGold,
    onSecondary = DeepEspresso,
    secondaryContainer = WarmGoldLight,
    onSecondaryContainer = DeepEspresso,
    tertiary = DeepEspresso,
    onTertiary = White,
    background = CreamSurface,
    onBackground = DarkInk,
    surface = White,
    onSurface = DarkInk,
    surfaceVariant = LightGray,
    onSurfaceVariant = DeepEspresso,
    error = ErrorRed,
    onError = White,
    outline = MediumGray
)

@Composable
fun KhatirdariCafeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KhatirdariColorScheme,
        typography = KhatirdariTypography,
        content = content
    )
}
