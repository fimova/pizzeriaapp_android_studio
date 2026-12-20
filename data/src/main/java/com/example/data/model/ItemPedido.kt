package com.example.pizzeriaapp.model

class ItemPedido(
    val producto: Producto,
    val cantidad: Int,
    val tamano: TamanoPizza = TamanoPizza.MEDIANA,
    ingredientesExcluidos: Set<String> = emptySet()
) {
    val ingredientesExcluidos: Set<String> =
        ingredientesExcluidos
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .filterNot { it.equals("masa", ignoreCase = true) }
            .toSet()
}