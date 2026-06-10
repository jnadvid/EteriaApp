package com.eteria.gateway.audio

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generador de ruido y sonidos ambientales por software.
 *
 * El documento Gateway describe el uso de ruido y de un sonido de mar de fondo
 * para enmascarar las frecuencias portadoras y suavizar la percepción del
 * batido. Aquí se sintetizan, sin archivos pregrabados: ruido rosa y marrón,
 * y un conjunto de lechos ambientales (oleaje, lluvia, viento, arroyo,
 * hoguera, noche y latido cardíaco) construidos a partir de ruido filtrado,
 * envolventes lentas y eventos aleatorios.
 *
 * Todos los métodos devuelven una muestra mono normalizada aproximadamente en
 * el rango [-1, 1] y mantienen estado interno entre llamadas, por lo que la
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

    // --- Estado para los lechos ambientales ---
    private var oceanLowpass = 0.0
    private var swellPhase = 0.0

    private var rainLowpass = 0.0
    private var dropEnv = 0.0

    private var windLp1 = 0.0
    private var windLp2 = 0.0
    private var gust = 0.5
    private var gustTarget = 0.5

    private var streamHpIn = 0.0
    private var streamHpOut = 0.0
    private var burblePhase = 0.0

    private var fireLowpass = 0.0
    private var crackleEnv = 0.0

    private var cricketPhase = 0.0
    private var trillPhase = 0.0
    private var chirpEnv = 0.0
    private var chirpTimer = 0

    private var heartTimer = 0
    private var dubCountdown = -1
    private var thumpEnv = 0.0
    private var thumpPhase = 0.0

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
     * Oleaje: ruido marrón oscurecido por un paso bajo y modulado por una
     * envolvente lenta, el "vaivén" de las olas. [swellHz] controla cada cuánto
     * sube y baja la ola.
     */
    fun nextOcean(sampleRate: Int, swellHz: Double = 0.09): Float {
        val brown = nextBrown().toDouble()
        oceanLowpass += 0.05 * (brown - oceanLowpass)
        swellPhase += 2.0 * PI * swellHz / sampleRate
        if (swellPhase > 2.0 * PI) swellPhase -= 2.0 * PI
        val swell = 0.5 - 0.5 * cos(swellPhase) // 0..1, vaivén suave
        return (oceanLowpass * swell * 1.4).toFloat().coerceIn(-1f, 1f)
    }

    /**
     * Lluvia: un "shhh" continuo de ruido blanco suavizado más gotas
     * individuales, simuladas como micro-ráfagas brillantes que decaen en
     * pocos milisegundos.
     */
    fun nextRain(sampleRate: Int): Float {
        rainLowpass += 0.18 * (white() - rainLowpass)
        // Unas 30 gotas audibles por segundo, de intensidad aleatoria.
        if (random.nextDouble() < 30.0 / sampleRate) {
            dropEnv = 0.4 + random.nextDouble() * 0.6
        }
        dropEnv *= 0.995
        val drop = white() * dropEnv * 0.5
        return ((rainLowpass * 1.7 + drop)).toFloat().coerceIn(-1f, 1f)
    }

    /**
     * Viento: ruido doblemente filtrado (soplo grave) cuya intensidad sigue
     * ráfagas aleatorias que crecen y amainan despacio.
     */
    fun nextWind(sampleRate: Int): Float {
        val w = white()
        windLp1 += 0.04 * (w - windLp1)
        windLp2 += 0.04 * (windLp1 - windLp2)
        // De vez en cuando se fija una nueva intensidad objetivo de ráfaga.
        if (random.nextDouble() < 0.4 / sampleRate) {
            gustTarget = 0.25 + random.nextDouble() * 0.75
        }
        gust += (gustTarget - gust) * 0.00006 // aproximación lenta (~0.4 s)
        return (windLp2 * gust * 7.0).toFloat().coerceIn(-1f, 1f)
    }

    /**
     * Arroyo: ruido marrón aclarado con un paso alto (agua sobre piedras) y un
     * borboteo lento que ondula la intensidad de forma irregular.
     */
    fun nextStream(sampleRate: Int): Float {
        val b = nextBrown().toDouble()
        val hp = 0.95 * (streamHpOut + b - streamHpIn)
        streamHpIn = b
        streamHpOut = hp
        burblePhase += 2.0 * PI * 0.7 / sampleRate
        if (burblePhase > 2.0 * PI) burblePhase -= 2.0 * PI
        val burble = 0.75 + 0.25 * sin(burblePhase + 0.8 * sin(burblePhase * 3.1))
        return (hp * burble * 2.2).toFloat().coerceIn(-1f, 1f)
    }

    /**
     * Hoguera: rumor grave de las llamas (ruido marrón muy filtrado) más
     * chasquidos aleatorios de la madera, unos 8 por segundo.
     */
    fun nextFire(sampleRate: Int): Float {
        fireLowpass += 0.03 * (nextBrown().toDouble() - fireLowpass)
        if (random.nextDouble() < 8.0 / sampleRate) {
            crackleEnv = 0.5 + random.nextDouble() * 0.5
        }
        crackleEnv *= 0.990
        val crackle = white() * crackleEnv
        return ((fireLowpass * 2.6 + crackle * 0.6)).toFloat().coerceIn(-1f, 1f)
    }

    /**
     * Noche: fondo nocturno muy tenue con cantos de grillo, sintetizados como
     * tonos agudos (~4.2 kHz) trinados a ~28 Hz que aparecen a intervalos
     * irregulares.
     */
    fun nextNight(sampleRate: Int): Float {
        val base = nextBrown() * 0.18
        chirpTimer--
        if (chirpTimer <= 0) {
            chirpTimer = (sampleRate * (0.35 + random.nextDouble() * 0.6)).toInt()
            chirpEnv = 0.7
        }
        chirpEnv *= 0.99993
        cricketPhase += 2.0 * PI * 4200.0 / sampleRate
        if (cricketPhase > 2.0 * PI) cricketPhase -= 2.0 * PI
        trillPhase += 2.0 * PI * 28.0 / sampleRate
        if (trillPhase > 2.0 * PI) trillPhase -= 2.0 * PI
        val trill = 0.5 + 0.5 * sin(trillPhase)
        val chirp = sin(cricketPhase) * chirpEnv * trill * 0.30
        return (base + chirp).toFloat().coerceIn(-1f, 1f)
    }

    /**
     * Latido cardíaco en reposo (~57 ppm): el clásico "lub-dub", dos golpes
     * graves (~48 Hz) con envolvente decreciente, el segundo más débil.
     */
    fun nextHeartbeat(sampleRate: Int): Float {
        heartTimer--
        if (heartTimer <= 0) {
            heartTimer = (sampleRate * 1.05).toInt() // ~57 ppm
            thumpEnv = 1.0
            dubCountdown = (sampleRate * 0.22).toInt()
        }
        if (dubCountdown > 0) {
            dubCountdown--
            if (dubCountdown == 0) thumpEnv = 0.65
        }
        thumpEnv *= 0.99965
        thumpPhase += 2.0 * PI * 48.0 / sampleRate
        if (thumpPhase > 2.0 * PI) thumpPhase -= 2.0 * PI
        return (sin(thumpPhase) * thumpEnv).toFloat().coerceIn(-1f, 1f)
    }
}
