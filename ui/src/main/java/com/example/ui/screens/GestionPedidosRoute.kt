package com.example.pizzeriaapp.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.ui.viewmodel.GestionPedidosViewModel
import androidx.compose.runtime.LaunchedEffect
import com.example.pizzeriaapp.ui.viewmodel.SolicitudNotificacionPedido
import com.example.pizzeriaapp.ui.viewmodel.PedidoGestionUiState

// conecta estados y acciones
@Composable
fun GestionPedidosRoute(
    viewModelFactory: ViewModelProvider.Factory,
    onNotificarPedido: (SolicitudNotificacionPedido) -> Unit,
    onCompartirPedido: (PedidoGestionUiState) -> Unit,
    onMostrarPromocionLocal: () -> Unit,
    onProgramarRecordatorioLocal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gestionPedidosViewModel: GestionPedidosViewModel = viewModel(
        factory = viewModelFactory
    )

    val pedidos by gestionPedidosViewModel.pedidos.observeAsState(emptyList())
    val error by gestionPedidosViewModel.error.observeAsState()
    val mensaje by gestionPedidosViewModel.mensaje.observeAsState()
    val solicitudNotificacion by
    gestionPedidosViewModel.solicitudNotificacion.observeAsState()
    val clientes by gestionPedidosViewModel.clientes.observeAsState(emptyList())
    val productos by gestionPedidosViewModel.productos.observeAsState(emptyList())

    LaunchedEffect(Unit) {
        gestionPedidosViewModel.recargarDatos()
    }

    LaunchedEffect(solicitudNotificacion) {
        solicitudNotificacion?.let { solicitud ->
            onNotificarPedido(solicitud)
            gestionPedidosViewModel.consumirSolicitudNotificacion()
        }
    }

    GestionPedidosScreen(
        pedidos = pedidos,
        error = error,
        mensaje = mensaje,
        clientes = clientes,
        productos = productos,
        onAvanzarEstado = { pedidoId ->
            gestionPedidosViewModel.avanzarEstadoPedido(pedidoId)
        },
        onActualizarPedido = { pedidoId, cliente, producto, cantidad, notas ->
            gestionPedidosViewModel.actualizarPedido(
                pedidoId = pedidoId,
                cliente = cliente,
                producto = producto,
                cantidad = cantidad,
                notas = notas
            )
        },
        onEliminarPedido = { pedidoId ->
            gestionPedidosViewModel.eliminarPedido(pedidoId)
        },
        onCompartirPedido = onCompartirPedido,
        onMostrarPromocionLocal = onMostrarPromocionLocal,
        onProgramarRecordatorioLocal = onProgramarRecordatorioLocal,
        modifier = modifier
    )
}