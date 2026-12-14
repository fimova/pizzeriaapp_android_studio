package com.example.pizzeriaapp.provider

import android.net.Uri

object PedidosProviderContract {
    const val AUTHORITY = "com.example.pizzeriaapp.provider"
    const val PATH_PEDIDOS = "pedidos"

    const val READ_PERMISSION =
        "com.example.pizzeriaapp.permission.READ_PEDIDOS"

    val CONTENT_URI: Uri =
        Uri.parse("content://$AUTHORITY/$PATH_PEDIDOS")

    object Columns {
        const val ID = "_id"
        const val ESTADO = "estado"
        const val FECHA = "fecha"
        const val PRODUCTOS = "productos"
        const val TOTAL = "total"
    }
}