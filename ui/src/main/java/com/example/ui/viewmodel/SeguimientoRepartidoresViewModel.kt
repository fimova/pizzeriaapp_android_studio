package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.data.repository.PizzeriaRepositoryContract
import com.example.pizzeriaapp.model.EstadoPedido

data class RepartidorSeguimientoUiState(
    val nombre: String,
    val zona: String,
    val disponible: Boolean,
    val pedidoEnCursoId: Long?
)

class SeguimientoRepartidoresViewModel(
    private val repository: PizzeriaRepositoryContract
) : ViewModel() {

    private val _repartidores =
        MutableLiveData<List<RepartidorSeguimientoUiState>>(emptyList())

    val repartidores: LiveData<List<RepartidorSeguimientoUiState>> =
        _repartidores

    init {
        recargar()
    }

    fun recargar() {
        val pedidos = repository.obtenerPedidos()

        _repartidores.value = repository.obtenerRepartidores().map { repartidor ->
            val pedidoEnCurso = pedidos.firstOrNull { pedido ->
                pedido.repartidor === repartidor &&
                        pedido.estado == EstadoPedido.EN_CAMINO
            }

            RepartidorSeguimientoUiState(
                nombre = repartidor.nombre,
                zona = repartidor.zona,
                disponible = repartidor.disponible,
                pedidoEnCursoId = pedidoEnCurso?.id
            )
        }
    }
}