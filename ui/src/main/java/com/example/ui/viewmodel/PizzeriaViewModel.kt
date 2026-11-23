package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.model.ResumenPizzeria
import com.example.pizzeriaapp.service.ejecutarDemostracionPizzeria
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PizzeriaViewModel : ViewModel() {

    private val _resumen = MutableLiveData<ResumenPizzeria?>()
    val resumen: LiveData<ResumenPizzeria?> = _resumen

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun agregarRegistroDePrueba() {
        val resumenActual = _resumen.value ?: return
        val nuevoTotalClientes = resumenActual.totalClientes + 1

        _resumen.value = resumenActual.copy(
            totalClientes = nuevoTotalClientes,
            totalPedidos = resumenActual.totalPedidos + 1,
            nombreUltimoCliente = "Cliente de prueba $nuevoTotalClientes"
        )
    }

    init {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _resumen.postValue(ejecutarDemostracionPizzeria())
            } catch (error: Exception) {
                _error.postValue(
                    error.message ?: "No se pudo cargar el resumen."
                )
            }
        }
    }
}