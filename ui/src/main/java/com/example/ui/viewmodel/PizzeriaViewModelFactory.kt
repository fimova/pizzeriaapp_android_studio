package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.data.repository.PizzeriaRepositoryContract

// ensambla los ViewModels y les entrega la misma instancia compartida del repositorio.
class PizzeriaViewModelFactory(
    private val repository: PizzeriaRepositoryContract
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>,
        extras: CreationExtras
    ): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }

        if (modelClass.isAssignableFrom(RegistroViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RegistroViewModel(repository) as T
        }

        if (modelClass.isAssignableFrom(ConsultaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ConsultaViewModel(repository) as T
        }

        if (modelClass.isAssignableFrom(GestionPedidosViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GestionPedidosViewModel(repository) as T
        }

        if (
            modelClass.isAssignableFrom(
                SeguimientoRepartidoresViewModel::class.java
            )
        ) {
            @Suppress("UNCHECKED_CAST")
            return SeguimientoRepartidoresViewModel(repository) as T
        }

        if (modelClass.isAssignableFrom(AccesoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AccesoViewModel() as T
        }

        if (modelClass.isAssignableFrom(HistorialViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HistorialViewModel(repository) as T
        }

        if (modelClass.isAssignableFrom(VistaClienteViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VistaClienteViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "ViewModel desconocido: ${modelClass.name}"
        )
    }
}