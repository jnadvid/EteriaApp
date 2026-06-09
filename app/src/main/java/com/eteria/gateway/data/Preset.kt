package com.eteria.gateway.data

import com.eteria.gateway.audio.AudioEngine

/** Categoría a la que pertenece un preset, para agruparlos en la lista. */
enum class PresetCategory(val displayName: String) {
    BRAINWAVE("Bandas cerebrales"),
    EARTH("Resonancia terrestre"),
    SOLFEGGIO("Frecuencias Solfeggio"),
    CHAKRA("Chakras"),
    GATEWAY("Estados Gateway"),
    PARANORMAL("Paranormal y psíquico")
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
 * @param isGatewayExperimental marca los estados Gateway sin validación científica.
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
    val isGatewayExperimental: Boolean = false
)
