package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.data.repository.PizzeriaRepositoryContract
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.Pedido

// definirá qué transiciones son válidas: delega esa decisión al repositorio y al modelo pedido
// luego actualiza la lista observable para que la pantalla refleje el nuevo estado
class GestionPedidosViewModel(
    private val repository: PizzeriaRepositoryContract
) : ViewModel() {

    private val _pedidos =
        MutableLiveData<List<PedidoGestionUiState>>(
            repository.obtenerPedidos().map(::convertirPedido)
        )
    val pedidos: LiveData<List<PedidoGestionUiState>> = _pedidos

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> = _mensaje

    private val _solicitudNotificacion =
        MutableLiveData<SolicitudNotificacionPedido?>(null)
    val solicitudNotificacion: LiveData<SolicitudNotificacionPedido?> =
        _solicitudNotificacion

    fun recargarPedidos() {
        _pedidos.value =
            repository.obtenerPedidos().map(::convertirPedido)
    }

    fun avanzarEstadoPedido(pedidoId: Long): Boolean {
        val pedido = repository.obtenerPedidos()
            .firstOrNull { it.id == pedidoId }

        if (pedido == null) {
            _error.value = "No se encontró el pedido seleccionado."
            _mensaje.value = null
            return false
        }

        val siguienteEstado = pedido.estado.siguiente()

        if (siguienteEstado == null) {
            _error.value = "El pedido ya está entregado y no tiene un estado siguiente."
            _mensaje.value = null
            return false
        }

        val actualizado = repository.cambiarEstadoPedido(
            pedidoId = pedidoId,
            nuevoEstado = siguienteEstado
        )

        if (!actualizado) {
            _error.value = "No se pudo actualizar el estado del pedido."
            _mensaje.value = null
            return false
        }

        _pedidos.value =
            repository.obtenerPedidos().map(::convertirPedido)

        _error.value = null
        _mensaje.value =
            "Pedido #$pedidoId actualizado a ${siguienteEstado.etiqueta}."

        if (
            siguienteEstado == EstadoPedido.EN_CAMINO ||
            siguienteEstado == EstadoPedido.ENTREGADO
        ) {
            _solicitudNotificacion.value = SolicitudNotificacionPedido(
                pedidoId = pedidoId,
                estado = siguienteEstado
            )
        }

        return true
    }

    fun consumirSolicitudNotificacion() {
        _solicitudNotificacion.value = null
    }

    private fun convertirPedido(pedido: Pedido): PedidoGestionUiState {
        val total = pedido.calcularTotal()

        return PedidoGestionUiState(
            id = pedido.id,
            nombreCliente = pedido.cliente.nombre,
            estado = pedido.estado,
            productos = pedido.items.map { item ->
                "${item.producto.nombre} x${item.cantidad}"
            },
            repartidorNombre = pedido.repartidor?.nombre,
            repartidorZona = pedido.repartidor?.zona,
            total = total
        )
    }

    fun limpiarMensajes() {
        _error.value = null
        _mensaje.value = null
    }
}