package com.nebulix.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkScheme = darkColorScheme(
    primary = ElectricPurple, secondary = NeonCyan, background = NebulaBlack, surface = NebulaSurface,
    onPrimary = TextPrimary, onSecondary = NebulaBlack, onBackground = TextPrimary, onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)
private val LightScheme = lightColorScheme(
    primary = LightPurple, secondary = LightCyan, background = LightBackground, surface = LightSurface,
    onPrimary = LightSurface, onSecondary = LightSurface, onBackground = LightText, onSurface = LightText
)

@Composable
fun NebulixTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkScheme else LightScheme, typography = NebulixTypography, content = content)
}
