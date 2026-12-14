package com.example.pizzeriaapp.provider

import com.example.pizzeriaapp.PizzeriaApplication
import android.content.ContentProvider
import android.content.ContentResolver
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.content.UriMatcher
import com.example.data.repository.PizzeriaRepositoryContract
import com.example.pizzeriaapp.provider.PedidosProviderContract

class PedidosContentProvider : ContentProvider() {

    private lateinit var repository: PizzeriaRepositoryContract

    private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
        addURI(
            PedidosProviderContract.AUTHORITY,
            PedidosProviderContract.PATH_PEDIDOS,
            MATCH_PEDIDOS
        )
    }

    override fun onCreate(): Boolean {
        val pizzeriaApplication =
            context?.applicationContext as? PizzeriaApplication
                ?: return false

        repository = pizzeriaApplication.pizzeriaRepository
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        if (uriMatcher.match(uri) != MATCH_PEDIDOS) {
            throw IllegalArgumentException("URI no soportada: $uri")
        }

        if (!selection.isNullOrBlank() || !selectionArgs.isNullOrEmpty()) {
            throw IllegalArgumentException(
                "El proveedor devuelve todos los pedidos y no admite filtros."
            )
        }

        if (!sortOrder.isNullOrBlank()) {
            throw IllegalArgumentException(
                "El proveedor no admite ordenar resultados."
            )
        }

        val columnas = projection?.toList() ?: COLUMNAS
        val columnasDesconocidas = columnas.filterNot { it in COLUMNAS }

        require(columnasDesconocidas.isEmpty()) {
            "Columnas no soportadas: ${columnasDesconocidas.joinToString()}"
        }

        val cursor = MatrixCursor(columnas.toTypedArray())

        repository.obtenerPedidos().forEach { pedido ->
            val productos = pedido.items.joinToString(separator = "; ") { item ->
                "${item.producto.nombre} x${item.cantidad}"
            }

            val valores = columnas.map { columna ->
                when (columna) {
                    PedidosProviderContract.Columns.ID -> pedido.id
                    PedidosProviderContract.Columns.ESTADO ->
                        pedido.estado.etiqueta
                    PedidosProviderContract.Columns.FECHA ->
                        pedido.fechaPedido.toString()
                    PedidosProviderContract.Columns.PRODUCTOS -> productos
                    PedidosProviderContract.Columns.TOTAL ->
                        pedido.calcularTotal().totalFinal
                    else -> null
                }
            }

            cursor.addRow(valores)
        }

        return cursor
    }

    override fun getType(uri: Uri): String? {
        if (uriMatcher.match(uri) != MATCH_PEDIDOS) {
            throw IllegalArgumentException("URI no soportada: $uri")
        }

        return "${ContentResolver.CURSOR_DIR_BASE_TYPE}/" +
                "vnd.${PedidosProviderContract.AUTHORITY}." +
                PedidosProviderContract.PATH_PEDIDOS
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        throw UnsupportedOperationException("El proveedor es de solo lectura.")
    }

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        throw UnsupportedOperationException("El proveedor es de solo lectura.")
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        throw UnsupportedOperationException("El proveedor es de solo lectura.")
    }

    companion object {
        private const val MATCH_PEDIDOS = 1

        private val COLUMNAS = listOf(
            PedidosProviderContract.Columns.ID,
            PedidosProviderContract.Columns.ESTADO,
            PedidosProviderContract.Columns.FECHA,
            PedidosProviderContract.Columns.PRODUCTOS,
            PedidosProviderContract.Columns.TOTAL
        )
    }
}