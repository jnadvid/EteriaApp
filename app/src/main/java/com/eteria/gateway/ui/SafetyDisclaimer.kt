package com.eteria.gateway.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Puntos de seguridad obligatorios mostrados al primer arranque y en ajustes. */
val SAFETY_POINTS: List<String> = listOf(
    "No usar si padeces epilepsia, antecedentes de convulsiones o trastornos " +
        "neurológicos sin consultar antes a un médico. La estimulación rítmica " +
        "puede ser un factor de riesgo.",
    "No usar mientras conduces o manejas maquinaria.",
    "El modo binaural requiere auriculares estéreo.",
    "Mantén el volumen a un nivel cómodo para proteger tu audición.",
    "Esta aplicación no es un dispositivo médico ni sustituye ningún tratamiento."
)

@Composable
fun SafetyDisclaimerDialog(onAccept: () -> Unit) {
    AlertDialog(
        onDismissRequest = { /* obligatorio aceptar; no se cierra al tocar fuera */ },
        icon = { Icon(Icons.Default.Warning, contentDescription = null) },
        title = { Text("Antes de empezar") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Lee estos avisos de seguridad:",
                    style = MaterialTheme.typography.bodyMedium
                )
                SAFETY_POINTS.forEach { point ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("•")
                        Text(point, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onAccept) { Text("Entiendo y acepto") }
        }
    )
}

@Composable
fun SafetyPointsList(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SAFETY_POINTS.forEach { point ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("•")
                Text(point, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
