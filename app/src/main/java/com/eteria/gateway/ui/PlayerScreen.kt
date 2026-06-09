package com.eteria.gateway.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SingleChoiceSegmentedButtonRowScope
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eteria.gateway.PlayerViewModel
import com.eteria.gateway.audio.AudioEngine
import com.eteria.gateway.data.Preset
import com.eteria.gateway.data.PresetCategory
import com.eteria.gateway.data.PresetRepository
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    preset: Preset,
    viewModel: PlayerViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isThisPresetActive = state.isActive && state.preset?.id == preset.id

    // Configuración local de los controles (fuente de verdad de la UI).
    var mode by rememberSaveable(preset.id) { mutableStateOf(preset.recommendedMode) }
    var masterVolume by rememberSaveable(preset.id) { mutableFloatStateOf(0.7f) }
    var noiseType by rememberSaveable(preset.id) { mutableStateOf(AudioEngine.NoiseType.NONE) }
    var noiseVolume by rememberSaveable(preset.id) { mutableFloatStateOf(0.3f) }
    var oceanEnabled by rememberSaveable(preset.id) { mutableStateOf(false) }
    var oceanVolume by rememberSaveable(preset.id) { mutableFloatStateOf(0.3f) }
    var durationMinutes by rememberSaveable(preset.id) { mutableIntStateOf(0) }

    // Si esta sesión ya está activa, reflejar sus valores en los controles.
    LaunchedEffect(isThisPresetActive) {
        if (isThisPresetActive) {
            mode = state.mode
            masterVolume = state.masterVolume
            noiseType = state.noiseType
            noiseVolume = state.noiseVolume
            oceanEnabled = state.oceanEnabled
            oceanVolume = state.oceanVolume
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(preset.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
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
                    .height(120.dp),
                primary = MaterialTheme.colorScheme.primary,
                secondary = MaterialTheme.colorScheme.secondary
            )

            // Temporizador / tiempo restante
            if (isThisPresetActive && state.totalMs > 0) {
                Text(
                    "Tiempo restante: ${formatTime(state.remainingMs)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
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
                        modifier = Modifier.size(72.dp)
                    ) {
                        Icon(
                            if (state.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = if (state.isPaused) "Reanudar" else "Pausa",
                            modifier = Modifier.size(36.dp)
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
                                oceanEnabled = oceanEnabled,
                                oceanVolume = oceanVolume
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Text("  Iniciar sesión")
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
                    onValueChange = {
                        masterVolume = it
                        if (isThisPresetActive) viewModel.setMasterVolume(it)
                    }
                )
            }

            // Capa de ruido
            SectionCard("Capa de ruido") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    NoiseOption("Ninguno", noiseType == AudioEngine.NoiseType.NONE, 0) {
                        noiseType = AudioEngine.NoiseType.NONE
                        if (isThisPresetActive) viewModel.setNoiseType(noiseType)
                    }
                    NoiseOption("Rosa", noiseType == AudioEngine.NoiseType.PINK, 1) {
                        noiseType = AudioEngine.NoiseType.PINK
                        if (isThisPresetActive) viewModel.setNoiseType(noiseType)
                    }
                    NoiseOption("Marrón", noiseType == AudioEngine.NoiseType.BROWN, 2) {
                        noiseType = AudioEngine.NoiseType.BROWN
                        if (isThisPresetActive) viewModel.setNoiseType(noiseType)
                    }
                }
                if (noiseType != AudioEngine.NoiseType.NONE) {
                    Spacer(Modifier.height(8.dp))
                    LabeledSlider(
                        value = noiseVolume,
                        onValueChange = {
                            noiseVolume = it
                            if (isThisPresetActive) viewModel.setNoiseVolume(it)
                        }
                    )
                }
            }

            // Capa de oleaje
            SectionCard("Sonido de oleaje") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Activar oleaje de fondo", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = oceanEnabled,
                        onCheckedChange = {
                            oceanEnabled = it
                            if (isThisPresetActive) viewModel.setOceanEnabled(it)
                        }
                    )
                }
                if (oceanEnabled) {
                    Spacer(Modifier.height(8.dp))
                    LabeledSlider(
                        value = oceanVolume,
                        onValueChange = {
                            oceanVolume = it
                            if (isThisPresetActive) viewModel.setOceanVolume(it)
                        }
                    )
                }
            }

            // Temporizador
            SectionCard("Temporizador") {
                val options = listOf(0, 10, 20, 30, 45, 60)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    options.forEach { minutes ->
                        FilterChip(
                            selected = durationMinutes == minutes,
                            onClick = { if (!isThisPresetActive) durationMinutes = minutes },
                            enabled = !isThisPresetActive,
                            label = { Text(if (minutes == 0) "∞" else "$minutes") }
                        )
                    }
                }
                Text(
                    if (durationMinutes == 0) "Sin límite (apagado manual)."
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

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SingleChoiceSegmentedButtonRowScope.NoiseOption(
    label: String,
    selected: Boolean,
    index: Int,
    onClick: () -> Unit
) {
    SegmentedButton(
        selected = selected,
        onClick = onClick,
        shape = SegmentedButtonDefaults.itemShape(index, 3)
    ) { Text(label) }
}

@Composable
private fun LabeledSlider(value: Float, onValueChange: (Float) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f)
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
