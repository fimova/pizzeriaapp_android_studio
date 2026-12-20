package com.example.pizzeriaapp.model

import com.example.pizzeriaapp.utils.TASA_DESCUENTO
import com.example.pizzeriaapp.utils.TASA_IVA
import com.example.pizzeriaapp.utils.UMBRAL_PIZZAS_DESCUENTO
import java.time.LocalDate

class Pedido(
    val id: Long,
    val cliente: Cliente,
    val items: List<ItemPedido>,
    val notas: String? = null,
    val fechaPedido: LocalDate = LocalDate.now(),
    val promocion: Promocion? = null,
    val preferenciaEntrega: PreferenciaEntrega = PreferenciaEntrega.DOMICILIO
) {

    var estado: EstadoPedido = EstadoPedido.EN_PREPARACION
        private set

    var repartidor: Repartidor? = null
        private set

    // productos del pedido; las cantidades se conservan en items
    val productos: List<Producto>
        get() = items.map { it.producto }

    // == DESESTRUCTURACIÓN ==

    // permite extraer cliente, productos con sus cantidades y total del pedido
    operator fun component1(): Cliente = cliente

    operator fun component2(): List<ItemPedido> = items

    operator fun component3(): TotalPedido = calcularTotal()

    // == MÉTODOS ==

    // cálculo del total, junto con IVA y descuento si corresponde
    fun calcularTotal(): TotalPedido {
        var subtotal = 0.0
        var subtotalPromocionable = 0.0
        var cantidadPizzas = 0
        var incluyeProductoPromocionable = false

        for (item in items) {
            val factorTamano =
                if (item.producto.categoria == CategoriaProducto.PIZZA) {
                    item.tamano.factorPrecio
                } else {
                    1
                }

            val subtotalItem =
                item.producto.precio * item.cantidad * factorTamano

            subtotal += subtotalItem

            if (item.producto.categoria == CategoriaProducto.PIZZA) {
                cantidadPizzas += item.cantidad
            }

            if (item.producto.esPromocionable()) {
                subtotalPromocionable += subtotalItem
                incluyeProductoPromocionable = true
            }
        }

        // si se cumplen ambas condiciones, se aplica un solo descuento
        val descuentoPorCantidad =
            cantidadPizzas > UMBRAL_PIZZAS_DESCUENTO

        val descuentoPorPromocion =
            incluyeProductoPromocionable &&
                    (promocion?.estaVigente(fechaPedido) == true)

        val baseDescuento = when {
            descuentoPorCantidad -> subtotal
            descuentoPorPromocion -> subtotalPromocionable
            else -> 0.0
        }

        val descuento = baseDescuento * TASA_DESCUENTO
        val neto = subtotal - descuento
        val impuestos = neto * TASA_IVA
        val totalFinal = neto + impuestos

        return TotalPedido(
            subtotal = subtotal,
            descuento = descuento,
            impuestos = impuestos,
            totalFinal = totalFinal,
            descuentoPorCantidad = descuentoPorCantidad,
            descuentoPorPromocion = descuentoPorPromocion
        )
    }

    // combinar dos pedidos
    operator fun plus(otro: Pedido): Pedido {
        require(cliente == otro.cliente) {
            "Solo se pueden combinar pedidos del mismo cliente."
        }
        require(fechaPedido == otro.fechaPedido) {
            "Solo se pueden combinar pedidos de la misma fecha."
        }
        require(promocion == otro.promocion) {
            "Solo se pueden combinar pedidos con la misma promoción."
        }
        require(preferenciaEntrega == otro.preferenciaEntrega) {
            "Solo se pueden combinar pedidos con la misma preferencia de entrega."
        }

        // agrupar solo los ítems que tienen los mismos detalles
        val cantidadesPorDetalle =
            linkedMapOf<Triple<Producto, TamanoPizza, Set<String>>, Int>()

        for (item in items + otro.items) {
            val detalle = Triple(
                item.producto,
                item.tamano,
                item.ingredientesExcluidos
            )
            val cantidadActual = cantidadesPorDetalle[detalle] ?: 0
            cantidadesPorDetalle[detalle] = cantidadActual + item.cantidad
        }

        val itemsCombinados =
            cantidadesPorDetalle.map { (detalle, cantidad) ->
                ItemPedido(
                    producto = detalle.first,
                    cantidad = cantidad,
                    tamano = detalle.second,
                    ingredientesExcluidos = detalle.third
                )
            }

        val notasCombinadas = when {
            notas.isNullOrBlank() -> otro.notas
            otro.notas.isNullOrBlank() -> notas
            else -> "$notas | ${otro.notas}"
        }

        return Pedido(
            id = id,
            cliente = cliente,
            items = itemsCombinados,
            notas = notasCombinadas,
            fechaPedido = fechaPedido,
            promocion = promocion,
            preferenciaEntrega = preferenciaEntrega
        )
    }

    // cambiar estado del pedido
    fun cambiarEstado(nuevoEstado: EstadoPedido): Boolean {
        val requiereRepartidor =
            preferenciaEntrega == PreferenciaEntrega.DOMICILIO &&
                    (
                            nuevoEstado == EstadoPedido.EN_CAMINO ||
                                    nuevoEstado == EstadoPedido.ENTREGADO
                            )

        val transicionPermitida =
            estado.siguiente(preferenciaEntrega) == nuevoEstado &&
                    (!requiereRepartidor || repartidor != null)

        if (transicionPermitida) {
            estado = nuevoEstado
        }

        return transicionPermitida
    }

    // asignar repartidor solo a pedidos a domicilio
    fun asignarRepartidor(nuevoRepartidor: Repartidor): Boolean {
        if (
            preferenciaEntrega != PreferenciaEntrega.DOMICILIO ||
            estado != EstadoPedido.LISTO ||
            repartidor != null
        ) {
            return false
        }

        repartidor = nuevoRepartidor
        return true
    }
}