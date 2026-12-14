package com.example.providerclient

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var resultado by remember {
                mutableStateOf(consultarPedidos())
            }

            MaterialTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Prueba del Content Provider",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Button(
                        onClick = { resultado = consultarPedidos() }
                    ) {
                        Text("Consultar pedidos")
                    }

                    Text(text = resultado)
                }
            }
        }
    }

    private fun consultarPedidos(): String {
        val uri = Uri.parse(
            "content://com.example.pizzeriaapp.provider/pedidos"
        )

        return try {
            val cursor = contentResolver.query(
                uri,
                null,
                null,
                null,
                null
            ) ?: return "El Provider devolvió un cursor vacío."

            cursor.use { datos ->
                val columnaId = datos.getColumnIndexOrThrow("_id")
                val columnaEstado = datos.getColumnIndexOrThrow("estado")
                val columnaProductos = datos.getColumnIndexOrThrow("productos")
                val columnaTotal = datos.getColumnIndexOrThrow("total")

                val pedidos = mutableListOf<String>()

                while (datos.moveToNext()) {
                    val id = datos.getLong(columnaId)
                    val estado = datos.getString(columnaEstado)
                    val productos = datos.getString(columnaProductos)
                    val total = datos.getDouble(columnaTotal)

                    pedidos.add(
                        "Pedido #$id\n" +
                                "Estado: $estado\n" +
                                "Productos: $productos\n" +
                                "Total: $total"
                    )
                }

                if (pedidos.isEmpty()) {
                    "El Provider respondió, pero no hay pedidos disponibles."
                } else {
                    "Pedidos recibidos desde la app de pizzería:\n\n" +
                            pedidos.joinToString("\n\n")
                }
            }
        } catch (e: SecurityException) {
            "Acceso denegado. Revisa el permiso del Provider.\n${e.message}"
        } catch (e: Exception) {
            "Error al consultar el Provider:\n${e.message}"
        }
    }
}