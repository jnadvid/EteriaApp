package com.eteria.gateway.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eteria.gateway.audio.AudioEngine
import com.eteria.gateway.data.Preset
import com.eteria.gateway.data.PresetCategory
import com.eteria.gateway.data.PresetRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresetDetailScreen(
    preset: Preset,
    onBack: () -> Unit,
    onPlay: () -> Unit
) {
    val style = preset.category.style()

    GradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text(preset.name, fontWeight = FontWeight.SemiBold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        style.icon,
                        contentDescription = null,
                        tint = style.accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        "${preset.category.displayName} · ${preset.band}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = style.accent
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InfoChip("Batido", formatHz(preset.beatHz), Modifier.weight(1f))
                    InfoChip("Portadora", formatHz(preset.carrierHz), Modifier.weight(1f))
                    InfoChip(
                        "Modo",
                        if (preset.recommendedMode == AudioEngine.Mode.BINAURAL)
                            "Binaural" else "Isocrónico",
                        Modifier.weight(1f)
                    )
                }

                val hasSuggestions = preset.suggestedNoise != AudioEngine.NoiseType.NONE ||
                    preset.suggestedAmbient != AudioEngine.AmbientType.NONE ||
                    preset.suggestedDurationMin > 0
                if (hasSuggestions) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (preset.suggestedNoise != AudioEngine.NoiseType.NONE) {
                            InfoChip("Ruido", preset.suggestedNoise.displayName(), Modifier.weight(1f))
                        }
                        if (preset.suggestedAmbient != AudioEngine.AmbientType.NONE) {
                            InfoChip("Ambiente", preset.suggestedAmbient.displayName(), Modifier.weight(1f))
                        }
                        if (preset.suggestedDurationMin > 0) {
                            InfoChip("Duración", "${preset.suggestedDurationMin} min", Modifier.weight(1f))
                        }
                    }
                }

                Text(
                    "Qué estimula y cómo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(preset.description, style = MaterialTheme.typography.bodyLarge)

                if (preset.recommendedMode == AudioEngine.Mode.BINAURAL) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Headphones,
                            contentDescription = null,
                            tint = style.accent
                        )
                        Text(
                            "El modo binaural requiere auriculares estéreo.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                preset.safetyNote?.let { note ->
                    NoteCard(icon = true, title = "Nota", body = note)
                }

                PresetRepository.warningFor(preset)?.let { warning ->
                    val title = if (preset.category == PresetCategory.GATEWAY)
                        "Aviso Gateway" else "Aviso: sin validación científica"
                    NoteCard(icon = true, title = title, body = warning)
                }

                Button(
                    onClick = onPlay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = style.accent,
                        contentColor = MaterialTheme.colorScheme.background
                    )
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Text("  Abrir reproductor", fontWeight = FontWeight.SemiBold)
                }

                androidx.compose.foundation.layout.Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun InfoChip(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun NoteCard(icon: Boolean, title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (icon) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            Text(
                body,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}
