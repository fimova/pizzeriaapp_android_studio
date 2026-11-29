package com.example.pizzeriaapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.model.ResumenPizzeria
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.ui.viewmodel.PizzeriaViewModel
import com.example.pizzeriaapp.model.Pedido

@Composable
fun Greeting(modifier: Modifier = Modifier) {
    val pizzeriaViewModel: PizzeriaViewModel = viewModel()
    val resumen by pizzeriaViewModel.resumen.observeAsState()
    val error by pizzeriaViewModel.error.observeAsState()
    val mensaje by pizzeriaViewModel.mensaje.observeAsState()
    val clientes by pizzeriaViewModel.clientes.observeAsState(emptyList())
    val productos by pizzeriaViewModel.productos.observeAsState(emptyList())
    val cargando by pizzeriaViewModel.cargando.observeAsState(initial = true)
    val ultimoPedido by pizzeriaViewModel.ultimoPedido.observeAsState()

    PizzeriaScreen(
        cargando = cargando,
        resumen = resumen,
        error = error,
        mensaje = mensaje,
        clientes = clientes,
        productos = productos,
        ultimoPedido = ultimoPedido,
        onRegistrarCliente = pizzeriaViewModel::registrarCliente,
        onRegistrarPedido = pizzeriaViewModel::registrarPedido,
        onLimpiarMensajes = pizzeriaViewModel::limpiarMensajes,
        onRecargarResumen = pizzeriaViewModel::recargarResumen,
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
            ultimoPedido = null,
            onRegistrarCliente = { _, _, _, _ -> false },
            onRegistrarPedido = { _, _, _, _ -> false },
            onRecargarResumen = {},
            onLimpiarMensajes = {}
        )
    }
}