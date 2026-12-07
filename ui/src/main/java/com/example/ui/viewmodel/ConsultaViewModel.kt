package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.data.repository.PizzeriaRepositoryContract
import com.example.pizzeriaapp.model.Producto

// expone la lista de productos sin agregar una carga asíncrona innecesaria
class ConsultaViewModel(
    repository: PizzeriaRepositoryContract
) : ViewModel() {

    private val _productos =
        MutableLiveData(repository.obtenerProductos())

    val productos: LiveData<List<Producto>> = _productos
}