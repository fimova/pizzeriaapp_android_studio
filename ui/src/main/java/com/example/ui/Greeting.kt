package com.example.pizzeriaapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.model.ResumenPizzeria
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.ui.viewmodel.ConsultaViewModel
import com.example.pizzeriaapp.ui.viewmodel.MainViewModel
import com.example.pizzeriaapp.ui.viewmodel.RegistroViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.pizzeriaapp.ui.viewmodel.HistorialViewModel
import com.example.pizzeriaapp.model.PreferenciaEntrega
import com.example.pizzeriaapp.model.TamanoPizza

@Composable
fun Greeting(
    viewModelFactory: ViewModelProvider.Factory,
    onAbrirGestionPedidos: () -> Unit,
    onAbrirSeguimientoRepartidores: () -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mainViewModel: MainViewModel = viewModel(
        factory = viewModelFactory
    )
    val registroViewModel: RegistroViewModel = viewModel(
        factory = viewModelFactory
    )
    val consultaViewModel: ConsultaViewModel = viewModel(
        factory = viewModelFactory
    )

    val historialViewModel: HistorialViewModel = viewModel(
        factory = viewModelFactory
    )

    val resumen by mainViewModel.resumen.observeAsState()
    val cargando by mainViewModel.cargando.observeAsState(initial = true)
    val errorCarga by mainViewModel.error.observeAsState()

    val clientes by registroViewModel.clientes.observeAsState(emptyList())
    val resumenPedido by registroViewModel.resumenPedido.observeAsState()
    val errorRegistro by registroViewModel.error.observeAsState()
    val mensaje by registroViewModel.mensaje.observeAsState()

    val productos by consultaViewModel.productos.observeAsState(emptyList())

    val faltantesInventario by registroViewModel.faltantesInventario
        .observeAsState(emptyList())

    val actividades by historialViewModel.actividades
        .observeAsState(emptyList())

    PizzeriaScreen(
        cargando = cargando,
        resumen = resumen,
        error = errorRegistro ?: errorCarga,
        mensaje = mensaje,
        clientes = clientes,
        productos = productos,
        actividades = actividades,
        faltantesInventario = faltantesInventario,
        onValidarInventario = {
                producto,
                cantidad,
                tamano,
                ingredientesExcluidos ->
            registroViewModel.actualizarValidacionInventario(
                producto = producto,
                cantidadEntrada = cantidad,
                tamano = tamano,
                ingredientesExcluidos = ingredientesExcluidos
            )
        },
        onAbrirGestionPedidos = onAbrirGestionPedidos,
        onAbrirSeguimientoRepartidores = onAbrirSeguimientoRepartidores,
        onCerrarSesion = onCerrarSesion,
        resumenPedido = resumenPedido,
        onRegistrarCliente = { nombre, email, telefono, direccion ->
            val registrado = registroViewModel.registrarCliente(
                nombre = nombre,
                email = email,
                telefono = telefono,
                direccion = direccion
            )

            if (registrado) {
                mainViewModel.actualizarResumen()
            }

            registrado
        },
        onActualizarCliente = { cliente, nombre, email, telefono, direccion ->
            val actualizado = registroViewModel.actualizarCliente(
                cliente = cliente,
                nombre = nombre,
                email = email,
                telefono = telefono,
                direccion = direccion
            )

            if (actualizado) {
                mainViewModel.actualizarResumen()
            }

            actualizado
        },
        onEliminarCliente = { cliente ->
            val eliminado = registroViewModel.eliminarCliente(cliente)

            if (eliminado) {
                mainViewModel.actualizarResumen()
            }

            eliminado
        },
        onRegistrarPedido = {
                cliente,
                producto,
                cantidad,
                notas,
                tamano,
                ingredientesExcluidos,
                preferenciaEntrega ->
            val registrado = registroViewModel.registrarPedido(
                cliente = cliente,
                producto = producto,
                cantidad = cantidad,
                notas = notas,
                tamano = tamano,
                ingredientesExcluidos = ingredientesExcluidos,
                preferenciaEntrega = preferenciaEntrega
            )

            if (registrado) {
                mainViewModel.actualizarResumen()
            }

            registrado
        },
        onRecargarHistorial = historialViewModel::cargarActividades,
        onLimpiarMensajes = registroViewModel::limpiarMensajes,
        onRecargarResumen = mainViewModel::recargarResumen,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PizzeriaAppTheme {
        PizzeriaScreen(
            cargando = false,
            resumen = ResumenPizzeria(
                totalClientes = 0,
                totalPedidos = 0,
                nombreUltimoCliente = null
            ),
            error = null,
            mensaje = null,
            clientes = emptyList(),
            productos = emptyList(),
            actividades = emptyList(),
            faltantesInventario = emptyList(),
            onValidarInventario = { _, _, _, _ -> },
            onAbrirGestionPedidos = {},
            resumenPedido = null,
            onRegistrarCliente = { _, _, _, _ -> false },
            onActualizarCliente = { _, _, _, _, _ -> false },
            onEliminarCliente = { false },
            onRegistrarPedido = { _, _, _, _, _, _, _ -> false },
            onAbrirSeguimientoRepartidores = {},
            onCerrarSesion = {},
            onRecargarResumen = {},
            onRecargarHistorial = {},
            onLimpiarMensajes = {}
        )
    }
}