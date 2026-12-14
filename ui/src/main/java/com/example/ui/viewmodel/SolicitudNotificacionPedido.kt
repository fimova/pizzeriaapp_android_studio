package com.example.pizzeriaapp.ui.viewmodel

import com.example.pizzeriaapp.model.EstadoPedido

data class SolicitudNotificacionPedido(
    val pedidoId: Long,
    val estado: EstadoPedido
)