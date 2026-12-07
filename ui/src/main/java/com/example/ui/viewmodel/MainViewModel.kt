package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.PizzeriaRepositoryContract
import com.example.pizzeriaapp.model.ResumenPizzeria
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// encargada del resumen y las cargas
class MainViewModel(
    private val repository: PizzeriaRepositoryContract
) : ViewModel() {

    private val _cargando = MutableLiveData(true)
    val cargando: LiveData<Boolean> = _cargando

    private val _resumen = MutableLiveData<ResumenPizzeria?>()
    val resumen: LiveData<ResumenPizzeria?> = _resumen

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        viewModelScope.launch {
            try {
                _resumen.value = withContext(Dispatchers.IO) {
                    repository.obtenerResumen()
                }
            } catch (exception: Exception) {
                _error.value =
                    exception.message ?: "No se pudo cargar el resumen."
            } finally {
                _cargando.value = false
            }
        }
    }

    // actualiza el resumen cuando se registra un cliente o un pedido
    fun actualizarResumen() {
        _resumen.value = repository.obtenerResumen()
    }

    fun recargarResumen() {
        if (_cargando.value == true) return

        viewModelScope.launch {
            _cargando.value = true
            _error.value = null

            try {
                _resumen.value = withContext(Dispatchers.IO) {
                    repository.obtenerResumen()
                }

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
}