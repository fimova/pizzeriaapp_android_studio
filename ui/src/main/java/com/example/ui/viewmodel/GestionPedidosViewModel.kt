package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.data.repository.PizzeriaRepositoryContract
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.Pedido
import com.example.data.repository.ResultadoActualizacionPedido
import com.example.data.repository.ResultadoEliminacionPedido
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Producto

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

    private val _clientes = MutableLiveData<List<Cliente>>(
        repository.obtenerClientes()
    )
    val clientes: LiveData<List<Cliente>> = _clientes

    private val _productos = MutableLiveData<List<Producto>>(
        repository.obtenerProductos()
    )
    val productos: LiveData<List<Producto>> = _productos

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

    fun recargarDatos() {
        _clientes.value = repository.obtenerClientes()
        _productos.value = repository.obtenerProductos()
        recargarPedidos()
    }

    fun avanzarEstadoPedido(pedidoId: Long): Boolean {
        val pedido = repository.obtenerPedidos()
            .firstOrNull { it.id == pedidoId }

        if (pedido == null) {
            _error.value = "No se encontró el pedido seleccionado."
            _mensaje.value = null
            return false
        }

        val siguienteEstado =
            pedido.estado.siguiente(pedido.preferenciaEntrega)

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

    fun actualizarPedido(
        pedidoId: Long,
        cliente: Cliente,
        producto: Producto,
        cantidad: String,
        notas: String
    ): Boolean {
        return when (
            val resultado = repository.actualizarPedido(
                pedidoId = pedidoId,
                cliente = cliente,
                producto = producto,
                cantidadEntrada = cantidad,
                notas = notas
            )
        ) {
            is ResultadoActualizacionPedido.Actualizado -> {
                recargarPedidos()
                _error.value = null
                _mensaje.value = "Pedido #$pedidoId actualizado correctamente."
                true
            }

            ResultadoActualizacionPedido.PedidoNoEncontrado -> {
                _error.value = "No se encontró el pedido seleccionado."
                _mensaje.value = null
                false
            }

            ResultadoActualizacionPedido.PedidoNoEditable -> {
                _error.value =
                    "Solo se pueden editar pedidos en preparación con un producto."
                _mensaje.value = null
                false
            }

            ResultadoActualizacionPedido.ClienteNoRegistrado -> {
                _error.value = "El cliente seleccionado ya no está registrado."
                _mensaje.value = null
                false
            }

            ResultadoActualizacionPedido.ProductoNoEncontrado -> {
                _error.value = "El producto seleccionado no está en el catálogo."
                _mensaje.value = null
                false
            }

            ResultadoActualizacionPedido.CantidadInvalida -> {
                _error.value =
                    "La cantidad debe ser un número entero entre 1 y 100."
                _mensaje.value = null
                false
            }

            is ResultadoActualizacionPedido.InventarioInsuficiente -> {
                val detalle = resultado.resultado.faltantes.joinToString("\n") {
                    val faltan = it.cantidadRequerida - it.cantidadDisponible
                    "- ${it.nombre}: faltan $faltan"
                }

                _error.value = "Inventario insuficiente:\n$detalle"
                _mensaje.value = null
                false
            }
        }
    }

    fun eliminarPedido(pedidoId: Long): Boolean {
        return when (repository.eliminarPedido(pedidoId)) {
            ResultadoEliminacionPedido.Eliminado -> {
                recargarPedidos()
                _error.value = null
                _mensaje.value = "Pedido #$pedidoId eliminado correctamente."
                true
            }

            ResultadoEliminacionPedido.PedidoNoEncontrado -> {
                _error.value = "No se encontró el pedido seleccionado."
                _mensaje.value = null
                false
            }

            ResultadoEliminacionPedido.PedidoNoEditable -> {
                _error.value =
                    "Solo se pueden eliminar pedidos en preparación sin repartidor asignado."
                _mensaje.value = null
                false
            }
        }
    }

    fun consumirSolicitudNotificacion() {
        _solicitudNotificacion.value = null
    }

    private fun convertirPedido(pedido: Pedido): PedidoGestionUiState {
        val total = pedido.calcularTotal()
        val itemUnico = pedido.items.singleOrNull()
        val estaEnPreparacion =
            pedido.estado == EstadoPedido.EN_PREPARACION &&
                    pedido.repartidor == null

        return PedidoGestionUiState(
            id = pedido.id,
            nombreCliente = pedido.cliente.nombre,
            estado = pedido.estado,
            preferenciaEntrega = pedido.preferenciaEntrega,
            productos = pedido.items.map { item ->
                "${item.producto.nombre} x${item.cantidad}"
            },
            repartidorNombre = pedido.repartidor?.nombre,
            repartidorZona = pedido.repartidor?.zona,
            total = total,
            cliente = pedido.cliente,
            producto = itemUnico?.producto,
            cantidad = itemUnico?.cantidad,
            notas = pedido.notas,
            puedeEditar = estaEnPreparacion && itemUnico != null,
            puedeEliminar = estaEnPreparacion
        )
    }

    fun limpiarMensajes() {
        _error.value = null
        _mensaje.value = null
    }
}