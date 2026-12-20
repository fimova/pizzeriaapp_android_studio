package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.data.repository.PizzeriaRepositoryContract
import com.example.data.repository.ResultadoRegistroPedido
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.model.Producto
import com.example.pizzeriaapp.service.IngredienteFaltante
import androidx.lifecycle.map
import com.example.data.repository.ResultadoActualizacionCliente
import com.example.data.repository.ResultadoEliminacionCliente
import com.example.pizzeriaapp.model.PreferenciaEntrega
import com.example.pizzeriaapp.model.TamanoPizza

// maneja la lista de clientes, el último pedido, los mensajes y las acciones de registro
class RegistroViewModel(
    private val repository: PizzeriaRepositoryContract
) : ViewModel() {

    private val _clientes = MutableLiveData<List<Cliente>>().apply {
        value = repository.obtenerClientes()
    }
    val clientes: LiveData<List<Cliente>> = _clientes

    private val _ultimoPedido =
        MutableLiveData<Pedido?>(repository.obtenerUltimoPedido())
    val ultimoPedido: LiveData<Pedido?> = _ultimoPedido

    val resumenPedido: LiveData<ResumenPedidoUiState?> =
        _ultimoPedido.map { pedido: Pedido? ->
            pedido?.let { crearResumenPedidoUiState(it) }
        }

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> = _mensaje

    private val _faltantesInventario =
        MutableLiveData<List<IngredienteFaltante>>(emptyList())

    val faltantesInventario: LiveData<List<IngredienteFaltante>> =
        _faltantesInventario

    fun registrarCliente(
        nombre: String,
        email: String,
        telefono: String,
        direccion: String
    ): Boolean {
        val cantidadAntes = repository.obtenerClientes().size

        val cliente = repository.registrarCliente(
            nombre = nombre,
            email = email,
            telefono = telefono,
            direccion = direccion
        )

        if (cliente == null) {
            _error.value =
                "Completa los campos obligatorios y verifica el correo y el teléfono."
            _mensaje.value = null
            return false
        }

        _clientes.value = repository.obtenerClientes()
        _error.value = null
        _mensaje.value =
            if (_clientes.value.orEmpty().size > cantidadAntes) {
                "Cliente registrado correctamente."
            } else {
                "Cliente ya registrado."
            }

        return true
    }

    fun actualizarCliente(
        cliente: Cliente,
        nombre: String,
        email: String,
        telefono: String,
        direccion: String
    ): Boolean {
        return when (
            repository.actualizarCliente(
                cliente = cliente,
                nombre = nombre,
                email = email,
                telefono = telefono,
                direccion = direccion
            )
        ) {
            ResultadoActualizacionCliente.Actualizado -> {
                _clientes.value = repository.obtenerClientes()
                _error.value = null
                _mensaje.value = "Cliente actualizado correctamente"
                true
            }

            ResultadoActualizacionCliente.ClienteNoRegistrado -> {
                _error.value = "El cliente seleccionado ya no está registrado"
                _mensaje.value = null
                false
            }

            ResultadoActualizacionCliente.DatosInvalidos -> {
                _error.value = "Revisa el nombre, correo y teléfono del cliente."
                _mensaje.value = null
                false
            }

            ResultadoActualizacionCliente.ClienteDuplicado -> {
                _error.value = "Ya existe un cliente con ese nombre y correo."
                _mensaje.value = null
                false
            }
        }
    }

    fun eliminarCliente(cliente: Cliente): Boolean {
        return when (repository.eliminarCliente(cliente)) {
            ResultadoEliminacionCliente.Eliminado -> {
                _clientes.value = repository.obtenerClientes()
                _error.value = null
                _mensaje.value = "Cliente eliminado correctamente"
                true
            }

            ResultadoEliminacionCliente.ClienteNoRegistrado -> {
                _error.value = "El cliente seleccionado ya no está registrado."
                _mensaje.value = null
                false
            }

            ResultadoEliminacionCliente.ClienteConPedidos -> {
                _error.value = "No se puede eliminar un cliente que tiene pedidos."
                _mensaje.value = null
                false
            }
        }
    }

    fun actualizarValidacionInventario(
        producto: Producto?,
        cantidadEntrada: String
    ) {
        actualizarValidacionInventario(
            producto = producto,
            cantidadEntrada = cantidadEntrada,
            tamano = TamanoPizza.MEDIANA,
            ingredientesExcluidos = emptySet()
        )
    }

    fun actualizarValidacionInventario(
        producto: Producto?,
        cantidadEntrada: String,
        tamano: TamanoPizza,
        ingredientesExcluidos: Set<String>
    ) {
        val cantidad = cantidadEntrada.toIntOrNull()

        if (producto == null || cantidad == null || cantidad !in 1..100) {
            _faltantesInventario.value = emptyList()
            return
        }

        _faltantesInventario.value = repository.obtenerFaltantesInventario(
            producto = producto,
            cantidad = cantidad,
            tamano = tamano,
            ingredientesExcluidos = ingredientesExcluidos
        )
    }

    fun registrarPedido(
        cliente: Cliente?,
        producto: Producto?,
        cantidad: String,
        notas: String
    ): Boolean {
        return registrarPedido(
            cliente = cliente,
            producto = producto,
            cantidad = cantidad,
            notas = notas,
            tamano = TamanoPizza.MEDIANA,
            ingredientesExcluidos = emptySet(),
            preferenciaEntrega = PreferenciaEntrega.DOMICILIO
        )
    }

    fun registrarPedido(
        cliente: Cliente?,
        producto: Producto?,
        cantidad: String,
        notas: String,
        tamano: TamanoPizza,
        ingredientesExcluidos: Set<String>,
        preferenciaEntrega: PreferenciaEntrega
    ): Boolean {
        if (cliente == null) {
            _error.value = "Selecciona un cliente."
            _mensaje.value = null
            return false
        }

        if (producto == null) {
            _error.value = "Selecciona un producto."
            _mensaje.value = null
            return false
        }

        return when (
            val resultado = repository.registrarPedido(
                cliente = cliente,
                producto = producto,
                cantidadEntrada = cantidad,
                notas = notas,
                tamano = tamano,
                ingredientesExcluidos = ingredientesExcluidos,
                preferenciaEntrega = preferenciaEntrega
            )
        ) {
            is ResultadoRegistroPedido.Registrado -> {
                _ultimoPedido.value = resultado.pedido
                _error.value = null
                _mensaje.value =
                    "Pedido #${resultado.pedido.id} registrado correctamente"
                true
            }

            is ResultadoRegistroPedido.InventarioInsuficiente -> {
                val detalle = resultado.resultado.faltantes.joinToString("\n") {
                    val faltan = it.cantidadRequerida - it.cantidadDisponible
                    "- ${it.nombre}: faltan $faltan"
                }

                _error.value = "Inventario insuficiente:\n$detalle"
                _mensaje.value = null
                false
            }

            ResultadoRegistroPedido.CantidadInvalida -> {
                _error.value =
                    "La cantidad debe ser un número entero entre 1 y 100."
                _mensaje.value = null
                false
            }

            ResultadoRegistroPedido.ClienteNoRegistrado -> {
                _error.value = "El cliente seleccionado no está registrado."
                _mensaje.value = null
                false
            }

            ResultadoRegistroPedido.ProductoNoEncontrado -> {
                _error.value = "El producto seleccionado no está en el catálogo."
                _mensaje.value = null
                false
            }
        }
    }

    fun limpiarMensajes() {
        _error.value = null
        _mensaje.value = null
    }
}

private fun crearResumenPedidoUiState(
    pedido: Pedido
): ResumenPedidoUiState {
    val total = pedido.calcularTotal()

    val motivoDescuento = when {
        total.descuentoPorCantidad &&
                total.descuentoPorPromocion ->
            "por cantidad y promoción; se aplica una sola vez"

        total.descuentoPorCantidad ->
            "por cantidad"

        total.descuentoPorPromocion ->
            "por promoción vigente"

        else ->
            "no aplica"
    }

    val promocionVigente =
        pedido.promocion?.estaVigente(pedido.fechaPedido) == true

    return ResumenPedidoUiState(
        pedido = pedido,
        total = total,
        promocionVigente = promocionVigente,
        motivoDescuento = motivoDescuento
    )
}