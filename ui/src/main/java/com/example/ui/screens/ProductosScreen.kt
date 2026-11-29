package com.example.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.Producto

@Composable
internal fun ProductosScreen(
    productos: List<Producto>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Catálogo de productos",
            style = MaterialTheme.typography.titleLarge
        )

        productos.forEach { producto ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        producto.nombre,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("Categoría: ${producto.categoria}")
                    Text("Precio: ${producto.precio.toLong()} CLP")
                    Text(
                        "Ingredientes: " +
                                producto.ingredientes.entries.joinToString {
                                    "${it.key}: ${it.value}"
                                }
                    )
                }
            }
        }
    }
}