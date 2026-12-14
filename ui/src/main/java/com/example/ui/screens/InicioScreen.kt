package com.example.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.ResumenPizzeria
import androidx.compose.material3.Button
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.pizzeriaapp.ui.R

@Composable
internal fun InicioScreen(
    resumen: ResumenPizzeria?,
    onAbrirRegistroCliente: () -> Unit,
    onAbrirGestionPedidos: () -> Unit,
    onAbrirSeguimientoRepartidores: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_pizzeria),
            contentDescription = "Logotipo de la pizzería",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(72.dp)
                .align(Alignment.CenterHorizontally)
        )
        Text(
            text = "Bienvenidos a la mejor pizzería de la ciudad",
            style = MaterialTheme.typography.headlineSmall
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Resumen", style = MaterialTheme.typography.titleLarge)

                if (resumen == null) {
                    Text("Cargando resumen...")
                } else {
                    Text("Clientes registrados: ${resumen.totalClientes}")
                    Text("Pedidos realizados: ${resumen.totalPedidos}")
                    Text(
                        "Último cliente registrado: " +
                                (resumen.nombreUltimoCliente ?: "Sin registros")
                    )
                }
            }
        }

        Button(
            onClick = onAbrirRegistroCliente,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrar cliente")
        }

        Button(
            onClick = onAbrirGestionPedidos,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ver y gestionar pedidos")
        }

        Button(
            onClick = onAbrirSeguimientoRepartidores,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Seguimiento de repartidores")
        }
    }
}