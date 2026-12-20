package com.example.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.CategoriaProducto
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.utils.formatearCLP

@Composable
fun VistaClienteScreen(
    cliente: Cliente,
    pedidos: List<Pedido>,
    onRecargarPedidos: () -> Unit,
    onVolverAlAcceso: () -> Unit,
    modifier: Modifier = Modifier
) {

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Vista de cliente",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Text(
                        text = cliente.nombre,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("Correo: ${cliente.email}")
                    Text("Teléfono: ${cliente.telefono}")
                    Text("Dirección: ${cliente.direccion}")

                    OutlinedButton(
                        onClick = onRecargarPedidos,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Actualizar pedidos")
                    }

                    Button(
                        onClick = onVolverAlAcceso,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Volver al acceso")
                    }
                }
            }
        }

        item {
            Text(
                "Mis pedidos",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (pedidos.isEmpty()) {
            item {
                Text("Todavía no tienes pedidos registrados.")
            }
        } else {
            items(
                items = pedidos,
                key = { pedido -> pedido.id }
            ) { pedido ->
                val dia = pedido.fechaPedido.dayOfMonth.toString().padStart(2, '0')
                val mes = pedido.fechaPedido.monthValue.toString().padStart(2, '0')
                val anio = pedido.fechaPedido.year.toString().padStart(4, '0')
                val fechaFormateada = "$dia/$mes/$anio"
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "Pedido #${pedido.id}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text("Fecha: $fechaFormateada")
                        Text("Estado: ${pedido.estado.etiqueta}")
                        Text(
                            "Entrega: ${pedido.preferenciaEntrega.etiqueta}"
                        )
                        Text("Productos:")

                        pedido.items.forEach { item ->
                            val esPizza =
                                item.producto.categoria ==
                                        CategoriaProducto.PIZZA

                            val factorPrecio =
                                if (esPizza) item.tamano.factorPrecio else 1

                            val precioUnitario =
                                item.producto.precio * factorPrecio

                            val detalleTamano =
                                if (esPizza) {
                                    " — ${item.tamano.etiqueta}"
                                } else {
                                    ""
                                }

                            Text(
                                "• ${item.producto.nombre} x${item.cantidad}" +
                                        "$detalleTamano " +
                                        "(${formatearCLP(precioUnitario)} c/u)"
                            )

                            if (item.ingredientesExcluidos.isNotEmpty()) {
                                Text(
                                    "  Sin: " +
                                            item.ingredientesExcluidos
                                                .sorted()
                                                .joinToString(),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        if (!pedido.notas.isNullOrBlank()) {
                            Text("Notas: ${pedido.notas}")
                        }

                        Text(
                            "Total: ${formatearCLP(pedido.calcularTotal().totalFinal)}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}