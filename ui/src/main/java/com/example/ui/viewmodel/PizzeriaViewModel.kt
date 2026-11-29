package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.data.repository.PizzeriaRepository
import com.example.data.repository.ResultadoRegistroPedido
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Producto
import com.example.pizzeriaapp.model.ResumenPizzeria
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import com.example.pizzeriaapp.model.Pedido

class PizzeriaViewModel : ViewModel() {

    private val repository = PizzeriaRepository()
    private val _cargando = MutableLiveData(true)
    val cargando: LiveData<Boolean> = _cargando

    private val _resumen = MutableLiveData<ResumenPizzeria?>()
    val resumen: LiveData<ResumenPizzeria?> = _resumen

    private val _clientes = MutableLiveData<List<Cliente>>().apply {
        value = emptyList()
    }
    val clientes: LiveData<List<Cliente>> = _clientes

    private val _productos = MutableLiveData<List<Producto>>().apply {
        value = emptyList()
    }
    val productos: LiveData<List<Producto>> = _productos

    private val _ultimoPedido = MutableLiveData<Pedido?>(null)
    val ultimoPedido: LiveData<Pedido?> = _ultimoPedido

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> = _mensaje

    init {
        viewModelScope.launch {
            try {
                val (resumenInicial, clientesIniciales, productosIniciales) =
                    withContext(Dispatchers.IO) {
                        Triple(
                            repository.obtenerResumen(),
                            repository.obtenerClientes(),
                            repository.obtenerProductos()
                        )
                    }

                _resumen.value = resumenInicial
                _clientes.value = clientesIniciales
                _productos.value = productosIniciales
            } catch (exception: Exception) {
                _error.value =
                    exception.message ?: "No se pudieron cargar los datos."
            } finally {
                _cargando.value = false
            }
        }
    }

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
        _resumen.value = repository.obtenerResumen()
        _error.value = null
        _mensaje.value =
            if (_clientes.value.orEmpty().size > cantidadAntes) {
                "Cliente registrado correctamente."
            } else {
                "Cliente ya registrado."
            }

        return true
    }

    fun registrarPedido(
        cliente: Cliente?,
        producto: Producto?,
        cantidad: String,
        notas: String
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
                notas = notas
            )
        ) {
            is ResultadoRegistroPedido.Registrado -> {
                _resumen.value = repository.obtenerResumen()
                _ultimoPedido.value = resultado.pedido
                _error.value = null
                _mensaje.value =
                    "Pedido #${resultado.pedido.id} registrado correctamente."
                true
            }

            is ResultadoRegistroPedido.InventarioInsuficiente -> {
                val detalle = resultado.resultado.faltantes.joinToString("\n") {
                    val faltan =
                        it.cantidadRequerida - it.cantidadDisponible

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

    fun recargarResumen() {
        if (_cargando.value == true) return

        viewModelScope.launch {
            _cargando.value = true
            _error.value = null

            try {
                val (resumenActual, clientesActuales, productosActuales) =
                    withContext(Dispatchers.IO) {
                        Triple(
                            repository.obtenerResumen(),
                            repository.obtenerClientes(),
                            repository.obtenerProductos()
                        )
                    }

                _resumen.value = resumenActual
                _clientes.value = clientesActuales
                _productos.value = productosActuales
                _ultimoPedido.value = repository.obtenerUltimoPedido()

                // duración mínima para que el indicador no desaparezca de inmediato
                delay(400L)
            } catch (exception: Exception) {
                _error.value =
                    exception.message ?: "No se pudo actualizar el resumen."
            } finally {
                _cargando.value = false
            }
        }
    }

    fun limpiarMensajes() {
        _error.value = null
        _mensaje.value = null
    }
}