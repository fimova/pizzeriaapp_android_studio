package com.example.data.repository

import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.model.Producto
import com.example.pizzeriaapp.model.ResumenPizzeria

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

    fun obtenerClientes(): List<Cliente>

    fun obtenerProductos(): List<Producto>

    fun obtenerUltimoPedido(): Pedido?

    fun obtenerResumen(): ResumenPizzeria
}