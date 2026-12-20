package com.example.pizzeriaapp.model

enum class TamanoPizza(
    val etiqueta: String,
    val factorConsumoInventario: Int,
    val factorPrecio: Int
) {
    MEDIANA("Mediana", 1, 1),
    FAMILIAR("Familiar", 2, 2)
}