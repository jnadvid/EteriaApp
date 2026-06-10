package com.eteria.gateway

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.eteria.gateway.audio.AudioEngine
import com.eteria.gateway.audio.PlaybackController
import com.eteria.gateway.audio.PlaybackState
import com.eteria.gateway.data.Preset
import kotlinx.coroutines.flow.StateFlow

/**
 * ViewModel que media entre la UI y el [PlaybackController]. No contiene lógica
 * de audio: solo expone el estado y traduce acciones de usuario en llamadas al
 * controlador. Así el [AudioEngine] queda desacoplado de Compose.
 */
class PlayerViewModel(app: Application) : AndroidViewModel(app) {

    val state: StateFlow<PlaybackState> = PlaybackController.state

    /** Duración de sesión seleccionada en minutos (0 = sin límite). */
    var selectedDurationMinutes: Int = 0
        private set

    fun setDuration(minutes: Int) {
        selectedDurationMinutes = minutes
    }

    fun play(
        preset: Preset,
        mode: AudioEngine.Mode,
        masterVolume: Float,
        noiseType: AudioEngine.NoiseType,
        noiseVolume: Float,
        ambientType: AudioEngine.AmbientType,
        ambientVolume: Float
    ) {
        PlaybackController.start(
            context = getApplication(),
            preset = preset,
            mode = mode,
            masterVolume = masterVolume,
            noiseType = noiseType,
            noiseVolume = noiseVolume,
            ambientType = ambientType,
            ambientVolume = ambientVolume,
            durationMs = selectedDurationMinutes.toLong() * 60_000L
        )
    }

    fun togglePlayPause() = PlaybackController.togglePlayPause()

    fun stop() = PlaybackController.stop(getApplication())

    fun setMasterVolume(value: Float) = PlaybackController.setMasterVolume(value)

    fun setMode(mode: AudioEngine.Mode) = PlaybackController.setMode(mode)

    fun setNoiseType(type: AudioEngine.NoiseType) = PlaybackController.setNoiseType(type)

    fun setNoiseVolume(value: Float) = PlaybackController.setNoiseVolume(value)

    fun setAmbientType(type: AudioEngine.AmbientType) = PlaybackController.setAmbientType(type)

    fun setAmbientVolume(value: Float) = PlaybackController.setAmbientVolume(value)
}
