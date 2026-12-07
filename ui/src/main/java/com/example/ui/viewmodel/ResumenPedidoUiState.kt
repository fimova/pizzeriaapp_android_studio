package com.example.pizzeriaapp.ui.viewmodel

import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.model.TotalPedido

data class ResumenPedidoUiState(
    val pedido: Pedido,
    val total: TotalPedido,
    val promocionVigente: Boolean,
    val motivoDescuento: String
)