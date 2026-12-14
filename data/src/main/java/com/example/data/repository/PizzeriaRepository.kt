package com.example.data.repository

import com.example.pizzeriaapp.model.CatalogoProductos
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.ItemPedido
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.model.Producto
import com.example.pizzeriaapp.model.PromocionesDemo
import com.example.pizzeriaapp.model.Promocionable
import com.example.pizzeriaapp.model.ResumenPizzeria
import com.example.pizzeriaapp.service.ResultadoInventario
import com.example.pizzeriaapp.service.crearClienteValidado
import com.example.pizzeriaapp.service.verificarYActualizarInventario
import com.example.pizzeriaapp.utils.leerCantidadPositiva
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.Repartidor
import com.example.pizzeriaapp.service.IngredienteFaltante
import com.example.pizzeriaapp.service.consultarFaltantesInventario
import java.time.LocalDate

// se usa sealed class para definir resultados "cerrados" porque se están controlando las posibilidades
// en este caso hay 5 posibilidades
// solo describe el resultado al intentar registrar un pedido
sealed class ResultadoRegistroPedido {
    // dentro, las clases que llevan 'data' llevan la información
    data class Registrado(val pedido: Pedido) : ResultadoRegistroPedido()

    data class InventarioInsuficiente(
        val resultado: ResultadoInventario
    ) : ResultadoRegistroPedido()

    data object CantidadInvalida : ResultadoRegistroPedido()
    data object ClienteNoRegistrado : ResultadoRegistroPedido()
    data object ProductoNoEncontrado : ResultadoRegistroPedido()
}

class PizzeriaRepository : PizzeriaRepositoryContract {

    private val clientesRegistrados = linkedSetOf<Cliente>()
    private val pedidosRealizados = mutableListOf<Pedido>()

    private val inventario = mutableMapOf(
        "masa" to 50,
        "queso" to 50,
        "salsa" to 40,
        "pepperoni" to 30,
        "piña" to 20
    )

    private val repartidoresRegistrados = mutableListOf(
        Repartidor(
            nombre = "Repartidor Demo 1",
            telefono = "912345678",
            email = "repartidor1@example.com",
            zona = "Centro",
            prioridadCercania = 1
        ),
        Repartidor(
            nombre = "Repartidor Demo 2",
            telefono = "923456789",
            email = "repartidor2@example.com",
            zona = "Norte",
            prioridadCercania = 2
        )
    )

    private var siguienteId = 1001L

    override fun registrarCliente(
        nombre: String,
        email: String,
        telefono: String,
        direccion: String
    ): Cliente? {
        return crearClienteValidado(
            nombreEntrada = nombre,
            emailEntrada = email,
            telefonoEntrada = telefono,
            direccionEntrada = direccion,
            clientesRegistrados = clientesRegistrados
        )
    }

    override fun registrarPedido(
        cliente: Cliente,
        producto: Producto,
        cantidadEntrada: String,
        notas: String?
    ): ResultadoRegistroPedido {
        if (cliente !in clientesRegistrados) {
            return ResultadoRegistroPedido.ClienteNoRegistrado
        }

        val productoDelCatalogo = CatalogoProductos.productos
            .firstOrNull { it == producto }
            ?: return ResultadoRegistroPedido.ProductoNoEncontrado

        val cantidad = leerCantidadPositiva(cantidadEntrada)
            ?: return ResultadoRegistroPedido.CantidadInvalida

        val fecha = LocalDate.now()
        val pedido = Pedido(
            id = siguienteId,
            cliente = cliente,
            items = listOf(ItemPedido(productoDelCatalogo, cantidad)),
            notas = notas?.trim()?.takeIf { it.isNotBlank() },
            fechaPedido = fecha,
            promocion = if (
                productoDelCatalogo::class.java.isAnnotationPresent(
                    Promocionable::class.java
                )
            ) {
                PromocionesDemo.crearPromocion(fecha)
            } else {
                null
            }
        )

        val resultadoInventario =
            verificarYActualizarInventario(pedido, inventario)

        if (!resultadoInventario.inventarioActualizado) {
            return ResultadoRegistroPedido.InventarioInsuficiente(
                resultadoInventario
            )
        }

        pedidosRealizados.add(pedido)
        siguienteId++

        return ResultadoRegistroPedido.Registrado(pedido)
    }

    fun guardarPedido(pedido: Pedido): Boolean {
        if (pedido.cliente !in clientesRegistrados) return false
        if (pedidosRealizados.any { it.id == pedido.id }) return false

        pedidosRealizados.add(pedido)
        if (pedido.id >= siguienteId) siguienteId = pedido.id + 1
        return true
    }

    override fun obtenerFaltantesInventario(
        producto: Producto,
        cantidad: Int
    ): List<IngredienteFaltante> {
        return consultarFaltantesInventario(
            producto = producto,
            cantidad = cantidad,
            inventario = inventario
        )
    }

    override fun obtenerClientes(): List<Cliente> =
        clientesRegistrados.toList()

    override fun obtenerProductos(): List<Producto> =
        CatalogoProductos.productos

    override fun obtenerRepartidores(): List<Repartidor> =
        repartidoresRegistrados.toList()

    override fun obtenerPedidos(): List<Pedido> =
        pedidosRealizados.toList()

    override fun obtenerUltimoPedido(): Pedido? =
        pedidosRealizados.lastOrNull()

    override fun obtenerResumen(): ResumenPizzeria =
        ResumenPizzeria(
            totalClientes = clientesRegistrados.size,
            totalPedidos = pedidosRealizados.size,
            nombreUltimoCliente = clientesRegistrados.lastOrNull()?.nombre
        )

    override fun cambiarEstadoPedido(
        pedidoId: Long,
        nuevoEstado: EstadoPedido
    ): Boolean {
        val pedido = pedidosRealizados.firstOrNull { it.id == pedidoId }
            ?: return false

        return when (nuevoEstado) {
            EstadoPedido.EN_CAMINO -> {
                if (pedido.estado != EstadoPedido.LISTO) {
                    return false
                }

                val repartidor = pedido.repartidor
                    ?: asignarRepartidorDisponible(pedidoId)
                    ?: return false

                repartidor.iniciarEntrega(pedido)
            }

            EstadoPedido.ENTREGADO -> {
                if (pedido.estado != EstadoPedido.EN_CAMINO) {
                    return false
                }

                val repartidor = pedido.repartidor ?: return false
                repartidor.completarEntrega(pedido)
            }

            else -> pedido.cambiarEstado(nuevoEstado)
        }
    }

    override fun asignarRepartidorDisponible(
        pedidoId: Long
    ): Repartidor? {
        val pedido = pedidosRealizados.firstOrNull { it.id == pedidoId }
            ?: return null

        if (
            pedido.estado != EstadoPedido.LISTO ||
            pedido.repartidor != null
        ) {
            return null
        }

        val repartidor = repartidoresRegistrados
            .filter { it.disponible }
            .minByOrNull { it.prioridadCercania }
            ?: return null

        return if (repartidor.asignarPedido(pedido)) {
            repartidor
        } else {
            null
        }
    }
}