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
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.utils.TASA_DESCUENTO
import com.example.pizzeriaapp.utils.TASA_IVA
import com.example.pizzeriaapp.utils.formatearCLP

@Composable
internal fun ResumenPedidoCard(
    pedido: Pedido?,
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

            if (pedido == null) {
                Text("Aún no hay pedidos registrados.")
            } else {
                val total = pedido.calcularTotal()

                val motivoDescuento = when {
                    total.descuentoPorCantidad &&
                            total.descuentoPorPromocion ->
                        "por cantidad y promoción; se aplica una sola vez"

                    total.descuentoPorCantidad ->
                        "por cantidad"

                    total.descuentoPorPromocion ->
                        "por promoción vigente"

                    else ->
                        "no aplica"
                }

                val promocionVigente =
                    pedido.promocion?.estaVigente(pedido.fechaPedido) == true

                Text("Pedido #${pedido.id}")
                Text("Cliente: ${pedido.cliente.nombre}")
                Text("Productos:")

                pedido.items.forEach { item ->
                    Text(
                        "• ${item.producto.nombre} x${item.cantidad} " +
                                "(${formatearCLP(item.producto.precio)} c/u)"
                    )
                }

                Text(
                    "Promoción asignada: " +
                            (pedido.promocion?.nombre ?: "Ninguna")
                )

                if (pedido.promocion != null) {
                    Text(
                        "Vigencia para la fecha del pedido: " +
                                if (promocionVigente) "vigente" else "no vigente"
                    )
                }

                Text("Subtotal: ${formatearCLP(total.subtotal)}")

                if (total.descuento > 0.0) {
                    Text(
                        "Descuento (${(TASA_DESCUENTO * 100).toInt()}%, " +
                                "$motivoDescuento): " +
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