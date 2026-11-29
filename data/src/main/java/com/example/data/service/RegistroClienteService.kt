package com.example.pizzeriaapp.service

import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.utils.validarEmail
import com.example.pizzeriaapp.utils.validarTelefono

// registra un cliente con datos recibidos
fun crearClienteValidado(
    nombreEntrada: String,
    emailEntrada: String,
    telefonoEntrada: String,
    direccionEntrada: String,
    clientesRegistrados: MutableSet<Cliente>
): Cliente? {
    val nombre = nombreEntrada.trim()
    val direccion = direccionEntrada.trim().ifBlank { "Sin dirección" }

    if (nombre.isBlank()) return null

    val email = validarEmail(emailEntrada) ?: return null
    val telefono = validarTelefono(telefonoEntrada) ?: return null

    val clienteExistente = clientesRegistrados.firstOrNull {
        it.nombre == nombre && it.email == email
    }
    if (clienteExistente != null) return clienteExistente

    val nuevoCliente = Cliente(nombre, telefono, email, direccion)
    clientesRegistrados.add(nuevoCliente)
    return nuevoCliente
}