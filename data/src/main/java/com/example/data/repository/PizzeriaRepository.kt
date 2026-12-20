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
import com.example.pizzeriaapp.model.Actividad
import com.example.pizzeriaapp.model.TipoActividad
import com.example.pizzeriaapp.utils.validarEmail
import com.example.pizzeriaapp.utils.validarTelefono
import com.example.pizzeriaapp.service.restaurarInventario
import com.example.pizzeriaapp.model.PreferenciaEntrega
import com.example.pizzeriaapp.model.TamanoPizza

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

    private val pedidosConInventarioReservado = mutableSetOf<Long>()

    private val actividades = mutableListOf<Actividad>()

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

    private var siguienteIdActividad = 1L

    private fun registrarActividad(
        tipo: TipoActividad,
        descripcion: String
    ) {
        actividades.add(
            Actividad(
                id = siguienteIdActividad++,
                tipo = tipo,
                descripcion = descripcion
            )
        )
    }

    override fun registrarCliente(
        nombre: String,
        email: String,
        telefono: String,
        direccion: String
    ): Cliente? {
        val cantidadAntes = clientesRegistrados.size

        val cliente = crearClienteValidado(
            nombreEntrada = nombre,
            emailEntrada = email,
            telefonoEntrada = telefono,
            direccionEntrada = direccion,
            clientesRegistrados = clientesRegistrados
        )

        if (cliente != null && clientesRegistrados.size > cantidadAntes) {
            registrarActividad(
                tipo = TipoActividad.CLIENTE,
                descripcion = "Cliente registrado: ${cliente.nombre}."
            )
        }

        return cliente
    }

    override fun actualizarCliente(
        cliente: Cliente,
        nombre: String,
        email: String,
        telefono: String,
        direccion: String
    ): ResultadoActualizacionCliente {
        val clienteRegistrado = clientesRegistrados.firstOrNull {
            it === cliente
        } ?: return ResultadoActualizacionCliente.ClienteNoRegistrado

        val nombreValidado = nombre.trim()
        if (nombreValidado.isBlank()) {
            return ResultadoActualizacionCliente.DatosInvalidos
        }

        val emailValidado = validarEmail(email)
            ?: return ResultadoActualizacionCliente.DatosInvalidos

        val telefonoValidado = validarTelefono(telefono)
            ?: return ResultadoActualizacionCliente.DatosInvalidos

        val yaExiste = clientesRegistrados.any {
            it !== clienteRegistrado &&
                    it.nombre == nombreValidado &&
                    it.email == emailValidado
        }

        if (yaExiste) {
            return ResultadoActualizacionCliente.ClienteDuplicado
        }

        val direccionValidada = direccion.trim().ifBlank { "Sin dirección" }

        val huboCambios =
            clienteRegistrado.nombre != nombreValidado ||
                    clienteRegistrado.email != emailValidado ||
                    clienteRegistrado.telefono != telefonoValidado ||
                    clienteRegistrado.direccion != direccionValidada

        if (!huboCambios) {
            return ResultadoActualizacionCliente.Actualizado
        }

        // Se retira del conjunto antes de cambiar los campos usados por equals/hashCode.
        if (!clientesRegistrados.remove(clienteRegistrado)) {
            return ResultadoActualizacionCliente.ClienteNoRegistrado
        }

        clienteRegistrado.nombre = nombreValidado
        clienteRegistrado.email = emailValidado
        clienteRegistrado.telefono = telefonoValidado
        clienteRegistrado.direccion = direccionValidada

        clientesRegistrados.add(clienteRegistrado)

        registrarActividad(
            tipo = TipoActividad.CLIENTE,
            descripcion = "Cliente actualizado: ${clienteRegistrado.nombre}"
        )

        return ResultadoActualizacionCliente.Actualizado
    }

    override fun eliminarCliente(
        cliente: Cliente
    ): ResultadoEliminacionCliente {
        val clienteRegistrado = clientesRegistrados.firstOrNull {
            it === cliente
        } ?: return ResultadoEliminacionCliente.ClienteNoRegistrado

        if (pedidosRealizados.any { it.cliente === clienteRegistrado }) {
            return ResultadoEliminacionCliente.ClienteConPedidos
        }

        if (!clientesRegistrados.remove(clienteRegistrado)) {
            return ResultadoEliminacionCliente.ClienteNoRegistrado
        }

        registrarActividad(
            tipo = TipoActividad.CLIENTE,
            descripcion = "Cliente eliminado: ${clienteRegistrado.nombre}"
        )

        return ResultadoEliminacionCliente.Eliminado
    }

    override fun registrarPedido(
        cliente: Cliente,
        producto: Producto,
        cantidadEntrada: String,
        notas: String?,
        tamano: TamanoPizza,
        ingredientesExcluidos: Set<String>,
        preferenciaEntrega: PreferenciaEntrega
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
            items = listOf(
                ItemPedido(
                    producto = productoDelCatalogo,
                    cantidad = cantidad,
                    tamano = tamano,
                    ingredientesExcluidos = ingredientesExcluidos
                )
            ),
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
            },
            preferenciaEntrega = preferenciaEntrega
        )

        val resultadoInventario =
            verificarYActualizarInventario(pedido, inventario)

        if (!resultadoInventario.inventarioActualizado) {
            return ResultadoRegistroPedido.InventarioInsuficiente(
                resultadoInventario
            )
        }

        pedidosRealizados.add(pedido)

        val detalleItems = pedido.items.joinToString {
            "${it.cantidad} x ${it.producto.nombre}"
        }

        pedidosConInventarioReservado.add(pedido.id)

        registrarActividad(
            tipo = TipoActividad.PEDIDO,
            descripcion = "Pedido #${pedido.id} registrado para " +
                    "${pedido.cliente.nombre}: $detalleItems"
        )

        siguienteId++

        return ResultadoRegistroPedido.Registrado(pedido)
    }

    override fun actualizarPedido(
        pedidoId: Long,
        cliente: Cliente,
        producto: Producto,
        cantidadEntrada: String,
        notas: String?
    ): ResultadoActualizacionPedido {
        val indicePedido = pedidosRealizados.indexOfFirst { it.id == pedidoId }

        if (indicePedido == -1) {
            return ResultadoActualizacionPedido.PedidoNoEncontrado
        }

        val pedidoAnterior = pedidosRealizados[indicePedido]

        if (
            pedidoAnterior.estado != EstadoPedido.EN_PREPARACION ||
            pedidoAnterior.repartidor != null ||
            pedidoAnterior.items.size != 1
        ) {
            return ResultadoActualizacionPedido.PedidoNoEditable
        }

        val clienteRegistrado = clientesRegistrados.firstOrNull {
            it === cliente
        } ?: return ResultadoActualizacionPedido.ClienteNoRegistrado

        val productoDelCatalogo = CatalogoProductos.productos
            .firstOrNull { it == producto }
            ?: return ResultadoActualizacionPedido.ProductoNoEncontrado

        val cantidad = leerCantidadPositiva(cantidadEntrada)
            ?: return ResultadoActualizacionPedido.CantidadInvalida

        val fecha = pedidoAnterior.fechaPedido

        val pedidoActualizado = Pedido(
            id = pedidoAnterior.id,
            cliente = clienteRegistrado,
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

        // Se calcula sobre una copia para no alterar el stock
        // si el nuevo pedido no tiene inventario suficiente
        val inventarioTentativo = inventario.toMutableMap()

        if (pedidoId in pedidosConInventarioReservado) {
            restaurarInventario(pedidoAnterior, inventarioTentativo)
        }

        val resultadoInventario =
            verificarYActualizarInventario(pedidoActualizado, inventarioTentativo)

        if (!resultadoInventario.inventarioActualizado) {
            return ResultadoActualizacionPedido.InventarioInsuficiente(
                resultadoInventario
            )
        }

        inventario.clear()
        inventario.putAll(inventarioTentativo)
        pedidosRealizados[indicePedido] = pedidoActualizado
        pedidosConInventarioReservado.add(pedidoId)

        val item = pedidoActualizado.items.single()
        registrarActividad(
            tipo = TipoActividad.PEDIDO,
            descripcion = "Pedido #${pedidoActualizado.id} actualizado: " +
                    "${item.cantidad} x ${item.producto.nombre} para " +
                    "${pedidoActualizado.cliente.nombre}."
        )

        return ResultadoActualizacionPedido.Actualizado(pedidoActualizado)
    }

    override fun eliminarPedido(
        pedidoId: Long
    ): ResultadoEliminacionPedido {
        val indicePedido = pedidosRealizados.indexOfFirst { it.id == pedidoId }

        if (indicePedido == -1) {
            return ResultadoEliminacionPedido.PedidoNoEncontrado
        }

        val pedido = pedidosRealizados[indicePedido]

        if (
            pedido.estado != EstadoPedido.EN_PREPARACION ||
            pedido.repartidor != null
        ) {
            return ResultadoEliminacionPedido.PedidoNoEditable
        }

        if (pedidoId in pedidosConInventarioReservado) {
            restaurarInventario(pedido, inventario)
        }

        pedidosRealizados.removeAt(indicePedido)
        pedidosConInventarioReservado.remove(pedidoId)

        registrarActividad(
            tipo = TipoActividad.PEDIDO,
            descripcion = "Pedido #${pedido.id} eliminado."
        )

        return ResultadoEliminacionPedido.Eliminado
    }

    fun guardarPedido(pedido: Pedido): Boolean {
        if (pedido.cliente !in clientesRegistrados) return false
        if (pedidosRealizados.any { it.id == pedido.id }) return false

        pedidosRealizados.add(pedido)
        registrarActividad(
            tipo = TipoActividad.PEDIDO,
            descripcion = "Pedido #${pedido.id} guardado para ${pedido.cliente.nombre}"
        )
        if (pedido.id >= siguienteId) siguienteId = pedido.id + 1
        return true
    }

    override fun obtenerFaltantesInventario(
        producto: Producto,
        cantidad: Int,
        tamano: TamanoPizza,
        ingredientesExcluidos: Set<String>
    ): List<IngredienteFaltante> {
        return consultarFaltantesInventario(
            producto = producto,
            cantidad = cantidad,
            inventario = inventario,
            tamano = tamano,
            ingredientesExcluidos = ingredientesExcluidos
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

    override fun obtenerActividades(): List<Actividad> =
        actividades.toList()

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

        val estadoAnterior = pedido.estado

        val cambioRealizado = when (nuevoEstado) {
            EstadoPedido.EN_CAMINO -> {
                // el retiro en local no requiere ni permite repartidor
                if (
                    pedido.preferenciaEntrega != PreferenciaEntrega.DOMICILIO ||
                    pedido.estado != EstadoPedido.LISTO
                ) {
                    return false
                }

                val repartidor = pedido.repartidor
                    ?: asignarRepartidorDisponible(pedidoId)
                    ?: return false

                repartidor.iniciarEntrega(pedido)
            }

            EstadoPedido.ENTREGADO -> {
                if (
                    pedido.preferenciaEntrega ==
                    PreferenciaEntrega.RETIRO_EN_LOCAL
                ) {
                    // el cliente retira el pedido directamente en el local
                    if (pedido.estado != EstadoPedido.LISTO) {
                        return false
                    }

                    pedido.cambiarEstado(nuevoEstado)
                } else {
                    if (pedido.estado != EstadoPedido.EN_CAMINO) {
                        return false
                    }

                    val repartidor = pedido.repartidor ?: return false
                    repartidor.completarEntrega(pedido)
                }
            }

            else -> pedido.cambiarEstado(nuevoEstado)
        }

        if (cambioRealizado && pedido.estado != estadoAnterior) {
            registrarActividad(
                tipo = TipoActividad.ESTADO_PEDIDO,
                descripcion = "Pedido #$pedidoId: estado ${
                    estadoAnterior.name.replace('_', ' ')
                } → ${pedido.estado.name.replace('_', ' ')}."
            )
        }

        return cambioRealizado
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
            registrarActividad(
                tipo = TipoActividad.REPARTIDOR,
                descripcion = "Repartidor ${repartidor.nombre} asignado al pedido #${pedido.id}"
            )
            repartidor
        } else {
            null
        }
    }
}