package com.example.pizzeriaapp.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Producto
import com.example.pizzeriaapp.model.ResumenPizzeria
import com.example.pizzeriaapp.ui.screens.ClientesScreen
import com.example.pizzeriaapp.ui.screens.InicioScreen
import com.example.pizzeriaapp.ui.screens.PedidosScreen
import com.example.pizzeriaapp.ui.screens.ProductosScreen
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.text.style.TextAlign
import com.example.pizzeriaapp.ui.viewmodel.ResumenPedidoUiState
import com.example.pizzeriaapp.service.IngredienteFaltante
import androidx.compose.material.icons.filled.History
import com.example.pizzeriaapp.model.Actividad
import com.example.pizzeriaapp.ui.screens.HistorialScreen
import com.example.pizzeriaapp.model.PreferenciaEntrega
import com.example.pizzeriaapp.model.TamanoPizza

private enum class SeccionPizzeria(
    val titulo: String,
    val icono: ImageVector
) {
    INICIO("Inicio", Icons.Filled.Home),
    CLIENTES("Clientes", Icons.Filled.People),
    PRODUCTOS("Productos", Icons.Filled.LocalPizza),
    PEDIDOS("Pedidos", Icons.Filled.Receipt),

    HISTORIAL("Historial", Icons.Filled.History)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PizzeriaScreen(
    cargando: Boolean,
    resumen: ResumenPizzeria?,
    error: String?,
    mensaje: String?,
    clientes: List<Cliente>,
    productos: List<Producto>,
    actividades: List<Actividad>,
    faltantesInventario: List<IngredienteFaltante>,
    onValidarInventario: (Producto?, String, TamanoPizza, Set<String>) -> Unit,
    onAbrirGestionPedidos: () -> Unit,
    onAbrirSeguimientoRepartidores: () -> Unit,
    onCerrarSesion: () -> Unit,
    resumenPedido: ResumenPedidoUiState?,
    onRegistrarCliente: (String, String, String, String) -> Boolean,
    onActualizarCliente: (Cliente, String, String, String, String) -> Boolean,
    onEliminarCliente: (Cliente) -> Boolean,
    onRegistrarPedido: (
        Cliente?,
        Producto?,
        String,
        String,
        TamanoPizza,
        Set<String>,
        PreferenciaEntrega
    ) -> Boolean,
    onRecargarResumen: () -> Unit,
    onRecargarHistorial: () -> Unit,
    onLimpiarMensajes: () -> Unit,
    modifier: Modifier = Modifier
) {
    var seccionActual by remember { mutableStateOf(SeccionPizzeria.INICIO) }
    var menuAbierto by remember { mutableStateOf(false) }

    var seccionPendiente by remember {
        mutableStateOf<SeccionPizzeria?>(null)
    }
    var contenidoVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        contenidoVisible = true
    }

    LaunchedEffect(seccionPendiente) {
        val destino = seccionPendiente ?: return@LaunchedEffect

        contenidoVisible = false
        delay(250L)

        seccionActual = destino

        if (destino == SeccionPizzeria.INICIO) {
            onRecargarResumen()
        }

        if (destino == SeccionPizzeria.HISTORIAL) {
            onRecargarHistorial()
        }

        seccionPendiente = null
        contenidoVisible = true
    }

    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }

    var clienteSeleccionado by remember {
        mutableStateOf<Cliente?>(null)
    }

    var clienteEnEdicion by remember {
        mutableStateOf<Cliente?>(null)
    }

    val limpiarFormularioCliente: () -> Unit = {
        clienteEnEdicion = null
        nombre = ""
        email = ""
        telefono = ""
        direccion = ""
    }

    var productoSeleccionado by remember {
        mutableStateOf<Producto?>(null)
    }
    var cantidad by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }

    var tamanoSeleccionado by remember {
        mutableStateOf(TamanoPizza.MEDIANA)
    }
    var ingredientesExcluidos by remember {
        mutableStateOf<Set<String>>(emptySet())
    }
    var preferenciaEntrega by remember {
        mutableStateOf(PreferenciaEntrega.DOMICILIO)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(seccionActual.titulo) },
                actions = {
                    Box {
                        IconButton(onClick = { menuAbierto = true }) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Abrir menú"
                            )
                        }

                        DropdownMenu(
                            expanded = menuAbierto,
                            onDismissRequest = { menuAbierto = false }
                        ) {
                            SeccionPizzeria.values().forEach { seccion ->
                                DropdownMenuItem(
                                    text = { Text(seccion.titulo) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = seccion.icono,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        onLimpiarMensajes()
                                        menuAbierto = false

                                        if (seccion == seccionActual) {
                                            seccionPendiente = null
                                            contenidoVisible = true
                                        } else {
                                            seccionPendiente = seccion
                                        }
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Cerrar sesión") },
                                onClick = {
                                    menuAbierto = false
                                    onLimpiarMensajes()
                                    onCerrarSesion()
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (cargando) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Cargando datos...",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Preparando el resumen de clientes y pedidos.",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            val contenidoModifier = Modifier.padding(innerPadding)

            AnimatedVisibility(
                visible = contenidoVisible,
                enter = fadeIn(
                    initialAlpha = 0f,
                    animationSpec = tween(250)
                ),
                exit = fadeOut(
                    targetAlpha = 0f,
                    animationSpec = tween(250)
                )
            ) {

                when (seccionActual) {
                    SeccionPizzeria.INICIO -> InicioScreen(
                        resumen = resumen,
                        onAbrirRegistroCliente = {
                            onLimpiarMensajes()
                            seccionPendiente = SeccionPizzeria.CLIENTES
                        },
                        onAbrirGestionPedidos = onAbrirGestionPedidos,
                        onAbrirSeguimientoRepartidores = onAbrirSeguimientoRepartidores,
                        modifier = contenidoModifier
                    )

                    SeccionPizzeria.CLIENTES -> ClientesScreen(
                        clientes = clientes,
                        nombre = nombre,
                        onNombreChange = { nombre = it },
                        email = email,
                        onEmailChange = { email = it },
                        telefono = telefono,
                        onTelefonoChange = { telefono = it },
                        direccion = direccion,
                        onDireccionChange = { direccion = it },
                        error = error,
                        mensaje = mensaje,
                        clienteEnEdicion = clienteEnEdicion,
                        onEditar = { cliente ->
                            clienteEnEdicion = cliente
                            nombre = cliente.nombre
                            email = cliente.email
                            telefono = cliente.telefono
                                .replace("+56 (9) ", "9")
                                .replace("-", "")
                            direccion = if (cliente.direccion == "Sin dirección") {
                                ""
                            } else {
                                cliente.direccion
                            }
                            onLimpiarMensajes()
                        },
                        onCancelarEdicion = {
                            limpiarFormularioCliente()
                            onLimpiarMensajes()
                        },
                        onRegistrar = {
                            if (onRegistrarCliente(nombre, email, telefono, direccion)) {
                                limpiarFormularioCliente()
                            }
                        },
                        onActualizar = {
                            val cliente = clienteEnEdicion

                            if (cliente == null) {
                                false
                            } else {
                                val actualizado = onActualizarCliente(
                                    cliente,
                                    nombre,
                                    email,
                                    telefono,
                                    direccion
                                )

                                if (actualizado) {
                                    limpiarFormularioCliente()
                                }

                                actualizado
                            }
                        },
                        onEliminar = { cliente ->
                            val eliminado = onEliminarCliente(cliente)

                            if (eliminado && clienteEnEdicion === cliente) {
                                limpiarFormularioCliente()
                            }

                            eliminado
                        },
                        modifier = contenidoModifier
                    )

                    SeccionPizzeria.PRODUCTOS -> ProductosScreen(
                        productos = productos,
                        modifier = contenidoModifier
                    )

                    SeccionPizzeria.PEDIDOS -> PedidosScreen(
                        clientes = clientes,
                        productos = productos,
                        faltantesInventario = faltantesInventario,
                        clienteSeleccionado = clienteSeleccionado,
                        onClienteSeleccionado = {
                            clienteSeleccionado = it
                            onLimpiarMensajes()
                        },
                        productoSeleccionado = productoSeleccionado,
                        onProductoSeleccionado = { producto ->
                            val nuevoTamano = TamanoPizza.MEDIANA
                            val nuevosIngredientes = emptySet<String>()

                            productoSeleccionado = producto
                            tamanoSeleccionado = nuevoTamano
                            ingredientesExcluidos = nuevosIngredientes

                            onLimpiarMensajes()
                            onValidarInventario(
                                producto,
                                cantidad,
                                nuevoTamano,
                                nuevosIngredientes
                            )
                        },
                        tamanoSeleccionado = tamanoSeleccionado,
                        onTamanoChange = { nuevoTamano ->
                            tamanoSeleccionado = nuevoTamano
                            onLimpiarMensajes()
                            onValidarInventario(
                                productoSeleccionado,
                                cantidad,
                                nuevoTamano,
                                ingredientesExcluidos
                            )
                        },
                        ingredientesExcluidos = ingredientesExcluidos,
                        onIngredientesExcluidosChange = { nuevosIngredientes ->
                            ingredientesExcluidos = nuevosIngredientes
                            onLimpiarMensajes()
                            onValidarInventario(
                                productoSeleccionado,
                                cantidad,
                                tamanoSeleccionado,
                                nuevosIngredientes
                            )
                        },
                        preferenciaEntrega = preferenciaEntrega,
                        onPreferenciaEntregaChange = { nuevaPreferencia ->
                            preferenciaEntrega = nuevaPreferencia
                            onLimpiarMensajes()
                        },
                        cantidad = cantidad,
                        onCantidadChange = { nuevaCantidad ->
                            cantidad = nuevaCantidad
                            onLimpiarMensajes()
                            onValidarInventario(
                                productoSeleccionado,
                                nuevaCantidad,
                                tamanoSeleccionado,
                                ingredientesExcluidos
                            )
                        },
                        resumenPedido = resumenPedido,
                        notas = notas,
                        onNotasChange = {
                            notas = it
                            onLimpiarMensajes()
                        },
                        error = error,
                        mensaje = mensaje,
                        onRegistrar = {
                            val registrado = onRegistrarPedido(
                                clienteSeleccionado,
                                productoSeleccionado,
                                cantidad,
                                notas,
                                tamanoSeleccionado,
                                ingredientesExcluidos,
                                preferenciaEntrega
                            )

                            if (registrado) {
                                productoSeleccionado = null
                                cantidad = ""
                                notas = ""
                                tamanoSeleccionado = TamanoPizza.MEDIANA
                                ingredientesExcluidos = emptySet()
                                preferenciaEntrega = PreferenciaEntrega.DOMICILIO

                                onValidarInventario(
                                    null,
                                    "",
                                    TamanoPizza.MEDIANA,
                                    emptySet()
                                )
                            }
                        },
                        modifier = contenidoModifier
                    )
                    SeccionPizzeria.HISTORIAL -> HistorialScreen(
                        actividades = actividades,
                        onRecargar = onRecargarHistorial,
                        modifier = contenidoModifier
                    )
                }
            }
        }
    }
}