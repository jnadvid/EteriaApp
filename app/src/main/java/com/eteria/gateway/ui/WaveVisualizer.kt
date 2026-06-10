package com.eteria.gateway.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eteria.gateway.audio.AudioEngine
import kotlin.math.PI
import kotlin.math.sin

/**
 * Visualización sencilla y animada del audio. En modo binaural dibuja dos ondas
 * senoidales (una por oído) ligeramente desfasadas; en modo isocrónico, una onda
 * cuya amplitud late a la frecuencia del batido. Es puramente ilustrativa.
 */
@Composable
fun WaveVisualizer(
    mode: AudioEngine.Mode,
    active: Boolean,
    modifier: Modifier = Modifier,
    primary: Color,
    secondary: Color
) {
    val transition = rememberInfiniteTransition(label = "wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val midY = h / 2f
        val steps = 160
        val cycles = 4f

        fun drawWave(color: Color, phaseShift: Float, amplitudeFactor: Float) {
            val path = Path()
            for (i in 0..steps) {
                val x = w * i / steps
                val t = i.toFloat() / steps
                val baseAmp = (h / 2f) * 0.75f * amplitudeFactor
                val y = midY + baseAmp * sin(cycles * 2f * PI.toFloat() * t + phase + phaseShift)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            // Halo suave bajo el trazo principal para dar profundidad sin estridencia.
            drawPath(path, color = color.copy(alpha = color.alpha * 0.25f), style = Stroke(width = 12f))
            drawPath(
                path,
                brush = Brush.horizontalGradient(
                    listOf(color.copy(alpha = color.alpha * 0.4f), color, color.copy(alpha = color.alpha * 0.4f))
                ),
                style = Stroke(width = 4f)
            )
        }

        val activityFactor = if (active) 1f else 0.35f

        when (mode) {
            AudioEngine.Mode.BINAURAL -> {
                drawWave(primary.copy(alpha = activityFactor), 0f, 1f)
                drawWave(secondary.copy(alpha = activityFactor * 0.8f), 0.6f, 0.85f)
            }
            AudioEngine.Mode.ISOCHRONIC -> {
                // La amplitud "late" para representar el pulso isocrónico.
                val env = if (active) (0.5f - 0.5f * kotlin.math.cos(pulse)) * 0.9f + 0.1f else 0.35f
                drawWave(primary.copy(alpha = activityFactor), 0f, env)
            }
        }

        // Línea central de referencia.
        drawLine(
            color = secondary.copy(alpha = 0.2f),
            start = Offset(0f, midY),
            end = Offset(w, midY),
            strokeWidth = 1f
        )
    }
}
