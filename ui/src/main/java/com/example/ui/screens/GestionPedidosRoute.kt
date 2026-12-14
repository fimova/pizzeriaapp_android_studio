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
        onAvanzarEstado = { pedidoId ->
            gestionPedidosViewModel.avanzarEstadoPedido(pedidoId)
        },
        onCompartirPedido = onCompartirPedido,
        modifier = modifier
    )
}