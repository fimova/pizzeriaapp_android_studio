package com.example.data.repository

import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.model.Producto
import com.example.pizzeriaapp.model.ResumenPizzeria
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.Repartidor
import com.example.pizzeriaapp.service.IngredienteFaltante
import com.example.pizzeriaapp.model.Actividad
import com.example.pizzeriaapp.service.ResultadoInventario
import com.example.pizzeriaapp.model.PreferenciaEntrega
import com.example.pizzeriaapp.model.TamanoPizza

sealed class ResultadoActualizacionCliente {
    data object Actualizado : ResultadoActualizacionCliente()
    data object ClienteNoRegistrado : ResultadoActualizacionCliente()
    data object DatosInvalidos : ResultadoActualizacionCliente()
    data object ClienteDuplicado : ResultadoActualizacionCliente()
}

sealed class ResultadoEliminacionCliente {
    data object Eliminado : ResultadoEliminacionCliente()
    data object ClienteNoRegistrado : ResultadoEliminacionCliente()
    data object ClienteConPedidos : ResultadoEliminacionCliente()
}

sealed class ResultadoActualizacionPedido {
    data class Actualizado(val pedido: Pedido) : ResultadoActualizacionPedido()
    data object PedidoNoEncontrado : ResultadoActualizacionPedido()
    data object PedidoNoEditable : ResultadoActualizacionPedido()
    data object ClienteNoRegistrado : ResultadoActualizacionPedido()
    data object ProductoNoEncontrado : ResultadoActualizacionPedido()
    data object CantidadInvalida : ResultadoActualizacionPedido()
    data class InventarioInsuficiente(
        val resultado: ResultadoInventario
    ) : ResultadoActualizacionPedido()
}

sealed class ResultadoEliminacionPedido {
    data object Eliminado : ResultadoEliminacionPedido()
    data object PedidoNoEncontrado : ResultadoEliminacionPedido()
    data object PedidoNoEditable : ResultadoEliminacionPedido()
}

interface PizzeriaRepositoryContract {
    fun registrarCliente(
        nombre: String,
        email: String,
        telefono: String,
        direccion: String
    ): Cliente?

    fun actualizarCliente(
        cliente: Cliente,
        nombre: String,
        email: String,
        telefono: String,
        direccion: String
    ): ResultadoActualizacionCliente

    fun eliminarCliente(
        cliente: Cliente
    ): ResultadoEliminacionCliente

    fun registrarPedido(
        cliente: Cliente,
        producto: Producto,
        cantidadEntrada: String,
        notas: String? = null,
        tamano: TamanoPizza = TamanoPizza.MEDIANA,
        ingredientesExcluidos: Set<String> = emptySet(),
        preferenciaEntrega: PreferenciaEntrega = PreferenciaEntrega.DOMICILIO
    ): ResultadoRegistroPedido

    fun actualizarPedido(
        pedidoId: Long,
        cliente: Cliente,
        producto: Producto,
        cantidadEntrada: String,
        notas: String? = null
    ): ResultadoActualizacionPedido

    fun eliminarPedido(
        pedidoId: Long
    ): ResultadoEliminacionPedido

    fun obtenerFaltantesInventario(
        producto: Producto,
        cantidad: Int,
        tamano: TamanoPizza = TamanoPizza.MEDIANA,
        ingredientesExcluidos: Set<String> = emptySet()
    ): List<IngredienteFaltante>

    fun obtenerClientes(): List<Cliente>
    fun obtenerProductos(): List<Producto>
    fun obtenerUltimoPedido(): Pedido?
    fun obtenerPedidos(): List<Pedido>
    fun obtenerActividades(): List<Actividad>
    fun obtenerResumen(): ResumenPizzeria
    fun cambiarEstadoPedido(
        pedidoId: Long,
        nuevoEstado: EstadoPedido
    ): Boolean
    fun obtenerRepartidores(): List<Repartidor>
    fun asignarRepartidorDisponible(pedidoId: Long): Repartidor?
}