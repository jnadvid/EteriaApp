package com.eteria.gateway.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.eteria.gateway.audio.AudioEngine
import com.eteria.gateway.data.PresetCategory
import com.eteria.gateway.ui.theme.AccentBrainwave
import com.eteria.gateway.ui.theme.AccentChakra
import com.eteria.gateway.ui.theme.AccentEarth
import com.eteria.gateway.ui.theme.AccentGateway
import com.eteria.gateway.ui.theme.AccentParanormal
import com.eteria.gateway.ui.theme.AccentSession
import com.eteria.gateway.ui.theme.AccentSolfeggio
import com.eteria.gateway.ui.theme.DeepIndigo
import com.eteria.gateway.ui.theme.DeeperIndigo

/** Color de acento e icono sobrio que identifican cada categoría en la UI. */
data class CategoryStyle(val accent: Color, val icon: ImageVector)

fun PresetCategory.style(): CategoryStyle = when (this) {
    PresetCategory.SESSION -> CategoryStyle(AccentSession, Icons.Outlined.Spa)
    PresetCategory.BRAINWAVE -> CategoryStyle(AccentBrainwave, Icons.Outlined.Psychology)
    PresetCategory.EARTH -> CategoryStyle(AccentEarth, Icons.Outlined.Public)
    PresetCategory.SOLFEGGIO -> CategoryStyle(AccentSolfeggio, Icons.Outlined.MusicNote)
    PresetCategory.CHAKRA -> CategoryStyle(AccentChakra, Icons.Outlined.SelfImprovement)
    PresetCategory.GATEWAY -> CategoryStyle(AccentGateway, Icons.Outlined.Explore)
    PresetCategory.PARANORMAL -> CategoryStyle(AccentParanormal, Icons.Outlined.Visibility)
}

/** Nombre legible de cada sonido ambiental. */
fun AudioEngine.AmbientType.displayName(): String = when (this) {
    AudioEngine.AmbientType.NONE -> "Ninguno"
    AudioEngine.AmbientType.OCEAN -> "Oleaje"
    AudioEngine.AmbientType.RAIN -> "Lluvia"
    AudioEngine.AmbientType.WIND -> "Viento"
    AudioEngine.AmbientType.STREAM -> "Arroyo"
    AudioEngine.AmbientType.FIRE -> "Hoguera"
    AudioEngine.AmbientType.NIGHT -> "Noche"
    AudioEngine.AmbientType.HEARTBEAT -> "Latido"
}

fun AudioEngine.NoiseType.displayName(): String = when (this) {
    AudioEngine.NoiseType.NONE -> "Ninguno"
    AudioEngine.NoiseType.PINK -> "Ruido rosa"
    AudioEngine.NoiseType.BROWN -> "Ruido marrón"
}

/** Fondo común de la app: degradado vertical índigo, discreto y sin estridencias. */
@Composable
fun GradientBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DeepIndigo, DeeperIndigo))),
        content = content
    )
}
