package com.example.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.CategoriaProducto
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.PreferenciaEntrega
import com.example.pizzeriaapp.model.Producto
import com.example.pizzeriaapp.model.TamanoPizza
import com.example.pizzeriaapp.service.IngredienteFaltante
import com.example.pizzeriaapp.ui.viewmodel.ResumenPedidoUiState

@Composable
internal fun PedidosScreen(
    clientes: List<Cliente>,
    productos: List<Producto>,
    clienteSeleccionado: Cliente?,
    onClienteSeleccionado: (Cliente) -> Unit,
    productoSeleccionado: Producto?,
    onProductoSeleccionado: (Producto) -> Unit,
    tamanoSeleccionado: TamanoPizza,
    onTamanoChange: (TamanoPizza) -> Unit,
    ingredientesExcluidos: Set<String>,
    onIngredientesExcluidosChange: (Set<String>) -> Unit,
    preferenciaEntrega: PreferenciaEntrega,
    onPreferenciaEntregaChange: (PreferenciaEntrega) -> Unit,
    faltantesInventario: List<IngredienteFaltante>,
    cantidad: String,
    onCantidadChange: (String) -> Unit,
    resumenPedido: ResumenPedidoUiState?,
    notas: String,
    onNotasChange: (String) -> Unit,
    error: String?,
    mensaje: String?,
    onRegistrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuClientesAbierto by remember { mutableStateOf(false) }
    var menuProductosAbierto by remember { mutableStateOf(false) }
    var menuTamanosAbierto by remember { mutableStateOf(false) }
    var menuEntregaAbierto by remember { mutableStateOf(false) }

    val cantidadNumerica = cantidad.toIntOrNull()
    val cantidadValida =
        cantidadNumerica != null && cantidadNumerica in 1..100

    val errorCantidad = when {
        cantidad.isBlank() -> null
        !cantidadValida ->
            "La cantidad debe ser un número entero entre 1 y 100."

        else -> null
    }

    val formularioCompleto =
        clienteSeleccionado != null &&
                productoSeleccionado != null &&
                cantidadValida

    val ingredientesDisponibles = productoSeleccionado
        ?.ingredientes
        ?.keys
        ?.filterNot { it.equals("masa", ignoreCase = true) }
        .orEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Registrar pedido",
                    style = MaterialTheme.typography.titleLarge
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { menuClientesAbierto = true },
                        enabled = clientes.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            clienteSeleccionado?.nombre
                                ?: if (clientes.isEmpty()) {
                                    "Registra primero un cliente"
                                } else {
                                    "Seleccionar cliente"
                                }
                        )
                    }

                    DropdownMenu(
                        expanded = menuClientesAbierto,
                        onDismissRequest = { menuClientesAbierto = false }
                    ) {
                        clientes.forEach { cliente ->
                            DropdownMenuItem(
                                text = { Text(cliente.nombre) },
                                onClick = {
                                    onClienteSeleccionado(cliente)
                                    menuClientesAbierto = false
                                }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { menuProductosAbierto = true },
                        enabled = productos.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            productoSeleccionado?.nombre
                                ?: "Seleccionar producto"
                        )
                    }

                    DropdownMenu(
                        expanded = menuProductosAbierto,
                        onDismissRequest = { menuProductosAbierto = false }
                    ) {
                        productos.forEach { producto ->
                            DropdownMenuItem(
                                text = { Text(producto.nombre) },
                                onClick = {
                                    onProductoSeleccionado(producto)
                                    menuProductosAbierto = false
                                }
                            )
                        }
                    }
                }

                if (productoSeleccionado?.categoria == CategoriaProducto.PIZZA) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { menuTamanosAbierto = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Tamaño: ${tamanoSeleccionado.etiqueta}")
                        }

                        DropdownMenu(
                            expanded = menuTamanosAbierto,
                            onDismissRequest = {
                                menuTamanosAbierto = false
                            }
                        ) {
                            TamanoPizza.values().forEach { tamano ->
                                DropdownMenuItem(
                                    text = { Text(tamano.etiqueta) },
                                    onClick = {
                                        onTamanoChange(tamano)
                                        menuTamanosAbierto = false
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        "La pizza Familiar cuesta y consume el doble que la Mediana.",
                        style = MaterialTheme.typography.bodySmall
                    )

                    if (ingredientesDisponibles.isNotEmpty()) {
                        Text("Marca los ingredientes que deseas quitar:")

                        ingredientesDisponibles.forEach { ingrediente ->
                            val estaExcluido =
                                ingredientesExcluidos.any {
                                    it.equals(ingrediente, ignoreCase = true)
                                }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = estaExcluido,
                                    onCheckedChange = { marcado ->
                                        val nuevosIngredientes =
                                            if (marcado) {
                                                ingredientesExcluidos + ingrediente
                                            } else {
                                                ingredientesExcluidos
                                                    .filterNot {
                                                        it.equals(
                                                            ingrediente,
                                                            ignoreCase = true
                                                        )
                                                    }
                                                    .toSet()
                                            }

                                        onIngredientesExcluidosChange(
                                            nuevosIngredientes
                                        )
                                    }
                                )

                                Text("Sin $ingrediente")
                            }
                        }

                        Text(
                            "La masa es obligatoria y no se puede quitar.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { menuEntregaAbierto = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Preferencia de entrega: " +
                                    preferenciaEntrega.etiqueta
                        )
                    }

                    DropdownMenu(
                        expanded = menuEntregaAbierto,
                        onDismissRequest = {
                            menuEntregaAbierto = false
                        }
                    ) {
                        PreferenciaEntrega.values().forEach { preferencia ->
                            DropdownMenuItem(
                                text = { Text(preferencia.etiqueta) },
                                onClick = {
                                    onPreferenciaEntregaChange(preferencia)
                                    menuEntregaAbierto = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = cantidad,
                    onValueChange = onCantidadChange,
                    isError = errorCantidad != null,
                    label = { Text("Cantidad (1–100) *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )

                if (errorCantidad != null) {
                    Text(
                        text = errorCantidad,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (faltantesInventario.isNotEmpty()) {
                    Text(
                        text = "Inventario insuficiente:",
                        color = MaterialTheme.colorScheme.error
                    )

                    faltantesInventario.forEach { faltante ->
                        val faltan =
                            faltante.cantidadRequerida -
                                    faltante.cantidadDisponible

                        Text(
                            text = "• ${faltante.nombre}: faltan $faltan",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                OutlinedTextField(
                    value = notas,
                    onValueChange = onNotasChange,
                    label = { Text("Notas (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                error?.let { textoError ->
                    val yaMostradoEnTiempoReal =
                        textoError.startsWith("Inventario insuficiente:") &&
                                faltantesInventario.isNotEmpty()

                    if (!yaMostradoEnTiempoReal) {
                        Text(
                            text = textoError,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                mensaje?.let { Text(it) }

                Button(
                    onClick = onRegistrar,
                    enabled = formularioCompleto &&
                            faltantesInventario.isEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Registrar pedido")
                }

                ResumenPedidoCard(resumenPedido = resumenPedido)
            }
        }
    }
}