package com.eteria.gateway.audio

import kotlin.math.cos
import kotlin.random.Random

/**
 * Generador de ruido por software.
 *
 * El documento Gateway describe el uso de ruido y de un sonido de mar de fondo
 * para enmascarar las frecuencias portadoras y suavizar la percepción del batido.
 * Aquí se sintetizan ruido rosa, ruido marrón y un lecho de "oleaje" sin usar
 * archivos pregrabados.
 *
 * Todos los métodos devuelven una muestra mono normalizada aproximadamente
 * en el rango [-1, 1] y mantienen estado interno entre llamadas, por lo que la
 * instancia no es segura para uso concurrente: debe llamarse desde un único hilo.
 */
class NoiseGenerator(seed: Long = System.nanoTime()) {

    private val random = Random(seed)

    // --- Estado para ruido rosa (filtro de Paul Kellet) ---
    private var b0 = 0.0
    private var b1 = 0.0
    private var b2 = 0.0
    private var b3 = 0.0
    private var b4 = 0.0
    private var b5 = 0.0
    private var b6 = 0.0

    // --- Estado para ruido marrón (integración de ruido blanco) ---
    private var lastBrown = 0.0

    // --- Estado para el oleaje ---
    private var oceanLowpass = 0.0
    private var swellPhase = 0.0

    private fun white(): Double = random.nextDouble(-1.0, 1.0)

    /** Ruido rosa: densidad espectral que decae 3 dB por octava. Sonido "suave". */
    fun nextPink(): Float {
        val w = white()
        b0 = 0.99886 * b0 + w * 0.0555179
        b1 = 0.99332 * b1 + w * 0.0750759
        b2 = 0.96900 * b2 + w * 0.1538520
        b3 = 0.86650 * b3 + w * 0.3104856
        b4 = 0.55000 * b4 + w * 0.5329522
        b5 = -0.7616 * b5 - w * 0.0168980
        val pink = b0 + b1 + b2 + b3 + b4 + b5 + b6 + w * 0.5362
        b6 = w * 0.115926
        // El factor 0.11 lleva la salida a un rango cómodo cercano a [-1, 1].
        return (pink * 0.11).toFloat().coerceIn(-1f, 1f)
    }

    /** Ruido marrón (browniano): decae 6 dB por octava. Sonido grave, tipo "cascada". */
    fun nextBrown(): Float {
        val w = white()
        lastBrown += w * 0.02
        // Mantener acotado para evitar deriva de continua.
        if (lastBrown > 1.0) lastBrown = 1.0
        if (lastBrown < -1.0) lastBrown = -1.0
        return (lastBrown * 3.5).toFloat().coerceIn(-1f, 1f)
    }

    /**
     * Oleaje sintético: ruido marrón filtrado paso bajo y modulado por una
     * envolvente lenta (el "vaivén" de las olas). [swellHz] controla cada cuánto
     * sube y baja la ola.
     */
    fun nextOcean(sampleRate: Int, swellHz: Double = 0.09): Float {
        val brown = nextBrown().toDouble()
        // Filtro paso bajo de un polo para oscurecer el ruido (espuma del mar).
        oceanLowpass += 0.05 * (brown - oceanLowpass)
        swellPhase += 2.0 * Math.PI * swellHz / sampleRate
        if (swellPhase > 2.0 * Math.PI) swellPhase -= 2.0 * Math.PI
        val swell = 0.5 - 0.5 * cos(swellPhase) // 0..1, vaivén suave
        return (oceanLowpass * swell * 1.4).toFloat().coerceIn(-1f, 1f)
    }
}
