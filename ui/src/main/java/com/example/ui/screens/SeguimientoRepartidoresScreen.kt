package com.example.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.ui.viewmodel.RepartidorSeguimientoUiState
import com.example.pizzeriaapp.ui.viewmodel.SeguimientoRepartidoresViewModel

@Composable
fun SeguimientoRepartidoresRoute(
    viewModelFactory: ViewModelProvider.Factory,
    modifier: Modifier = Modifier
) {
    val seguimientoViewModel: SeguimientoRepartidoresViewModel = viewModel(
        factory = viewModelFactory
    )
    val repartidores by seguimientoViewModel.repartidores.observeAsState(emptyList())

    SeguimientoRepartidoresScreen(
        repartidores = repartidores,
        onActualizar = seguimientoViewModel::recargar,
        modifier = modifier
    )
}

@Composable
fun SeguimientoRepartidoresScreen(
    repartidores: List<RepartidorSeguimientoUiState>,
    onActualizar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Seguimiento de repartidores",
            style = MaterialTheme.typography.headlineSmall
        )

        Text("Aquí se puede seguir a los repartidores. La asignación se realiza cuando un pedido pasa a En camino.")

        Button(
            onClick = onActualizar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Actualizar seguimiento")
        }

        if (repartidores.isEmpty()) {
            Text("No hay repartidores registrados.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(repartidores) { repartidor ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = repartidor.nombre,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text("Zona: ${repartidor.zona}")

                            when {
                                repartidor.pedidoEnCursoId != null -> {
                                    Text("Estado: En camino")
                                    Text(
                                        "Pedido asignado: " +
                                                "#${repartidor.pedidoEnCursoId}"
                                    )
                                }

                                repartidor.disponible -> {
                                    Text("Estado: Disponible")
                                }

                                else -> {
                                    Text("Estado: Ocupado")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}