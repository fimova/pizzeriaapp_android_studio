package com.example.pizzeriaapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.model.ResumenPizzeria
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.ui.viewmodel.PizzeriaViewModel

@Composable
fun Greeting(modifier: Modifier = Modifier) {
    val pizzeriaViewModel: PizzeriaViewModel = viewModel()
    val resumen by pizzeriaViewModel.resumen.observeAsState()
    val error by pizzeriaViewModel.error.observeAsState()

    GreetingContent(
        resumen = resumen,
        error = error,
        onAgregarRegistro = { pizzeriaViewModel.agregarRegistroDePrueba() },
        modifier = modifier
    )
}

@Composable
private fun GreetingContent(
    resumen: ResumenPizzeria?,
    error: String?,
    onAgregarRegistro: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Bienvenidos a la mejor pizzería de la ciudad")

        when {
            error != null -> Text("No se pudo cargar el resumen: $error")
            resumen == null -> Text("Cargando resumen...")
            else -> {
                Text("Clientes registrados: ${resumen.totalClientes}")
                Text("Pedidos realizados: ${resumen.totalPedidos}")
                Text(
                    "Último cliente registrado: " +
                            (resumen.nombreUltimoCliente ?: "Sin clientes registrados")
                )

                // agrega un cliente y un pedido simulados para actualizar el resumen
                Button(onClick = onAgregarRegistro) {
                    Text("Agregar registro de prueba")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PizzeriaAppTheme {
        GreetingContent(
            resumen = ResumenPizzeria(
                totalClientes = 1,
                totalPedidos = 1,
                nombreUltimoCliente = "Cliente de prueba"
            ),
            error = null,
            onAgregarRegistro = {}
        )
    }
}