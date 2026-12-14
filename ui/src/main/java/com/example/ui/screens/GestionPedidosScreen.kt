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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.ui.viewmodel.PedidoGestionUiState
import androidx.compose.material3.OutlinedButton

// muestra el estado actual y envía el ID del pedido cuando se pulsa Avanzar estado
@Composable
fun GestionPedidosScreen(
    pedidos: List<PedidoGestionUiState>,
    error: String?,
    mensaje: String?,
    onAvanzarEstado: (Long) -> Unit,
    onCompartirPedido: (PedidoGestionUiState) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Gestión de pedidos",
            style = MaterialTheme.typography.headlineSmall
        )

        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        mensaje?.let {
            Text(text = it)
        }

        if (pedidos.isEmpty()) {
            Text("Aún no hay pedidos registrados.")
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = pedidos,
                    key = { pedido -> pedido.id }
                ) { pedido ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = pedido.nombreCliente,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text("Pedido #${pedido.id}")
                            Text("Estado: ${pedido.estado.etiqueta}")

                            if (pedido.repartidorNombre == null) {
                                Text("Repartidor: pendiente de asignación")
                            } else {
                                Text("Repartidor: ${pedido.repartidorNombre}")
                                pedido.repartidorZona?.let { Text("Zona: $it") }
                            }

                            Text("Productos: ${pedido.productos.joinToString()}")

                            Button(
                                onClick = {
                                    onAvanzarEstado(pedido.id)
                                },
                                enabled = pedido.estado != EstadoPedido.ENTREGADO,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (pedido.estado == EstadoPedido.ENTREGADO) {
                                        "Pedido entregado"
                                    } else {
                                        "Avanzar estado"
                                    }
                                )
                            }

                            OutlinedButton(
                                onClick = { onCompartirPedido(pedido) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Compartir pedido")
                            }
                        }
                    }
                }
            }
        }
    }
}