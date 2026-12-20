package com.example.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.Producto
import com.example.pizzeriaapp.model.PromocionesDemo
import java.time.LocalDate

private fun LocalDate.formatearFecha(): String {
    val dia = dayOfMonth.toString().padStart(2, '0')
    val mes = monthValue.toString().padStart(2, '0')
    val anio = year.toString().padStart(4, '0')
    return "$dia/$mes/$anio"
}

@Composable
internal fun ProductosScreen(
    productos: List<Producto>,
    modifier: Modifier = Modifier
) {
    val promocionActual = PromocionesDemo.promocionActual
    val promocionVigente =
        promocionActual.estaVigente(LocalDate.now())

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Catálogo de productos",
            style = MaterialTheme.typography.titleLarge
        )

        productos.forEach { producto ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        producto.nombre,
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (producto.esPromocionable()) {
                        Text(
                            text = if (promocionVigente) {
                                "Promoción vigente: ${promocionActual.nombre}"
                            } else {
                                "Promoción no vigente: ${promocionActual.nombre}"
                            },
                            color = if (promocionVigente) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            "Vigencia: " +
                                    "${promocionActual.fechaInicio.formatearFecha()} " +
                                    "al ${promocionActual.fechaFin.formatearFecha()}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Text("Categoría: ${producto.categoria}")
                    Text("Precio: ${producto.precio.toLong()} CLP")
                    Text(
                        "Ingredientes: " +
                                producto.ingredientes.entries.joinToString {
                                    "${it.key}: ${it.value}"
                                }
                    )
                }
            }
        }
    }
}