package com.example.pizzeriaapp.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.Actividad
import com.example.pizzeriaapp.model.TipoActividad

@Composable
fun HistorialScreen(
    actividades: List<Actividad>,
    onRecargar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var busqueda by remember { mutableStateOf("") }
    var tipoSeleccionado by remember { mutableStateOf<TipoActividad?>(null) }

    val actividadesFiltradas = actividades.filter { actividad ->
        val coincideTipo =
            tipoSeleccionado == null || actividad.tipo == tipoSeleccionado

        val texto = busqueda.trim()
        val coincideBusqueda =
            texto.isBlank() ||
                    actividad.descripcion.contains(texto, ignoreCase = true) ||
                    actividad.tipo.etiqueta.contains(texto, ignoreCase = true)

        coincideTipo && coincideBusqueda
    }

    val tiposDisponibles: List<TipoActividad?> =
        listOf(null) + TipoActividad.values().map { it }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Historial de actividad",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f)
            )

            TextButton(onClick = onRecargar) {
                Text("Actualizar")
            }
        }

        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            label = { Text("Buscar en el historial") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tiposDisponibles.forEach { tipo ->
                FilterChip(
                    selected = tipoSeleccionado == tipo,
                    onClick = { tipoSeleccionado = tipo },
                    label = { Text(tipo?.etiqueta ?: "Todas") }
                )
            }
        }

        if (actividadesFiltradas.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (actividades.isEmpty()) {
                        "Aún no hay actividades registradas."
                    } else {
                        "No hay actividades que coincidan con la búsqueda."
                    }
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = actividadesFiltradas,
                    key = { actividad -> actividad.id }
                ) { actividad ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = actividad.tipo.etiqueta,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = actividad.fechaHora.toString()
                                    .replace('T', ' '),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = actividad.descripcion,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}