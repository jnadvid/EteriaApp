package com.eteria.gateway.audio

import android.content.Context
import android.content.Intent
import android.os.Build
import com.eteria.gateway.data.Preset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Punto único de control de la reproducción, compartido entre la UI (a través
 * del ViewModel) y el [PlaybackService]. Posee el [AudioEngine] y publica un
 * [PlaybackState] observable. Mantenerlo como singleton evita el binding
 * explícito entre Activity y Service y garantiza una sola sesión de audio.
 */
object PlaybackController {

    private val engine = AudioEngine()

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    init {
        engine.onProgress = { elapsed, total ->
            _state.update { it.copy(elapsedMs = elapsed, totalMs = total) }
        }
        engine.onCompleted = {
            _state.update {
                it.copy(isActive = false, isPaused = false, elapsedMs = 0L)
            }
        }
    }

    /** Configura el motor con el preset y opciones, arranca el audio y el servicio. */
    fun start(
        context: Context,
        preset: Preset,
        mode: AudioEngine.Mode = preset.recommendedMode,
        masterVolume: Float = 0.7f,
        noiseType: AudioEngine.NoiseType = AudioEngine.NoiseType.NONE,
        noiseVolume: Float = 0.3f,
        ambientType: AudioEngine.AmbientType = AudioEngine.AmbientType.NONE,
        ambientVolume: Float = 0.3f,
        durationMs: Long = 0L
    ) {
        engine.release()

        engine.carrierHz = preset.carrierHz
        engine.beatHz = preset.beatHz
        engine.mode = mode
        engine.masterVolume = masterVolume
        engine.noiseType = noiseType
        engine.noiseVolume = noiseVolume
        engine.ambientType = ambientType
        engine.ambientVolume = ambientVolume
        engine.durationMs = durationMs

        _state.value = PlaybackState(
            preset = preset,
            isActive = true,
            isPaused = false,
            mode = mode,
            masterVolume = masterVolume,
            noiseType = noiseType,
            noiseVolume = noiseVolume,
            ambientType = ambientType,
            ambientVolume = ambientVolume,
            elapsedMs = 0L,
            totalMs = durationMs
        )

        engine.play()
        startService(context)
    }

    fun togglePlayPause() {
        if (!engine.isRunning) return
        if (engine.isPaused) {
            engine.resume()
            _state.update { it.copy(isPaused = false) }
        } else {
            engine.pause()
            _state.update { it.copy(isPaused = true) }
        }
    }

    /** Detiene con fundido de salida y para el servicio. */
    fun stop(context: Context) {
        engine.stop()
        _state.update { it.copy(isActive = false, isPaused = false) }
        stopService(context)
    }

    fun setMasterVolume(value: Float) {
        engine.masterVolume = value
        _state.update { it.copy(masterVolume = value) }
    }

    fun setMode(mode: AudioEngine.Mode) {
        engine.mode = mode
        _state.update { it.copy(mode = mode) }
    }

    fun setNoiseType(type: AudioEngine.NoiseType) {
        engine.noiseType = type
        _state.update { it.copy(noiseType = type) }
    }

    fun setNoiseVolume(value: Float) {
        engine.noiseVolume = value
        _state.update { it.copy(noiseVolume = value) }
    }

    fun setAmbientType(type: AudioEngine.AmbientType) {
        engine.ambientType = type
        _state.update { it.copy(ambientType = type) }
    }

    fun setAmbientVolume(value: Float) {
        engine.ambientVolume = value
        _state.update { it.copy(ambientVolume = value) }
    }

    private fun startService(context: Context) {
        val intent = Intent(context, PlaybackService::class.java).apply {
            action = PlaybackService.ACTION_START
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    private fun stopService(context: Context) {
        val intent = Intent(context, PlaybackService::class.java)
        context.stopService(intent)
    }
}
