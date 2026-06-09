package com.eteria.gateway.data

import com.eteria.gateway.audio.AudioEngine

/**
 * Catálogo de presets de frecuencia. Datos estáticos en memoria; no requiere
 * conexión ni almacenamiento. Las descripciones separan lo verificable de lo
 * meramente experiencial descrito por el material Gateway o por las comunidades
 * de sonido y espiritualidad.
 */
object PresetRepository {

    /** Aviso específico para los estados descritos en el material Monroe/Gateway. */
    const val GATEWAY_WARNING: String =
        "Estado descrito en el material Monroe/Gateway. Carácter experimental y " +
            "exploratorio. No existe validación científica de efectos de salida del " +
            "cuerpo, percepción remota ni fenómenos paranormales. Usar con fines de " +
            "exploración personal y relajación."

    /** Aviso general para frecuencias paranormales, solfeggio y chakras. */
    const val PARANORMAL_WARNING: String =
        "Frecuencia popularizada en comunidades de sonido y espiritualidad. No existe " +
            "evidencia científica de efectos paranormales, de curación, de activación " +
            "energética ni de fenómenos psíquicos. Lo único medible es la generación del " +
            "tono y el arrastre de frecuencia. Úsala como apoyo para la relajación y la " +
            "exploración personal, nunca como un resultado garantizado ni como sustituto " +
            "de atención médica o psicológica."

    /** Devuelve el aviso experimental aplicable a un preset, o null si no procede. */
    fun warningFor(preset: Preset): String? = when {
        !preset.isGatewayExperimental -> null
        preset.category == PresetCategory.GATEWAY -> GATEWAY_WARNING
        else -> PARANORMAL_WARNING
    }

    private val BINAURAL = AudioEngine.Mode.BINAURAL
    private val ISOCHRONIC = AudioEngine.Mode.ISOCHRONIC

    val presets: List<Preset> = listOf(
        // ==================== Bandas cerebrales estándar ====================
        Preset(
            id = "delta_deep", name = "Delta profundo", band = "Delta · 1 Hz",
            beatHz = 1.0, carrierHz = 90.0, recommendedMode = BINAURAL,
            category = PresetCategory.BRAINWAVE,
            description = "La frecuencia más lenta que se usa habitualmente. Asociada al " +
                "sueño sin sueños más profundo y a la recuperación física. Para usar tumbado.",
            safetyNote = "Pensado para dormir; no lo uses si necesitas mantenerte despierto."
        ),
        Preset(
            id = "delta", name = "Delta", band = "Delta · 2 Hz",
            beatHz = 2.0, carrierHz = 100.0, recommendedMode = BINAURAL,
            category = PresetCategory.BRAINWAVE,
            description = "Sueño profundo y recuperación. Asociada al descanso reparador y " +
                "a la regeneración física. Útil para acompañar la conciliación del sueño.",
            safetyNote = "Pensado para usar tumbado y sin necesidad de mantenerte despierto."
        ),
        Preset(
            id = "delta_theta", name = "Delta-Theta", band = "Frontera · 3.5 Hz",
            beatHz = 3.5, carrierHz = 110.0, recommendedMode = BINAURAL,
            category = PresetCategory.BRAINWAVE,
            description = "Transición entre el sueño profundo y la ensoñación. Relajación " +
                "muy honda manteniendo un hilo de conciencia."
        ),
        Preset(
            id = "theta_low", name = "Theta bajo", band = "Theta · 4.5 Hz",
            beatHz = 4.5, carrierHz = 110.0, recommendedMode = BINAURAL,
            category = PresetCategory.BRAINWAVE,
            description = "Meditación profunda y somnolencia. Estado hipnagógico, en el " +
                "borde entre la vigilia y el sueño."
        ),
        Preset(
            id = "theta", name = "Theta", band = "Theta · 6 Hz",
            beatHz = 6.0, carrierHz = 120.0, recommendedMode = BINAURAL,
            category = PresetCategory.BRAINWAVE,
            description = "Meditación profunda, somnolencia, creatividad e imaginería. El " +
                "documento la vincula al estado entre vigilia y sueño y a la fase inicial " +
                "de los estados expandidos."
        ),
        Preset(
            id = "theta_high", name = "Theta alto", band = "Theta · 7 Hz",
            beatHz = 7.0, carrierHz = 125.0, recommendedMode = BINAURAL,
            category = PresetCategory.BRAINWAVE,
            description = "Meditación con cierta lucidez, visualización e introspección. " +
                "Cercano a la resonancia Schumann."
        ),
        Preset(
            id = "alpha_low", name = "Alfa bajo", band = "Alfa · 8 Hz",
            beatHz = 8.0, carrierHz = 140.0, recommendedMode = BINAURAL,
            category = PresetCategory.BRAINWAVE,
            description = "Relajación profunda manteniéndote despierto. Puente hacia la " +
                "meditación, calma y receptividad."
        ),
        Preset(
            id = "alfa", name = "Alfa", band = "Alfa · 10 Hz",
            beatHz = 10.0, carrierHz = 150.0, recommendedMode = BINAURAL,
            category = PresetCategory.BRAINWAVE,
            description = "Relajación despierta, calma mental y reducción de estrés. Es el " +
                "estado típico de ojos cerrados sin tensión. La evidencia sobre efectos de " +
                "relajación con batidos binaurales es parcial pero medible."
        ),
        Preset(
            id = "smr", name = "SMR (ritmo sensoriomotor)", band = "Beta bajo · 12.5 Hz",
            beatHz = 12.5, carrierHz = 160.0, recommendedMode = ISOCHRONIC,
            category = PresetCategory.BRAINWAVE,
            description = "Calma alerta: relajado pero atento. Asociado a un estado de foco " +
                "tranquilo, útil para estudiar sin tensión."
        ),
        Preset(
            id = "beta_low", name = "Beta bajo", band = "Beta · 15 Hz",
            beatHz = 15.0, carrierHz = 180.0, recommendedMode = ISOCHRONIC,
            category = PresetCategory.BRAINWAVE,
            description = "Atención sostenida y pensamiento activo sin sobreactivación. " +
                "Bueno para tareas concentradas."
        ),
        Preset(
            id = "beta", name = "Beta", band = "Beta · 18 Hz",
            beatHz = 18.0, carrierHz = 200.0, recommendedMode = ISOCHRONIC,
            category = PresetCategory.BRAINWAVE,
            description = "Alerta, concentración y actividad cognitiva. Útil para enfoque y " +
                "estudio. Suele percibirse mejor en modo isocrónico."
        ),
        Preset(
            id = "beta_high", name = "Beta alto", band = "Beta · 25 Hz",
            beatHz = 25.0, carrierHz = 210.0, recommendedMode = ISOCHRONIC,
            category = PresetCategory.BRAINWAVE,
            description = "Activación elevada, energía y vigilancia. Para momentos de máximo " +
                "rendimiento puntual.",
            safetyNote = "Frecuencia muy activadora; evítala si buscas relajarte o antes de dormir."
        ),
        Preset(
            id = "gamma", name = "Gamma", band = "Gamma · 40 Hz",
            beatHz = 40.0, carrierHz = 220.0, recommendedMode = ISOCHRONIC,
            category = PresetCategory.BRAINWAVE,
            description = "Procesamiento cognitivo de alto nivel y atención intensa. Asociada " +
                "a estados de insight. El modo isocrónico reproduce el pulso con más claridad."
        ),
        Preset(
            id = "gamma_high", name = "Gamma alto", band = "Gamma · 50 Hz",
            beatHz = 50.0, carrierHz = 240.0, recommendedMode = ISOCHRONIC,
            category = PresetCategory.BRAINWAVE,
            description = "Banda gamma superior, vinculada a integración perceptiva y " +
                "estados de gran lucidez en la literatura experimental."
        ),

        // ==================== Resonancia terrestre ====================
        Preset(
            id = "schumann", name = "Resonancia Schumann", band = "7.83 Hz",
            beatHz = 7.83, carrierHz = 130.0, recommendedMode = BINAURAL,
            category = PresetCategory.EARTH,
            description = "Frecuencia de resonancia fundamental de la cavidad ionosférica " +
                "terrestre (~7.83 Hz). El documento describe el cuerpo entrando en " +
                "consonancia con el campo de la Tierra alrededor de 7 a 7.5 Hz."
        ),
        Preset(
            id = "schumann_h2", name = "Schumann · 2º armónico", band = "14.3 Hz",
            beatHz = 14.3, carrierHz = 150.0, recommendedMode = BINAURAL,
            category = PresetCategory.EARTH,
            description = "Segundo modo de resonancia de la cavidad Tierra-ionosfera. Cae en " +
                "la banda beta baja: relajado y a la vez atento."
        ),
        Preset(
            id = "schumann_h3", name = "Schumann · 3er armónico", band = "20.8 Hz",
            beatHz = 20.8, carrierHz = 190.0, recommendedMode = ISOCHRONIC,
            category = PresetCategory.EARTH,
            description = "Tercer armónico Schumann, en banda beta. Activación moderada."
        ),
        Preset(
            id = "schumann_h4", name = "Schumann · 4º armónico", band = "27.3 Hz",
            beatHz = 27.3, carrierHz = 200.0, recommendedMode = ISOCHRONIC,
            category = PresetCategory.EARTH,
            description = "Cuarto armónico Schumann. Banda beta alta, energía y alerta."
        ),
        Preset(
            id = "schumann_h5", name = "Schumann · 5º armónico", band = "33.8 Hz",
            beatHz = 33.8, carrierHz = 220.0, recommendedMode = ISOCHRONIC,
            category = PresetCategory.EARTH,
            description = "Quinto armónico Schumann, ya en el umbral de la banda gamma."
        ),
        Preset(
            id = "om", name = "Frecuencia OM", band = "Portadora 136.1 Hz",
            beatHz = 7.83, carrierHz = 136.1, recommendedMode = BINAURAL,
            category = PresetCategory.EARTH,
            description = "El tono de 136.1 Hz se asocia tradicionalmente al \"OM\" y al " +
                "periodo orbital de la Tierra. Aquí se usa como portadora con un batido " +
                "Schumann. La portadora es el tono que oirás; el batido aporta el arrastre."
        ),

        // ==================== Frecuencias Solfeggio ====================
        Preset(
            id = "sol_174", name = "174 Hz", band = "Solfeggio",
            beatHz = 7.83, carrierHz = 174.0, recommendedMode = BINAURAL,
            category = PresetCategory.SOLFEGGIO,
            description = "Asociada popularmente al alivio del dolor y a una sensación de " +
                "seguridad. La frecuencia es la portadora; el batido añade arrastre suave.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "sol_285", name = "285 Hz", band = "Solfeggio",
            beatHz = 7.83, carrierHz = 285.0, recommendedMode = BINAURAL,
            category = PresetCategory.SOLFEGGIO,
            description = "Vinculada en la tradición a la regeneración de tejidos y a la " +
                "vitalidad.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "sol_396", name = "396 Hz", band = "Solfeggio",
            beatHz = 7.83, carrierHz = 396.0, recommendedMode = BINAURAL,
            category = PresetCategory.SOLFEGGIO,
            description = "\"Liberar el miedo y la culpa\". Una de las frecuencias Solfeggio " +
                "más citadas para soltar bloqueos emocionales.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "sol_417", name = "417 Hz", band = "Solfeggio",
            beatHz = 7.83, carrierHz = 417.0, recommendedMode = BINAURAL,
            category = PresetCategory.SOLFEGGIO,
            description = "\"Facilitar el cambio\" y deshacer situaciones estancadas, según " +
                "la tradición Solfeggio.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "sol_528", name = "528 Hz", band = "Solfeggio · \"frecuencia del amor\"",
            beatHz = 7.83, carrierHz = 528.0, recommendedMode = BINAURAL,
            category = PresetCategory.SOLFEGGIO,
            description = "La más popular: asociada a la transformación, la reparación del " +
                "ADN y el amor. No hay base científica para esos efectos, pero es un tono " +
                "agradable para meditar.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "sol_639", name = "639 Hz", band = "Solfeggio",
            beatHz = 7.83, carrierHz = 639.0, recommendedMode = BINAURAL,
            category = PresetCategory.SOLFEGGIO,
            description = "Asociada a las relaciones, la armonía y la conexión con los demás.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "sol_741", name = "741 Hz", band = "Solfeggio",
            beatHz = 7.83, carrierHz = 741.0, recommendedMode = BINAURAL,
            category = PresetCategory.SOLFEGGIO,
            description = "Vinculada a la expresión, la limpieza y la resolución de problemas.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "sol_852", name = "852 Hz", band = "Solfeggio · tercer ojo",
            beatHz = 7.83, carrierHz = 852.0, recommendedMode = BINAURAL,
            category = PresetCategory.SOLFEGGIO,
            description = "Asociada al retorno al orden espiritual y a despertar la intuición.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "sol_963", name = "963 Hz", band = "Solfeggio · \"frecuencia divina\"",
            beatHz = 7.83, carrierHz = 963.0, recommendedMode = BINAURAL,
            category = PresetCategory.SOLFEGGIO,
            description = "La más alta de la escala Solfeggio, ligada a la conexión con la " +
                "conciencia superior y la glándula pineal.",
            safetyNote = "Portadora aguda (963 Hz). Empieza con el volumen bajo.",
            isGatewayExperimental = true
        ),

        // ==================== Chakras (afinación planetaria/OM) ====================
        Preset(
            id = "chakra_root", name = "Raíz · Muladhara", band = "Portadora 194.18 Hz",
            beatHz = 7.83, carrierHz = 194.18, recommendedMode = BINAURAL,
            category = PresetCategory.CHAKRA,
            description = "Chakra raíz: arraigo, seguridad y supervivencia. Afinación " +
                "planetaria (día sideral de la Tierra).",
            isGatewayExperimental = true
        ),
        Preset(
            id = "chakra_sacral", name = "Sacro · Svadhisthana", band = "Portadora 210.42 Hz",
            beatHz = 7.83, carrierHz = 210.42, recommendedMode = BINAURAL,
            category = PresetCategory.CHAKRA,
            description = "Chakra sacro: emociones, creatividad y placer. Afinación basada " +
                "en el ciclo sinódico de la Luna.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "chakra_solar", name = "Plexo solar · Manipura", band = "Portadora 126.22 Hz",
            beatHz = 7.83, carrierHz = 126.22, recommendedMode = BINAURAL,
            category = PresetCategory.CHAKRA,
            description = "Chakra del plexo solar: voluntad, poder personal y autoestima. " +
                "Afinación basada en el tono del Sol.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "chakra_heart", name = "Corazón · Anahata", band = "Portadora 136.1 Hz",
            beatHz = 7.83, carrierHz = 136.1, recommendedMode = BINAURAL,
            category = PresetCategory.CHAKRA,
            description = "Chakra del corazón: amor, compasión y equilibrio. Coincide con la " +
                "frecuencia OM (año terrestre).",
            isGatewayExperimental = true
        ),
        Preset(
            id = "chakra_throat", name = "Garganta · Vishuddha", band = "Portadora 141.27 Hz",
            beatHz = 7.83, carrierHz = 141.27, recommendedMode = BINAURAL,
            category = PresetCategory.CHAKRA,
            description = "Chakra de la garganta: comunicación y expresión auténtica. " +
                "Afinación basada en el tono de Mercurio.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "chakra_thirdeye", name = "Tercer ojo · Ajna", band = "Portadora 221.23 Hz",
            beatHz = 7.83, carrierHz = 221.23, recommendedMode = BINAURAL,
            category = PresetCategory.CHAKRA,
            description = "Chakra del tercer ojo: intuición, visión interior y percepción. " +
                "Afinación basada en el tono de Venus.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "chakra_crown", name = "Corona · Sahasrara", band = "Portadora 172.06 Hz",
            beatHz = 7.83, carrierHz = 172.06, recommendedMode = BINAURAL,
            category = PresetCategory.CHAKRA,
            description = "Chakra corona: conexión espiritual y conciencia superior. " +
                "Afinación basada en el tono del año platónico.",
            isGatewayExperimental = true
        ),

        // ==================== Estados Gateway (Focus) ====================
        Preset(
            id = "focus10", name = "Focus 10", band = "Frontera theta-delta · 4 Hz",
            beatHz = 4.0, carrierHz = 100.0, recommendedMode = BINAURAL,
            category = PresetCategory.GATEWAY,
            description = "\"Cuerpo dormido, mente despierta\". Frontera theta-delta. El " +
                "documento lo describe como cuerpo en reposo profundo con la mente alerta. " +
                "Se recomienda combinar con ruido rosa de fondo.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "focus12", name = "Focus 12", band = "Theta · 5.5 Hz",
            beatHz = 5.5, carrierHz = 120.0, recommendedMode = BINAURAL,
            category = PresetCategory.GATEWAY,
            description = "\"Conciencia expandida\". Estado de atención expandida sobre el " +
                "que el material aplica las técnicas de la fase intermedia.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "focus15_21", name = "Focus 15 y 21", band = "Theta sobre portadora alta · 4.5 Hz",
            beatHz = 4.5, carrierHz = 2877.3, recommendedMode = BINAURAL,
            category = PresetCategory.GATEWAY,
            description = "Estados profundos y experiencia extracorporal según el material. " +
                "El documento cita a Bob Monroe afirmando que la cinta para facilitar el " +
                "estado extracorporal emplea una señal cercana a 2877.3 ciclos por segundo. " +
                "Se implementa como portadora alta con un batido theta.",
            safetyNote = "Portadora muy aguda (2877.3 Hz). Empieza con el volumen bajo.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "focus21", name = "Focus 21", band = "Theta · 4 Hz",
            beatHz = 4.0, carrierHz = 200.0, recommendedMode = BINAURAL,
            category = PresetCategory.GATEWAY,
            description = "\"El puente\". En el material Monroe es el borde entre la realidad " +
                "física y otras realidades, antesala de los estados Focus superiores.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "focus23", name = "Focus 23", band = "Delta-theta · 3.5 Hz",
            beatHz = 3.5, carrierHz = 150.0, recommendedMode = BINAURAL,
            category = PresetCategory.GATEWAY,
            description = "Primero de los \"estados más allá\" del material Monroe. Descrito " +
                "como un nivel de conciencia desligado del cuerpo y del tiempo físico.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "focus2426", name = "Focus 24-26", band = "Delta · 3 Hz",
            beatHz = 3.0, carrierHz = 140.0, recommendedMode = BINAURAL,
            category = PresetCategory.GATEWAY,
            description = "\"Bandas de creencia\" según el material Monroe: niveles asociados " +
                "a sistemas de creencias y estructuras de la conciencia.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "focus27", name = "Focus 27", band = "Delta · 2.5 Hz",
            beatHz = 2.5, carrierHz = 130.0, recommendedMode = BINAURAL,
            category = PresetCategory.GATEWAY,
            description = "\"El Parque\" o centro de recepción, el estado más profundo del " +
                "modelo Monroe. Estrictamente experiencial y simbólico.",
            isGatewayExperimental = true
        ),

        // ==================== Paranormal / exploración psíquica ====================
        Preset(
            id = "lucid", name = "Sueños lúcidos", band = "Theta · 4.5 Hz",
            beatHz = 4.5, carrierHz = 130.0, recommendedMode = BINAURAL,
            category = PresetCategory.PARANORMAL,
            description = "Pensada para favorecer la consciencia dentro del sueño. La banda " +
                "theta acompaña la fase de ensoñación; algunos combinan con una sesión " +
                "gamma (40 Hz) al despertar parcial.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "astral", name = "Proyección astral", band = "Theta · 6.3 Hz",
            beatHz = 6.3, carrierHz = 100.0, recommendedMode = BINAURAL,
            category = PresetCategory.PARANORMAL,
            description = "Asociada en las comunidades de exploración a la sensación de " +
                "\"salir del cuerpo\". Mantiene el cuerpo en reposo profundo con la mente " +
                "despierta. No hay evidencia de proyección real fuera de la experiencia subjetiva.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "remote_viewing", name = "Visión remota", band = "Theta-alfa · 7.5 Hz",
            beatHz = 7.5, carrierHz = 130.0, recommendedMode = BINAURAL,
            category = PresetCategory.PARANORMAL,
            description = "Inspirada en los protocolos de \"remote viewing\". Frecuencia de " +
                "calma receptiva en el borde theta-alfa. El fenómeno de percepción remota " +
                "no está validado científicamente.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "telepathy", name = "Telepatía", band = "Theta · 7 Hz",
            beatHz = 7.0, carrierHz = 120.0, recommendedMode = BINAURAL,
            category = PresetCategory.PARANORMAL,
            description = "Asociada por las comunidades de sonido a la conexión mente a mente. " +
                "Estado meditativo receptivo. No existe evidencia de transmisión de pensamiento.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "intuition", name = "Intuición / sexto sentido", band = "Alfa-theta · 8 Hz",
            beatHz = 8.0, carrierHz = 140.0, recommendedMode = BINAURAL,
            category = PresetCategory.PARANORMAL,
            description = "Estado de receptividad tranquila para \"escuchar la corazonada\". " +
                "Útil de forma realista para relajarte y reducir el ruido mental.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "third_eye", name = "Tercer ojo / pineal", band = "Portadora 936 Hz",
            beatHz = 7.83, carrierHz = 936.0, recommendedMode = BINAURAL,
            category = PresetCategory.PARANORMAL,
            description = "El tono de 936 Hz se asocia popularmente a la \"activación\" de la " +
                "glándula pineal y del tercer ojo. Portadora alta con batido Schumann.",
            safetyNote = "Portadora aguda (936 Hz). Empieza con el volumen bajo.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "kundalini", name = "Energía Kundalini", band = "Theta · 6.3 Hz",
            beatHz = 6.3, carrierHz = 120.0, recommendedMode = BINAURAL,
            category = PresetCategory.PARANORMAL,
            description = "Asociada al despertar de la energía kundalini a lo largo de la " +
                "columna. Estado meditativo profundo. Es una metáfora energética sin base física.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "manifest", name = "Manifestación / Ley de atracción", band = "Portadora 528 Hz",
            beatHz = 10.0, carrierHz = 528.0, recommendedMode = BINAURAL,
            category = PresetCategory.PARANORMAL,
            description = "Combina el tono Solfeggio 528 Hz con un batido alfa de visualización. " +
                "Pensada para acompañar prácticas de intención. El efecto realista es la " +
                "relajación y el foco, no una influencia mágica sobre la realidad.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "higher_self", name = "Conexión con el yo superior", band = "Portadora 963 Hz",
            beatHz = 5.5, carrierHz = 963.0, recommendedMode = BINAURAL,
            category = PresetCategory.PARANORMAL,
            description = "Tono Solfeggio 963 Hz con batido theta. Asociado a estados de " +
                "expansión y conexión con una conciencia más amplia.",
            safetyNote = "Portadora aguda (963 Hz). Empieza con el volumen bajo.",
            isGatewayExperimental = true
        ),
        Preset(
            id = "past_lives", name = "Regresión / vidas pasadas", band = "Theta · 4 Hz",
            beatHz = 4.0, carrierHz = 110.0, recommendedMode = BINAURAL,
            category = PresetCategory.PARANORMAL,
            description = "Estado theta profundo usado en prácticas de regresión guiada. " +
                "Las imágenes que surjan son material mental subjetivo, no recuerdos verificables.",
            isGatewayExperimental = true
        )
    )

    fun byId(id: String): Preset? = presets.firstOrNull { it.id == id }

    fun byCategory(): Map<PresetCategory, List<Preset>> =
        presets.groupBy { it.category }
}
