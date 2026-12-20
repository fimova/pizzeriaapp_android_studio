package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class AccesoViewModel : ViewModel() {

    private val correoDemo = "admin@pizzeria.local"
    private var contrasenaDemo = "Pizza123!"
    private val codigoRecuperacionDemo = "PIZZA2025"

    private val _autenticado = MutableLiveData(false)
    val autenticado: LiveData<Boolean> = _autenticado

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> = _mensaje

    fun iniciarSesion(correo: String, contrasena: String) {
        _error.value = null
        _mensaje.value = null

        val correoIngresado = correo.trim()

        if (
            correoIngresado.equals(correoDemo, ignoreCase = true) &&
            contrasena == contrasenaDemo
        ) {
            _autenticado.value = true
        } else {
            _autenticado.value = false
            _error.value = "El correo o la contraseña son incorrectos."
        }
    }

    fun recuperarContrasena(
        correo: String,
        codigo: String,
        nuevaContrasena: String,
        confirmarContrasena: String
    ): Boolean {
        _error.value = null
        _mensaje.value = null

        if (!correo.trim().equals(correoDemo, ignoreCase = true)) {
            _error.value = "El correo no corresponde a la cuenta de demostración."
            return false
        }

        if (codigo.trim() != codigoRecuperacionDemo) {
            _error.value = "El código local de recuperación es incorrecto."
            return false
        }

        if (nuevaContrasena.length < 6) {
            _error.value = "La nueva contraseña debe tener al menos 6 caracteres."
            return false
        }

        if (nuevaContrasena != confirmarContrasena) {
            _error.value = "Las contraseñas no coinciden."
            return false
        }

        contrasenaDemo = nuevaContrasena
        _mensaje.value = "Contraseña actualizada. Usa la nueva contraseña para iniciar sesión."
        return true
    }

    fun cerrarSesion() {
        _autenticado.value = false
        limpiarMensajes()
    }

    fun limpiarMensajes() {
        _error.value = null
        _mensaje.value = null
    }
}