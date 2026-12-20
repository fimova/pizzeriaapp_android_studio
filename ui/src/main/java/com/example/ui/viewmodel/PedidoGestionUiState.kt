package com.example.pizzeriaapp.ui.viewmodel

import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.PreferenciaEntrega
import com.example.pizzeriaapp.model.Producto
import com.example.pizzeriaapp.model.TotalPedido

data class PedidoGestionUiState(
    val id: Long,
    val nombreCliente: String,
    val estado: EstadoPedido,
    val preferenciaEntrega: PreferenciaEntrega,
    val productos: List<String>,
    val repartidorNombre: String?,
    val repartidorZona: String?,
    val total: TotalPedido,
    val cliente: Cliente,
    val producto: Producto?,
    val cantidad: Int?,
    val notas: String?,
    val puedeEditar: Boolean,
    val puedeEliminar: Boolean
)