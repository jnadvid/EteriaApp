package com.eteria.gateway.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eteria.gateway.PlayerViewModel
import com.eteria.gateway.audio.AudioEngine
import com.eteria.gateway.data.Preset
import com.eteria.gateway.data.PresetCategory
import com.eteria.gateway.data.PresetRepository
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlayerScreen(
    preset: Preset,
    viewModel: PlayerViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isThisPresetActive = state.isActive && state.preset?.id == preset.id
    val accent = preset.category.style().accent

    // Configuración local de los controles, precargada con lo que sugiere el
    // preset (capa de ruido, ambiente y duración de la sesión).
    var mode by rememberSaveable(preset.id) { mutableStateOf(preset.recommendedMode) }
    var masterVolume by rememberSaveable(preset.id) { mutableFloatStateOf(0.7f) }
    var noiseType by rememberSaveable(preset.id) { mutableStateOf(preset.suggestedNoise) }
    var noiseVolume by rememberSaveable(preset.id) { mutableFloatStateOf(0.3f) }
    var ambientType by rememberSaveable(preset.id) { mutableStateOf(preset.suggestedAmbient) }
    var ambientVolume by rememberSaveable(preset.id) { mutableFloatStateOf(0.3f) }
    var durationMinutes by rememberSaveable(preset.id) { mutableIntStateOf(preset.suggestedDurationMin) }

    // Si esta sesión ya está activa, reflejar sus valores en los controles.
    LaunchedEffect(isThisPresetActive) {
        if (isThisPresetActive) {
            mode = state.mode
            masterVolume = state.masterVolume
            noiseType = state.noiseType
            noiseVolume = state.noiseVolume
            ambientType = state.ambientType
            ambientVolume = state.ambientVolume
        }
    }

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
                Text(
                    "Batido ${formatHz(preset.beatHz)} · Portadora ${formatHz(preset.carrierHz)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                WaveVisualizer(
                    mode = mode,
                    active = isThisPresetActive && !state.isPaused,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    primary = accent,
                    secondary = MaterialTheme.colorScheme.primary
                )

                if (isThisPresetActive && state.totalMs > 0) {
                    Text(
                        "Tiempo restante: ${formatTime(state.remainingMs)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                // Controles de transporte
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isThisPresetActive) {
                        FilledIconButton(
                            onClick = { viewModel.togglePlayPause() },
                            modifier = Modifier.size(76.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = accent,
                                contentColor = MaterialTheme.colorScheme.background
                            )
                        ) {
                            Icon(
                                if (state.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                contentDescription = if (state.isPaused) "Reanudar" else "Pausa",
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        Spacer(Modifier.size(24.dp))
                        OutlinedIconButton(
                            onClick = { viewModel.stop() },
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = "Detener")
                        }
                    } else {
                        Button(
                            onClick = {
                                viewModel.setDuration(durationMinutes)
                                viewModel.play(
                                    preset = preset,
                                    mode = mode,
                                    masterVolume = masterVolume,
                                    noiseType = noiseType,
                                    noiseVolume = noiseVolume,
                                    ambientType = ambientType,
                                    ambientVolume = ambientVolume
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = MaterialTheme.colorScheme.background
                            )
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Text("  Iniciar sesión", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // Selector de modo
                SectionCard("Modo de síntesis") {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = mode == AudioEngine.Mode.BINAURAL,
                            onClick = {
                                mode = AudioEngine.Mode.BINAURAL
                                if (isThisPresetActive) viewModel.setMode(mode)
                            },
                            shape = SegmentedButtonDefaults.itemShape(0, 2)
                        ) { Text("Binaural") }
                        SegmentedButton(
                            selected = mode == AudioEngine.Mode.ISOCHRONIC,
                            onClick = {
                                mode = AudioEngine.Mode.ISOCHRONIC
                                if (isThisPresetActive) viewModel.setMode(mode)
                            },
                            shape = SegmentedButtonDefaults.itemShape(1, 2)
                        ) { Text("Isocrónico") }
                    }
                    Text(
                        if (mode == AudioEngine.Mode.BINAURAL)
                            "Requiere auriculares estéreo: cada oído recibe una portadora distinta."
                        else
                            "Funciona con o sin auriculares: pulsos de amplitud sobre un solo tono.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                // Volumen maestro
                SectionCard("Volumen maestro") {
                    LabeledSlider(
                        value = masterVolume,
                        accent = accent,
                        onValueChange = {
                            masterVolume = it
                            if (isThisPresetActive) viewModel.setMasterVolume(it)
                        }
                    )
                }

                // Capa de ruido
                SectionCard("Capa de ruido") {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        AudioEngine.NoiseType.entries.forEachIndexed { index, type ->
                            SegmentedButton(
                                selected = noiseType == type,
                                onClick = {
                                    noiseType = type
                                    if (isThisPresetActive) viewModel.setNoiseType(type)
                                },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index, AudioEngine.NoiseType.entries.size
                                )
                            ) {
                                Text(
                                    when (type) {
                                        AudioEngine.NoiseType.NONE -> "Ninguno"
                                        AudioEngine.NoiseType.PINK -> "Rosa"
                                        AudioEngine.NoiseType.BROWN -> "Marrón"
                                    }
                                )
                            }
                        }
                    }
                    if (noiseType != AudioEngine.NoiseType.NONE) {
                        Spacer(Modifier.height(8.dp))
                        LabeledSlider(
                            value = noiseVolume,
                            accent = accent,
                            onValueChange = {
                                noiseVolume = it
                                if (isThisPresetActive) viewModel.setNoiseVolume(it)
                            }
                        )
                    }
                }

                // Sonido ambiental
                SectionCard("Sonido ambiental") {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AudioEngine.AmbientType.entries.forEach { type ->
                            FilterChip(
                                selected = ambientType == type,
                                onClick = {
                                    ambientType = type
                                    if (isThisPresetActive) viewModel.setAmbientType(type)
                                },
                                label = { Text(type.displayName()) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.22f),
                                    selectedLabelColor = accent
                                )
                            )
                        }
                    }
                    Text(
                        "Lechos sintetizados en tiempo real para enmascarar las portadoras, " +
                            "como describe el documento Gateway.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    if (ambientType != AudioEngine.AmbientType.NONE) {
                        Spacer(Modifier.height(8.dp))
                        LabeledSlider(
                            value = ambientVolume,
                            accent = accent,
                            onValueChange = {
                                ambientVolume = it
                                if (isThisPresetActive) viewModel.setAmbientVolume(it)
                            }
                        )
                    }
                }

                // Temporizador
                SectionCard("Temporizador") {
                    val options = (listOf(0, 10, 20, 30, 45, 60, 90) + preset.suggestedDurationMin)
                        .distinct().sorted()
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        options.forEach { minutes ->
                            FilterChip(
                                selected = durationMinutes == minutes,
                                onClick = { if (!isThisPresetActive) durationMinutes = minutes },
                                enabled = !isThisPresetActive,
                                label = { Text(if (minutes == 0) "Sin límite" else "$minutes min") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.22f),
                                    selectedLabelColor = accent
                                )
                            )
                        }
                    }
                    Text(
                        if (durationMinutes == 0) "Sin límite: la sesión termina cuando la detengas."
                        else "Autoapagado a los $durationMinutes min, con fundido de salida.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                PresetRepository.warningFor(preset)?.let { warning ->
                    val title = if (preset.category == PresetCategory.GATEWAY)
                        "Aviso Gateway" else "Aviso: sin validación científica"
                    NoteCard(icon = true, title = title, body = warning)
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun LabeledSlider(value: Float, accent: Color, onValueChange: (Float) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            colors = androidx.compose.material3.SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent
            )
        )
        Box(modifier = Modifier.padding(start = 12.dp)) {
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSec = ms / 1000
    val m = totalSec / 60
    val s = totalSec % 60
    return String.format(Locale.US, "%d:%02d", m, s)
}
