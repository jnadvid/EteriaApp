package com.eteria.gateway.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoScreen(onBack: () -> Unit) {
    GradientBackground {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Cómo funciona") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Section(
                "El batido binaural",
                "Si cada oído recibe un tono de frecuencia ligeramente distinta, el " +
                    "cerebro percibe la diferencia entre ambos (el batido). Como las " +
                    "frecuencias cerebrales objetivo (1 a 40 Hz) están por debajo del " +
                    "umbral audible, no se reproducen directamente: se generan como " +
                    "diferencia entre dos portadoras audibles. Por eso el modo binaural " +
                    "necesita auriculares estéreo."
            )
            Section(
                "Tonos isocrónicos",
                "Un solo tono se enciende y se apaga rítmicamente a la frecuencia " +
                    "objetivo. Al no depender de la separación entre oídos, funciona con " +
                    "altavoces o auriculares."
            )
            Section(
                "Frequency Following Response (FFR)",
                "Es la tendencia observada de la actividad eléctrica cerebral a ajustarse " +
                    "(\"arrastrarse\") hacia un estímulo rítmico externo. El arrastre de " +
                    "frecuencia es un fenómeno medible. Los efectos subjetivos de " +
                    "relajación y concentración cuentan con evidencia parcial: pueden " +
                    "ayudar a algunas personas, pero la respuesta varía y no está " +
                    "garantizada."
            )
            Section(
                "Inspiración: documento Gateway",
                "La app se inspira en el método Hemi-Sync descrito en el documento " +
                    "desclasificado \"Analysis and Assessment of the Gateway Process\" " +
                    "(US Army, 1983). De ahí proceden los presets Focus y el uso de ruido " +
                    "y sonido de mar para enmascarar las portadoras."
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Qué está validado y qué no",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Verificable: la generación de tonos, el arrastre de frecuencia como " +
                            "fenómeno medible y los efectos de relajación con evidencia parcial.\n\n" +
                            "No validado científicamente: la salida del cuerpo, el viaje en el " +
                            "tiempo, la percepción del futuro o cualquier fenómeno paranormal. " +
                            "Estos se presentan como estados experienciales descritos por el " +
                            "material Gateway, no como resultados garantizados.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            Text(
                "Seguridad",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            SafetyPointsList()
        }
    }
    }
}

@Composable
private fun Section(title: String, body: String) {
    Column {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            body,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
