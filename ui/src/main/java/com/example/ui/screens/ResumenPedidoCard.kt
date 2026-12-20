package com.example.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.CategoriaProducto
import com.example.pizzeriaapp.ui.viewmodel.ResumenPedidoUiState
import com.example.pizzeriaapp.utils.TASA_DESCUENTO
import com.example.pizzeriaapp.utils.TASA_IVA
import com.example.pizzeriaapp.utils.formatearCLP

@Composable
internal fun ResumenPedidoCard(
    resumenPedido: ResumenPedidoUiState?,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                "Resumen del último pedido",
                style = MaterialTheme.typography.titleLarge
            )

            if (resumenPedido == null) {
                Text("Aún no hay pedidos registrados.")
            } else {
                val pedido = resumenPedido.pedido
                val total = resumenPedido.total

                Text("Pedido #${pedido.id}")
                Text("Cliente: ${pedido.cliente.nombre}")
                Text(
                    "Preferencia de entrega: " +
                            pedido.preferenciaEntrega.etiqueta
                )
                Text("Productos:")

                pedido.items.forEach { item ->
                    val esPizza =
                        item.producto.categoria == CategoriaProducto.PIZZA

                    val factorPrecio =
                        if (esPizza) item.tamano.factorPrecio else 1

                    val precioUnitario =
                        item.producto.precio * factorPrecio

                    val detalleTamano =
                        if (esPizza) " — ${item.tamano.etiqueta}" else ""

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
                                        .joinToString()
                        )
                    }
                }

                Text(
                    "Promoción asignada: " +
                            (pedido.promocion?.nombre ?: "Ninguna")
                )

                if (pedido.promocion != null) {
                    Text(
                        "Vigencia para la fecha del pedido: " +
                                if (resumenPedido.promocionVigente) {
                                    "vigente"
                                } else {
                                    "no vigente"
                                }
                    )
                }

                Text("Subtotal: ${formatearCLP(total.subtotal)}")

                if (total.descuento > 0.0) {
                    Text(
                        "Descuento (${(TASA_DESCUENTO * 100).toInt()}%, " +
                                "${resumenPedido.motivoDescuento}): " +
                                "-${formatearCLP(total.descuento)}"
                    )
                } else {
                    Text("Descuento: no aplica")
                }

                Text(
                    "Neto después del descuento: " +
                            formatearCLP(total.subtotal - total.descuento)
                )

                Text(
                    "IVA (${(TASA_IVA * 100).toInt()}%): " +
                            "+${formatearCLP(total.impuestos)}"
                )

                Text(
                    "Total: ${formatearCLP(total.totalFinal)}",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}