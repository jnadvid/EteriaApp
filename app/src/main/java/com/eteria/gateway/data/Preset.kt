package com.eteria.gateway.data

import com.eteria.gateway.audio.AudioEngine

/** Categoría a la que pertenece un preset, para agruparlos en la lista. */
enum class PresetCategory(val displayName: String, val tagline: String) {
    SESSION("Sesiones", "Programas listos para usar, con duración y ambiente sugeridos"),
    BRAINWAVE("Bandas cerebrales", "Las frecuencias EEG clásicas, de delta a gamma"),
    EARTH("Resonancia terrestre", "Schumann, sus armónicos y el tono OM"),
    SOLFEGGIO("Frecuencias Solfeggio", "La escala tradicional de 174 a 963 Hz"),
    CHAKRA("Chakras", "Afinación planetaria de los siete centros"),
    GATEWAY("Estados Gateway", "Los niveles Focus del documento Monroe"),
    PARANORMAL("Paranormal y psíquico", "Exploración experiencial sin validación científica")
}

/**
 * Definición de un preset de estimulación.
 *
 * @param id identificador estable usado en navegación.
 * @param name nombre mostrado.
 * @param band banda cerebral o etiqueta corta.
 * @param beatHz frecuencia del batido (objetivo cerebral) en Hz.
 * @param carrierHz frecuencia portadora sugerida en Hz.
 * @param recommendedMode modo de síntesis recomendado.
 * @param description qué estimula y cómo (texto honesto y descriptivo).
 * @param safetyNote nota adicional de seguridad/encuadre, null si no aplica.
 * @param isGatewayExperimental marca los estados sin validación científica.
 * @param suggestedNoise capa de ruido precargada al abrir el reproductor.
 * @param suggestedAmbient sonido ambiental precargado al abrir el reproductor.
 * @param suggestedDurationMin duración sugerida en minutos (0 = sin límite).
 */
data class Preset(
    val id: String,
    val name: String,
    val band: String,
    val beatHz: Double,
    val carrierHz: Double,
    val recommendedMode: AudioEngine.Mode,
    val category: PresetCategory,
    val description: String,
    val safetyNote: String? = null,
    val isGatewayExperimental: Boolean = false,
    val suggestedNoise: AudioEngine.NoiseType = AudioEngine.NoiseType.NONE,
    val suggestedAmbient: AudioEngine.AmbientType = AudioEngine.AmbientType.NONE,
    val suggestedDurationMin: Int = 0
)
