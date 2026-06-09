package com.eteria.gateway.data

import com.eteria.gateway.audio.AudioEngine

/**
 * Catálogo de presets de frecuencia. Datos estáticos en memoria; no requiere
 * conexión ni almacenamiento. Las descripciones separan lo verificable de lo
 * meramente experiencial descrito por el material Gateway.
 */
object PresetRepository {

    const val GATEWAY_WARNING: String =
        "Estado descrito en el material Monroe/Gateway. Carácter experimental y " +
            "exploratorio. No existe validación científica de efectos de salida del " +
            "cuerpo, percepción remota ni fenómenos paranormales. Usar con fines de " +
            "exploración personal y relajación."

    val presets: List<Preset> = listOf(
        // ---------------- Bandas cerebrales estándar ----------------
        Preset(
            id = "delta",
            name = "Delta",
            band = "Delta",
            beatHz = 2.0,
            carrierHz = 100.0,
            recommendedMode = AudioEngine.Mode.BINAURAL,
            category = PresetCategory.BRAINWAVE,
            description = "Sueño profundo y recuperación. Es la frecuencia más lenta, " +
                "asociada al descanso reparador y a la regeneración física. Útil para " +
                "acompañar la conciliación del sueño.",
            safetyNote = "Pensado para usar tumbado y sin necesidad de mantenerte despierto."
        ),
        Preset(
            id = "theta",
            name = "Theta",
            band = "Theta",
            beatHz = 6.0,
            carrierHz = 120.0,
            recommendedMode = AudioEngine.Mode.BINAURAL,
            category = PresetCategory.BRAINWAVE,
            description = "Meditación profunda, somnolencia, creatividad e imaginería. " +
                "El documento la vincula al estado entre vigilia y sueño y a la fase " +
                "inicial de los estados expandidos."
        ),
        Preset(
            id = "alfa",
            name = "Alfa",
            band = "Alfa",
            beatHz = 10.0,
            carrierHz = 150.0,
            recommendedMode = AudioEngine.Mode.BINAURAL,
            category = PresetCategory.BRAINWAVE,
            description = "Relajación despierta, calma mental y reducción de estrés. " +
                "Es el estado típico de ojos cerrados sin tensión. La evidencia sobre " +
                "efectos de relajación con batidos binaurales es parcial pero medible."
        ),
        Preset(
            id = "beta",
            name = "Beta",
            band = "Beta",
            beatHz = 18.0,
            carrierHz = 200.0,
            recommendedMode = AudioEngine.Mode.ISOCHRONIC,
            category = PresetCategory.BRAINWAVE,
            description = "Alerta, concentración y actividad cognitiva. Útil para enfoque " +
                "y estudio. Suele percibirse mejor en modo isocrónico."
        ),
        Preset(
            id = "gamma",
            name = "Gamma",
            band = "Gamma",
            beatHz = 40.0,
            carrierHz = 220.0,
            recommendedMode = AudioEngine.Mode.ISOCHRONIC,
            category = PresetCategory.BRAINWAVE,
            description = "Procesamiento cognitivo de alto nivel y atención intensa. " +
                "Asociada a estados de insight. Frecuencia rápida; el modo isocrónico " +
                "reproduce el pulso con más claridad."
        ),

        // ---------------- Resonancia terrestre ----------------
        Preset(
            id = "schumann",
            name = "Resonancia Schumann",
            band = "Theta / 7.83 Hz",
            beatHz = 7.83,
            carrierHz = 130.0,
            recommendedMode = AudioEngine.Mode.BINAURAL,
            category = PresetCategory.EARTH,
            description = "Frecuencia de resonancia de la cavidad ionosférica terrestre " +
                "(~7.83 Hz). El documento describe el cuerpo entrando en consonancia con " +
                "el campo de la Tierra alrededor de 7 a 7.5 Hz. Aquí se reproduce como un " +
                "batido en la banda theta."
        ),

        // ---------------- Estados Gateway ----------------
        Preset(
            id = "focus10",
            name = "Focus 10",
            band = "Frontera theta-delta",
            beatHz = 4.0,
            carrierHz = 100.0,
            recommendedMode = AudioEngine.Mode.BINAURAL,
            category = PresetCategory.GATEWAY,
            description = "\"Cuerpo dormido, mente despierta\". Frontera theta-delta. El " +
                "documento lo describe como cuerpo en reposo profundo con la mente alerta. " +
                "Se recomienda combinar con ruido rosa de fondo.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "focus12",
            name = "Focus 12",
            band = "Theta",
            beatHz = 5.5,
            carrierHz = 120.0,
            recommendedMode = AudioEngine.Mode.BINAURAL,
            category = PresetCategory.GATEWAY,
            description = "\"Conciencia expandida\". Estado de atención expandida sobre el " +
                "que el material aplica las técnicas de la fase intermedia.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "focus15_21",
            name = "Focus 15 y 21",
            band = "Theta sobre portadora alta",
            beatHz = 4.5,
            carrierHz = 2877.3,
            recommendedMode = AudioEngine.Mode.BINAURAL,
            category = PresetCategory.GATEWAY,
            description = "Estados profundos y experiencia extracorporal según el material. " +
                "El documento cita a Bob Monroe afirmando que la cinta para facilitar el " +
                "estado extracorporal emplea una señal cercana a 2877.3 ciclos por segundo. " +
                "Se implementa como portadora alta con un batido theta. Carácter " +
                "estrictamente experimental: la portadora alta puede resultar aguda, " +
                "ajusta el volumen con cuidado.",
            safetyNote = "Portadora muy aguda (2877.3 Hz). Empieza con el volumen bajo.",
            isGatewayExperimental = true
        )
    )

    fun byId(id: String): Preset? = presets.firstOrNull { it.id == id }

    fun byCategory(): Map<PresetCategory, List<Preset>> =
        presets.groupBy { it.category }
}
