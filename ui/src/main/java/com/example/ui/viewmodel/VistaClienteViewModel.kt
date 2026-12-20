package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.data.repository.PizzeriaRepositoryContract
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Pedido

// comprobación de correo y teléfono es solo una identificación local para la demo
class VistaClienteViewModel(
    private val repository: PizzeriaRepositoryContract
) : ViewModel() {

    private val _cliente = MutableLiveData<Cliente?>(null)
    val cliente: LiveData<Cliente?> = _cliente

    private val _pedidos = MutableLiveData<List<Pedido>>(emptyList())
    val pedidos: LiveData<List<Pedido>> = _pedidos

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun identificarCliente(correo: String, telefono: String): Boolean {
        _error.value = null

        val correoIngresado = correo.trim()
        val telefonoIngresado = normalizarTelefono(telefono)

        if (correoIngresado.isBlank()) {
            _error.value = "Ingresa el correo registrado."
            return false
        }

        if (telefonoIngresado.length != 9 || !telefonoIngresado.startsWith("9")) {
            _error.value = "Ingresa el teléfono registrado, con sus 9 dígitos."
            return false
        }

        val clienteEncontrado = repository.obtenerClientes().firstOrNull {
            it.email.trim().equals(correoIngresado, ignoreCase = true) &&
                    normalizarTelefono(it.telefono) == telefonoIngresado
        }

        if (clienteEncontrado == null) {
            _error.value = "No se encontró un cliente con esos datos registrados."
            return false
        }

        _cliente.value = clienteEncontrado
        cargarPedidos(clienteEncontrado)
        return true
    }

    fun recargarPedidos() {
        _cliente.value?.let(::cargarPedidos)
    }

    fun cerrarSesion() {
        _cliente.value = null
        _pedidos.value = emptyList()
        _error.value = null
    }

    fun limpiarError() {
        _error.value = null
    }

    private fun cargarPedidos(cliente: Cliente) {
        _pedidos.value = repository.obtenerPedidos()
            .filter { pedido ->
                pedido.cliente.email.trim().equals(
                    cliente.email.trim(),
                    ignoreCase = true
                )
            }
            .sortedWith(
                compareByDescending<Pedido> { it.fechaPedido }
                    .thenByDescending { it.id }
            )
    }

    private fun normalizarTelefono(telefono: String): String {
        val digitos = telefono.filter { it.isDigit() }

        return if (digitos.startsWith("56") && digitos.length > 9) {
            digitos.drop(2)
        } else {
            digitos
        }
    }
}