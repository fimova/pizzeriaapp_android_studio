package com.example.data.repository

import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.model.Producto
import com.example.pizzeriaapp.model.ResumenPizzeria
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.Repartidor
import com.example.pizzeriaapp.service.IngredienteFaltante

interface PizzeriaRepositoryContract {
    fun registrarCliente(
        nombre: String,
        email: String,
        telefono: String,
        direccion: String
    ): Cliente?

    fun registrarPedido(
        cliente: Cliente,
        producto: Producto,
        cantidadEntrada: String,
        notas: String? = null
    ): ResultadoRegistroPedido

    fun obtenerFaltantesInventario(
        producto: Producto,
        cantidad: Int
    ): List<IngredienteFaltante>

    fun obtenerClientes(): List<Cliente>
    fun obtenerProductos(): List<Producto>
    fun obtenerUltimoPedido(): Pedido?
    fun obtenerPedidos(): List<Pedido>
    fun obtenerResumen(): ResumenPizzeria
    fun cambiarEstadoPedido(
        pedidoId: Long,
        nuevoEstado: EstadoPedido
    ): Boolean
    fun obtenerRepartidores(): List<Repartidor>
    fun asignarRepartidorDisponible(pedidoId: Long): Repartidor?
}