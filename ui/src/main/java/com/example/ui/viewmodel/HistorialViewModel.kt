package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.data.repository.PizzeriaRepositoryContract
import com.example.pizzeriaapp.model.Actividad

class HistorialViewModel(
    private val repository: PizzeriaRepositoryContract
) : ViewModel() {

    private val _actividades = MutableLiveData<List<Actividad>>(
        repository.obtenerActividades().sortedByDescending { it.id }
    )
    val actividades: LiveData<List<Actividad>> = _actividades

    fun cargarActividades() {
        _actividades.value =
            repository.obtenerActividades().sortedByDescending { it.id }
    }
}