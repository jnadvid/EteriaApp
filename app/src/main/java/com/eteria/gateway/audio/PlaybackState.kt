package com.eteria.gateway.audio

import com.eteria.gateway.data.Preset

/**
 * Estado de reproducción observable por la UI y por el servicio en primer plano.
 * Es inmutable; cada cambio produce una copia nueva emitida por el StateFlow.
 */
data class PlaybackState(
    val preset: Preset? = null,
    val isActive: Boolean = false,
    val isPaused: Boolean = false,
    val mode: AudioEngine.Mode = AudioEngine.Mode.BINAURAL,
    val masterVolume: Float = 0.7f,
    val noiseType: AudioEngine.NoiseType = AudioEngine.NoiseType.NONE,
    val noiseVolume: Float = 0.3f,
    val ambientType: AudioEngine.AmbientType = AudioEngine.AmbientType.NONE,
    val ambientVolume: Float = 0.3f,
    val elapsedMs: Long = 0L,
    val totalMs: Long = 0L
) {
    val remainingMs: Long
        get() = if (totalMs > 0) (totalMs - elapsedMs).coerceAtLeast(0L) else 0L
}
