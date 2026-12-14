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

@Composable
fun Greeting(
    viewModelFactory: ViewModelProvider.Factory,
    onAbrirGestionPedidos: () -> Unit,
    onAbrirSeguimientoRepartidores: () -> Unit,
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

    PizzeriaScreen(
        cargando = cargando,
        resumen = resumen,
        error = errorRegistro ?: errorCarga,
        mensaje = mensaje,
        clientes = clientes,
        productos = productos,
        faltantesInventario = faltantesInventario,
        onValidarInventario = registroViewModel::actualizarValidacionInventario,
        onAbrirGestionPedidos = onAbrirGestionPedidos,
        onAbrirSeguimientoRepartidores = onAbrirSeguimientoRepartidores,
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
        onRegistrarPedido = { cliente, producto, cantidad, notas ->
            val registrado = registroViewModel.registrarPedido(
                cliente = cliente,
                producto = producto,
                cantidad = cantidad,
                notas = notas
            )

            if (registrado) {
                mainViewModel.actualizarResumen()
            }

            registrado
        },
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
            faltantesInventario = emptyList(),
            onValidarInventario = { _, _ -> },
            onAbrirGestionPedidos = {},
            resumenPedido = null,
            onRegistrarCliente = { _, _, _, _ -> false },
            onRegistrarPedido = { _, _, _, _ -> false },
            onAbrirSeguimientoRepartidores = {},
            onRecargarResumen = {},
            onLimpiarMensajes = {}
        )
    }
}