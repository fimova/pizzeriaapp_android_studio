package com.example.pizzeriaapp.ui.viewmodel

import com.example.pizzeriaapp.model.TotalPedido
import com.example.pizzeriaapp.model.EstadoPedido

data class PedidoGestionUiState(
    val id: Long,
    val nombreCliente: String,
    val estado: EstadoPedido,
    val productos: List<String>,
    val repartidorNombre: String?,
    val repartidorZona: String?,
    val total: TotalPedido
)
