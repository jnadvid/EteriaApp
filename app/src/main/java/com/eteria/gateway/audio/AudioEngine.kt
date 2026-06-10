package com.eteria.gateway.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Motor de síntesis de audio en tiempo real.
 *
 * Genera batidos binaurales y tonos isocrónicos escribiendo muestras PCM
 * directamente sobre un [AudioTrack] en modo streaming (44100 Hz, 16 bits,
 * estéreo). No se usan archivos pregrabados: cada muestra se calcula por
 * software manteniendo la fase continua entre bloques para evitar clics.
 *
 * Principio: las frecuencias cerebrales objetivo (1–40 Hz) están por debajo
 * del umbral audible, así que no se reproducen directamente. En modo binaural
 * se generan como diferencia entre dos portadoras audibles (una por oído); en
 * modo isocrónico, como pulsos de amplitud sobre una sola portadora.
 *
 * La clase no depende de la UI. Los cambios de parámetros son seguros desde
 * cualquier hilo (campos @Volatile); el bucle de audio corre en un hilo propio.
 */
class AudioEngine {

    companion object {
        const val SAMPLE_RATE = 44_100
        private const val CHANNELS = 2 // estéreo
        private const val BLOCK_FRAMES = 1024 // fotogramas por bloque de escritura
    }

    enum class Mode { BINAURAL, ISOCHRONIC }
    enum class NoiseType { NONE, PINK, BROWN }

    /** Lechos de sonido ambiental sintetizados (ver [NoiseGenerator]). */
    enum class AmbientType { NONE, OCEAN, RAIN, WIND, STREAM, FIRE, NIGHT, HEARTBEAT }

    enum class State { STOPPED, FADING_IN, SUSTAIN, FADING_OUT }

    // --- Parámetros configurables (pueden cambiarse en caliente) ---
    @Volatile var carrierHz: Double = 150.0
    @Volatile var beatHz: Double = 10.0
    @Volatile var mode: Mode = Mode.BINAURAL

    /** Volumen maestro 0..1. */
    @Volatile var masterVolume: Float = 0.7f

    @Volatile var noiseType: NoiseType = NoiseType.NONE

    /** Volumen de la capa de ruido 0..1, relativo al maestro. */
    @Volatile var noiseVolume: Float = 0.3f

    @Volatile var ambientType: AmbientType = AmbientType.NONE

    /** Volumen de la capa ambiental 0..1, relativo al maestro. */
    @Volatile var ambientVolume: Float = 0.3f

    @Volatile var fadeInSeconds: Double = 4.0
    @Volatile var fadeOutSeconds: Double = 4.0

    /** Duración de la sesión en milisegundos. 0 = sin límite (manual). */
    @Volatile var durationMs: Long = 0L

    // --- Estado interno del bucle de audio ---
    @Volatile private var running = false
    @Volatile private var paused = false
    @Volatile private var stopRequested = false
    @Volatile private var state = State.STOPPED

    private var audioTrack: AudioTrack? = null
    private var renderThread: Thread? = null

    // Fases de los osciladores (en radianes), preservadas entre bloques.
    private var phaseLeft = 0.0
    private var phaseRight = 0.0
    private var phaseCarrier = 0.0
    private var phaseBeat = 0.0

    private var envGain = 0.0 // envolvente de fundido 0..1
    private var framesPlayed = 0L

    private var noiseGen = NoiseGenerator()

    /** Notifica progreso: (transcurridoMs, totalMs). totalMs = 0 si es indefinido. */
    var onProgress: ((elapsedMs: Long, totalMs: Long) -> Unit)? = null

    /** Se invoca cuando la sesión termina por completo (tras el fundido de salida). */
    var onCompleted: (() -> Unit)? = null

    val isRunning: Boolean get() = running
    val isPaused: Boolean get() = paused

    /** Arranca la síntesis desde cero (reinicia fases, envolvente y temporizador). */
    @Synchronized
    fun play() {
        if (running) {
            // Ya en marcha: tratar como reanudar si estaba en pausa.
            paused = false
            return
        }
        running = true
        paused = false
        stopRequested = false
        state = State.FADING_IN
        phaseLeft = 0.0
        phaseRight = 0.0
        phaseCarrier = 0.0
        phaseBeat = 0.0
        envGain = 0.0
        framesPlayed = 0L
        noiseGen = NoiseGenerator()

        val minBuffer = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferSize = maxOf(minBuffer, BLOCK_FRAMES * CHANNELS * 2 * 2)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
            .build()

        audioTrack = track
        track.play()

        renderThread = thread(name = "EteriaAudioEngine", priority = Thread.MAX_PRIORITY) {
            renderLoop(track)
        }
    }

    fun pause() {
        if (!running) return
        paused = true
        audioTrack?.pause()
    }

    fun resume() {
        if (!running) return
        paused = false
        audioTrack?.play()
    }

    /** Inicia el fundido de salida y detiene la reproducción al terminar. */
    fun stop() {
        if (!running) return
        stopRequested = true
        paused = false
        audioTrack?.play() // asegurar que el bucle sigue para hacer el fundido
    }

    /** Detiene de inmediato y libera recursos, sin fundido. */
    @Synchronized
    fun release() {
        running = false
        stopRequested = true
        renderThread?.let {
            if (it != Thread.currentThread()) {
                try {
                    it.join(500)
                } catch (_: InterruptedException) {
                }
            }
        }
        renderThread = null
        releaseTrack()
        state = State.STOPPED
    }

    private fun releaseTrack() {
        audioTrack?.let {
            try {
                it.pause()
                it.flush()
                it.stop()
            } catch (_: IllegalStateException) {
            }
            it.release()
        }
        audioTrack = null
    }

    private fun renderLoop(track: AudioTrack) {
        val buffer = ShortArray(BLOCK_FRAMES * CHANNELS)
        val twoPi = 2.0 * PI

        val totalFrames = if (durationMs > 0) durationMs * SAMPLE_RATE / 1000 else 0L
        var lastReportedSecond = -1L

        while (running) {
            if (paused) {
                Thread.sleep(20)
                continue
            }

            val fadeInFrames = (fadeInSeconds * SAMPLE_RATE).toLong().coerceAtLeast(1)
            val fadeOutFrames = (fadeOutSeconds * SAMPLE_RATE).toLong().coerceAtLeast(1)
            val envInStep = 1.0 / fadeInFrames
            val envOutStep = 1.0 / fadeOutFrames

            for (i in 0 until BLOCK_FRAMES) {
                // ----- Envolvente de fundido -----
                val timeToEnd = if (totalFrames > 0) totalFrames - framesPlayed else Long.MAX_VALUE
                if (stopRequested || (totalFrames > 0 && timeToEnd <= fadeOutFrames)) {
                    state = State.FADING_OUT
                    envGain -= envOutStep
                    if (envGain <= 0.0) {
                        envGain = 0.0
                        finishFromLoop(buffer, i)
                        return
                    }
                } else if (envGain < 1.0) {
                    state = State.FADING_IN
                    envGain += envInStep
                    if (envGain >= 1.0) {
                        envGain = 1.0
                        state = State.SUSTAIN
                    }
                } else {
                    state = State.SUSTAIN
                }

                val gain = envGain * masterVolume

                // ----- Tono principal -----
                var left: Double
                var right: Double
                when (mode) {
                    Mode.BINAURAL -> {
                        // Cada oído recibe una portadora distinta; el cerebro
                        // percibe la diferencia (beatHz) como batido.
                        left = sin(phaseLeft)
                        right = sin(phaseRight)
                        phaseLeft += twoPi * carrierHz / SAMPLE_RATE
                        phaseRight += twoPi * (carrierHz + beatHz) / SAMPLE_RATE
                        if (phaseLeft > twoPi) phaseLeft -= twoPi
                        if (phaseRight > twoPi) phaseRight -= twoPi
                    }
                    Mode.ISOCHRONIC -> {
                        // Una sola portadora con modulación de amplitud (encendido
                        // y apagado suave) a la frecuencia objetivo. El coseno
                        // elevado evita clics en cada pulso.
                        val carrier = sin(phaseCarrier)
                        val ampMod = 0.5 - 0.5 * cos(phaseBeat)
                        val sample = carrier * ampMod
                        left = sample
                        right = sample
                        phaseCarrier += twoPi * carrierHz / SAMPLE_RATE
                        phaseBeat += twoPi * beatHz / SAMPLE_RATE
                        if (phaseCarrier > twoPi) phaseCarrier -= twoPi
                        if (phaseBeat > twoPi) phaseBeat -= twoPi
                    }
                }

                // ----- Capa de ruido -----
                if (noiseType != NoiseType.NONE && noiseVolume > 0f) {
                    val n = when (noiseType) {
                        NoiseType.PINK -> noiseGen.nextPink()
                        NoiseType.BROWN -> noiseGen.nextBrown()
                        NoiseType.NONE -> 0f
                    }.toDouble() * noiseVolume
                    left += n
                    right += n
                }

                // ----- Capa ambiental -----
                if (ambientType != AmbientType.NONE && ambientVolume > 0f) {
                    val a = when (ambientType) {
                        AmbientType.OCEAN -> noiseGen.nextOcean(SAMPLE_RATE)
                        AmbientType.RAIN -> noiseGen.nextRain(SAMPLE_RATE)
                        AmbientType.WIND -> noiseGen.nextWind(SAMPLE_RATE)
                        AmbientType.STREAM -> noiseGen.nextStream(SAMPLE_RATE)
                        AmbientType.FIRE -> noiseGen.nextFire(SAMPLE_RATE)
                        AmbientType.NIGHT -> noiseGen.nextNight(SAMPLE_RATE)
                        AmbientType.HEARTBEAT -> noiseGen.nextHeartbeat(SAMPLE_RATE)
                        AmbientType.NONE -> 0f
                    }.toDouble() * ambientVolume
                    left += a
                    right += a
                }

                // Mezcla, ganancia y conversión a 16 bits con recorte suave.
                val l = (left * 0.6 * gain).coerceIn(-1.0, 1.0)
                val r = (right * 0.6 * gain).coerceIn(-1.0, 1.0)
                buffer[i * 2] = (l * Short.MAX_VALUE).toInt().toShort()
                buffer[i * 2 + 1] = (r * Short.MAX_VALUE).toInt().toShort()

                framesPlayed++
            }

            track.write(buffer, 0, buffer.size)

            // Reporte de progreso una vez por segundo.
            val elapsedSec = framesPlayed / SAMPLE_RATE
            if (elapsedSec != lastReportedSecond) {
                lastReportedSecond = elapsedSec
                onProgress?.invoke(framesPlayed * 1000 / SAMPLE_RATE, durationMs)
            }
        }
    }

    private fun finishFromLoop(buffer: ShortArray, fromIndex: Int) {
        // Rellenar de silencio el resto del bloque y enviarlo para un cierre limpio.
        for (j in fromIndex until BLOCK_FRAMES) {
            buffer[j * 2] = 0
            buffer[j * 2 + 1] = 0
        }
        audioTrack?.write(buffer, 0, buffer.size)
        running = false
        state = State.STOPPED
        releaseTrack()
        onCompleted?.invoke()
    }
}
