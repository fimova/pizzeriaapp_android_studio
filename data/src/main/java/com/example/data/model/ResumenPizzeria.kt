package com.example.pizzeriaapp.model

// datos que se mostrarán en la pantalla inicial
data class ResumenPizzeria(
    val totalClientes: Int,
    val totalPedidos: Int,
    val nombreUltimoCliente: String?
)