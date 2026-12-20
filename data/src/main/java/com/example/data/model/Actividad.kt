package com.example.pizzeriaapp.model

import java.time.LocalDateTime

enum class TipoActividad(val etiqueta: String) {
    CLIENTE("Cliente"),
    PEDIDO("Pedido"),
    ESTADO_PEDIDO("Cambio de estado"),
    REPARTIDOR("Repartidor")
}

data class Actividad(
    val id: Long,
    val tipo: TipoActividad,
    val descripcion: String,
    val fechaHora: LocalDateTime = LocalDateTime.now()
)