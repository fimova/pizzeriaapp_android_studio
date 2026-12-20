package com.example.pizzeriaapp.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.Producto
import com.example.pizzeriaapp.ui.viewmodel.PedidoGestionUiState
import com.example.pizzeriaapp.model.PreferenciaEntrega

private enum class OrdenPedidos(val etiqueta: String) {
    ID_DESC("N.º de pedido: mayor a menor"),
    ID_ASC("N.º de pedido: menor a mayor"),
    TOTAL_DESC("Total: mayor a menor"),
    TOTAL_ASC("Total: menor a mayor"),
    CLIENTE("Cliente: A–Z")
}

@Composable
fun GestionPedidosScreen(
    pedidos: List<PedidoGestionUiState>,
    clientes: List<Cliente>,
    productos: List<Producto>,
    error: String?,
    mensaje: String?,
    onAvanzarEstado: (Long) -> Unit,
    onActualizarPedido: (Long, Cliente, Producto, String, String) -> Boolean,
    onEliminarPedido: (Long) -> Boolean,
    onCompartirPedido: (PedidoGestionUiState) -> Unit,
    onMostrarPromocionLocal: () -> Unit,
    onProgramarRecordatorioLocal: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pedidoEnEdicion by remember {
        mutableStateOf<PedidoGestionUiState?>(null)
    }
    var pedidoPendienteEliminar by remember {
        mutableStateOf<PedidoGestionUiState?>(null)
    }
    var busqueda by remember { mutableStateOf("") }
    var estadoFiltro by remember { mutableStateOf<EstadoPedido?>(null) }
    var ordenSeleccionado by remember {
        mutableStateOf(OrdenPedidos.ID_DESC)
    }
    var menuOrdenAbierto by remember { mutableStateOf(false) }

    val textoBusqueda = busqueda.trim()

    val pedidosFiltrados = pedidos
        .filter { pedido ->
            val coincideEstado =
                estadoFiltro == null || pedido.estado == estadoFiltro

            val coincideBusqueda =
                textoBusqueda.isBlank() ||
                        pedido.id.toString().contains(textoBusqueda) ||
                        pedido.nombreCliente.contains(
                            textoBusqueda,
                            ignoreCase = true
                        ) ||
                        pedido.productos.any {
                            it.contains(textoBusqueda, ignoreCase = true)
                        } ||
                        pedido.estado.etiqueta.contains(
                            textoBusqueda,
                            ignoreCase = true
                        ) ||
                        pedido.repartidorNombre?.contains(
                            textoBusqueda,
                            ignoreCase = true
                        ) == true ||
                        pedido.repartidorZona?.contains(
                            textoBusqueda,
                            ignoreCase = true
                        ) == true

            coincideEstado && coincideBusqueda
        }
        .let { filtrados ->
            when (ordenSeleccionado) {
                OrdenPedidos.ID_DESC ->
                    filtrados.sortedByDescending { it.id }

                OrdenPedidos.ID_ASC ->
                    filtrados.sortedBy { it.id }

                OrdenPedidos.TOTAL_DESC ->
                    filtrados.sortedByDescending { it.total.totalFinal }

                OrdenPedidos.TOTAL_ASC ->
                    filtrados.sortedBy { it.total.totalFinal }

                OrdenPedidos.CLIENTE ->
                    filtrados.sortedBy { it.nombreCliente.lowercase() }
            }
        }

    val estadosDisponibles: List<EstadoPedido?> =
        listOf<EstadoPedido?>(null) + EstadoPedido.values().toList()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Gestión de pedidos",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Editar o eliminar está disponible para pedidos en preparación. " +
                    "La edición requiere un solo producto.",
            style = MaterialTheme.typography.bodySmall
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "Notificaciones locales",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "Se mostrarán solo en este dispositivo.",
                    style = MaterialTheme.typography.bodySmall
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onMostrarPromocionLocal,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Promoción")
                    }

                    OutlinedButton(
                        onClick = onProgramarRecordatorioLocal,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Recordatorio (10 s)")
                    }
                }
            }
        }

        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            label = { Text("Buscar por pedido, cliente, producto o estado") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            estadosDisponibles.forEach { estado ->
                FilterChip(
                    selected = estadoFiltro == estado,
                    onClick = { estadoFiltro = estado },
                    label = { Text(estado?.etiqueta ?: "Todos") }
                )
            }
        }

        Box {
            OutlinedButton(onClick = { menuOrdenAbierto = true }) {
                Text("Ordenar: ${ordenSeleccionado.etiqueta}")
            }

            DropdownMenu(
                expanded = menuOrdenAbierto,
                onDismissRequest = { menuOrdenAbierto = false }
            ) {
                OrdenPedidos.values().forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(opcion.etiqueta) },
                        onClick = {
                            ordenSeleccionado = opcion
                            menuOrdenAbierto = false
                        }
                    )
                }
            }
        }

        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        mensaje?.let {
            Text(text = it)
        }

        if (pedidos.isEmpty()) {
            Text("Aún no hay pedidos registrados.")
        } else if (pedidosFiltrados.isEmpty()) {
            Text("No hay pedidos que coincidan con la búsqueda o el filtro.")
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = pedidosFiltrados,
                    key = { pedido -> pedido.id }
                ) { pedido ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = pedido.nombreCliente,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text("Pedido #${pedido.id}")
                            Text("Estado: ${pedido.estado.etiqueta}")

                            if (pedido.preferenciaEntrega == PreferenciaEntrega.RETIRO_EN_LOCAL) {
                                Text("Repartidor: No aplica (retiro en local)")
                            } else if (pedido.repartidorNombre == null) {
                                Text("Repartidor: pendiente de asignación")
                            } else {
                                Text("Repartidor: ${pedido.repartidorNombre}")
                                pedido.repartidorZona?.let {
                                    Text("Zona: $it")
                                }
                            }

                            Text("Productos: ${pedido.productos.joinToString()}")

                            if (pedido.puedeEditar || pedido.puedeEliminar) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (pedido.puedeEditar) {
                                        OutlinedButton(
                                            onClick = {
                                                pedidoEnEdicion = pedido
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Editar")
                                        }
                                    }

                                    if (pedido.puedeEliminar) {
                                        OutlinedButton(
                                            onClick = {
                                                pedidoPendienteEliminar = pedido
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Eliminar")
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    onAvanzarEstado(pedido.id)
                                },
                                enabled = pedido.estado != EstadoPedido.ENTREGADO,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (pedido.estado == EstadoPedido.ENTREGADO) {
                                        "Pedido entregado"
                                    } else {
                                        "Avanzar estado"
                                    }
                                )
                            }

                            OutlinedButton(
                                onClick = { onCompartirPedido(pedido) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Compartir pedido")
                            }
                        }
                    }
                }
            }
        }
    }

    pedidoEnEdicion?.let { pedido ->
        EditarPedidoDialog(
            pedido = pedido,
            clientes = clientes,
            productos = productos,
            error = error,
            onDismiss = { pedidoEnEdicion = null },
            onActualizarPedido = onActualizarPedido
        )
    }

    pedidoPendienteEliminar?.let { pedido ->
        AlertDialog(
            onDismissRequest = {
                pedidoPendienteEliminar = null
            },
            title = {
                Text("Eliminar pedido")
            },
            text = {
                Text(
                    "¿Desea eliminar el pedido #${pedido.id} de " +
                            "${pedido.nombreCliente}? Se devolverá al inventario " +
                            "lo reservado para este pedido."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEliminarPedido(pedido.id)
                        pedidoPendienteEliminar = null
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pedidoPendienteEliminar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun EditarPedidoDialog(
    pedido: PedidoGestionUiState,
    clientes: List<Cliente>,
    productos: List<Producto>,
    error: String?,
    onDismiss: () -> Unit,
    onActualizarPedido: (Long, Cliente, Producto, String, String) -> Boolean
) {
    var clienteSeleccionado by remember(pedido.id) {
        mutableStateOf(pedido.cliente)
    }
    var productoSeleccionado by remember(pedido.id) {
        mutableStateOf(pedido.producto)
    }
    var cantidad by remember(pedido.id) {
        mutableStateOf(pedido.cantidad?.toString() ?: "")
    }
    var notas by remember(pedido.id) {
        mutableStateOf(pedido.notas.orEmpty())
    }

    var menuClientesAbierto by remember { mutableStateOf(false) }
    var menuProductosAbierto by remember { mutableStateOf(false) }

    val cantidadValida =
        cantidad.toIntOrNull()?.let { it in 1..100 } == true

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Editar pedido #${pedido.id}")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { menuClientesAbierto = true },
                        enabled = clientes.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            clienteSeleccionado?.nombre
                                ?: "Seleccionar cliente"
                        )
                    }

                    DropdownMenu(
                        expanded = menuClientesAbierto,
                        onDismissRequest = {
                            menuClientesAbierto = false
                        }
                    ) {
                        clientes.forEach { cliente ->
                            DropdownMenuItem(
                                text = { Text(cliente.nombre) },
                                onClick = {
                                    clienteSeleccionado = cliente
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
                        onDismissRequest = {
                            menuProductosAbierto = false
                        }
                    ) {
                        productos.forEach { producto ->
                            DropdownMenuItem(
                                text = { Text(producto.nombre) },
                                onClick = {
                                    productoSeleccionado = producto
                                    menuProductosAbierto = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = cantidad,
                    onValueChange = { cantidad = it },
                    label = { Text("Cantidad (1–100)") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true,
                    isError = cantidad.isNotBlank() && !cantidadValida,
                    modifier = Modifier.fillMaxWidth()
                )

                if (cantidad.isNotBlank() && !cantidadValida) {
                    Text(
                        text = "La cantidad debe ser un número entero entre 1 y 100.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                OutlinedTextField(
                    value = notas,
                    onValueChange = { notas = it },
                    label = { Text("Notas (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                error?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = clienteSeleccionado != null &&
                        productoSeleccionado != null &&
                        cantidadValida,
                onClick = {
                    val cliente = clienteSeleccionado
                    val producto = productoSeleccionado

                    if (
                        cliente != null &&
                        producto != null &&
                        cantidadValida
                    ) {
                        val actualizado = onActualizarPedido(
                            pedido.id,
                            cliente,
                            producto,
                            cantidad,
                            notas
                        )

                        if (actualizado) {
                            onDismiss()
                        }
                    }
                }
            ) {
                Text("Guardar cambios")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}