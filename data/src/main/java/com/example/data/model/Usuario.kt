package com.example.pizzeriaapp.model

// clase padre que hereda cliente y repartidor
open class Usuario(
    open val nombre: String,
    open val telefono: String,
    open val email: String
)