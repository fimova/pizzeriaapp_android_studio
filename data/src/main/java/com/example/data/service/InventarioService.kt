package com.example.pizzeriaapp.service

import com.example.pizzeriaapp.model.CategoriaProducto
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.model.Producto
import com.example.pizzeriaapp.model.TamanoPizza

data class IngredienteFaltante(
    val nombre: String,
    val cantidadRequerida: Int,
    val cantidadDisponible: Int
)

data class ResultadoInventario(
    val inventarioActualizado: Boolean,
    val faltantes: List<IngredienteFaltante>
)

private fun ingredienteEstaExcluido(
    ingrediente: String,
    ingredientesExcluidos: Set<String>
): Boolean {
    // la masa es obligatoria y no se puede excluir
    if (ingrediente.trim().equals("masa", ignoreCase = true)) {
        return false
    }

    return ingredientesExcluidos.any { excluido ->
        excluido.trim().equals(ingrediente.trim(), ignoreCase = true)
    }
}

private fun calcularIngredientesRequeridos(
    producto: Producto,
    cantidad: Int,
    tamano: TamanoPizza,
    ingredientesExcluidos: Set<String>
): Map<String, Int> {
    val factorConsumo =
        if (producto.categoria == CategoriaProducto.PIZZA) {
            tamano.factorConsumoInventario
        } else {
            1
        }

    val requeridos = linkedMapOf<String, Int>()

    for ((ingrediente, cantidadPorUnidad) in producto.ingredientes) {
        if (ingredienteEstaExcluido(ingrediente, ingredientesExcluidos)) {
            continue
        }

        requeridos[ingrediente] =
            cantidadPorUnidad * cantidad * factorConsumo
    }

    return requeridos
}

fun verificarYActualizarInventario(
    pedido: Pedido,
    inventario: MutableMap<String, Int>
): ResultadoInventario {
    val requeridos = mutableMapOf<String, Int>()

    // acumular ingredientes necesarios considerando cada item del pedido
    for (item in pedido.items) {
        val requeridosDelItem = calcularIngredientesRequeridos(
            producto = item.producto,
            cantidad = item.cantidad,
            tamano = item.tamano,
            ingredientesExcluidos = item.ingredientesExcluidos
        )

        for ((ingrediente, cantidadNecesaria) in requeridosDelItem) {
            requeridos[ingrediente] =
                (requeridos[ingrediente] ?: 0) + cantidadNecesaria
        }
    }

    val faltantes = mutableListOf<IngredienteFaltante>()

    for ((ingrediente, cantidadRequerida) in requeridos) {
        val cantidadDisponible = inventario[ingrediente] ?: 0

        if (cantidadDisponible < cantidadRequerida) {
            faltantes.add(
                IngredienteFaltante(
                    nombre = ingrediente,
                    cantidadRequerida = cantidadRequerida,
                    cantidadDisponible = cantidadDisponible
                )
            )
        }
    }

    return when {
        faltantes.isEmpty() -> {
            // descontar solo si alcanza para todos los ingredientes
            for ((ingrediente, cantidadRequerida) in requeridos) {
                inventario[ingrediente] =
                    (inventario[ingrediente] ?: 0) - cantidadRequerida
            }

            ResultadoInventario(
                inventarioActualizado = true,
                faltantes = emptyList()
            )
        }

        else -> {
            ResultadoInventario(
                inventarioActualizado = false,
                faltantes = faltantes
            )
        }
    }
}

fun consultarFaltantesInventario(
    producto: Producto,
    cantidad: Int,
    inventario: Map<String, Int>,
    tamano: TamanoPizza = TamanoPizza.MEDIANA,
    ingredientesExcluidos: Set<String> = emptySet()
): List<IngredienteFaltante> {
    if (cantidad !in 1..100) return emptyList()

    val requeridos = calcularIngredientesRequeridos(
        producto = producto,
        cantidad = cantidad,
        tamano = tamano,
        ingredientesExcluidos = ingredientesExcluidos
    )

    return requeridos.mapNotNull { (ingrediente, cantidadRequerida) ->
        val cantidadDisponible = inventario[ingrediente] ?: 0

        if (cantidadDisponible < cantidadRequerida) {
            IngredienteFaltante(
                nombre = ingrediente,
                cantidadRequerida = cantidadRequerida,
                cantidadDisponible = cantidadDisponible
            )
        } else {
            null
        }
    }
}

fun restaurarInventario(
    pedido: Pedido,
    inventario: MutableMap<String, Int>
) {
    for (item in pedido.items) {
        val cantidadesADevolver = calcularIngredientesRequeridos(
            producto = item.producto,
            cantidad = item.cantidad,
            tamano = item.tamano,
            ingredientesExcluidos = item.ingredientesExcluidos
        )

        for ((ingrediente, cantidadDevuelta) in cantidadesADevolver) {
            inventario[ingrediente] =
                (inventario[ingrediente] ?: 0) + cantidadDevuelta
        }
    }
}