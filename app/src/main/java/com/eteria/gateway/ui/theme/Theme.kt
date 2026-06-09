package com.eteria.gateway.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val EteriaColors = darkColorScheme(
    primary = Violet,
    onPrimary = SoftWhite,
    primaryContainer = SurfaceIndigo,
    onPrimaryContainer = SoftWhite,
    secondary = Teal,
    onSecondary = DeepIndigo,
    tertiary = Amber,
    background = DeepIndigo,
    onBackground = SoftWhite,
    surface = Indigo,
    onSurface = SoftWhite,
    surfaceVariant = SurfaceIndigo,
    onSurfaceVariant = MutedText,
    outline = VioletLight
)

@Composable
fun EteriaTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // La app usa un esquema oscuro fijo, adecuado para sesiones de relajación.
    MaterialTheme(
        colorScheme = EteriaColors,
        typography = Typography(),
        content = content
    )
}
