package com.example.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.Cliente

@Composable
internal fun ClientesScreen(
    clientes: List<Cliente>,
    nombre: String,
    onNombreChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    telefono: String,
    onTelefonoChange: (String) -> Unit,
    direccion: String,
    onDireccionChange: (String) -> Unit,
    error: String?,
    mensaje: String?,
    clienteEnEdicion: Cliente?,
    onEditar: (Cliente) -> Unit,
    onCancelarEdicion: () -> Unit,
    onRegistrar: () -> Unit,
    onActualizar: () -> Boolean,
    onEliminar: (Cliente) -> Boolean,
    modifier: Modifier = Modifier
) {
    var clientePendienteEliminar by remember {
        mutableStateOf<Cliente?>(null)
    }

    val formularioCompleto =
        nombre.isNotBlank() &&
                email.isNotBlank() &&
                telefono.isNotBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (clienteEnEdicion == null) {
                        "Registrar cliente"
                    } else {
                        "Editar cliente"
                    },
                    style = MaterialTheme.typography.titleLarge
                )

                OutlinedTextField(
                    value = nombre,
                    onValueChange = onNombreChange,
                    label = { Text("Nombre *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    label = { Text("Correo electrónico *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    )
                )

                OutlinedTextField(
                    value = telefono,
                    onValueChange = onTelefonoChange,
                    label = { Text("Teléfono (9 dígitos, comenzando en 9) *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone
                    )
                )

                OutlinedTextField(
                    value = direccion,
                    onValueChange = onDireccionChange,
                    label = { Text("Dirección (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                error?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                mensaje?.let { Text(it) }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (clienteEnEdicion == null) {
                                onRegistrar()
                            } else {
                                onActualizar()
                            }
                        },
                        enabled = formularioCompleto,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            if (clienteEnEdicion == null) {
                                "Registrar cliente"
                            } else {
                                "Guardar cambios"
                            }
                        )
                    }

                    if (clienteEnEdicion != null) {
                        TextButton(onClick = onCancelarEdicion) {
                            Text("Cancelar")
                        }
                    }
                }
            }
        }

        Text(
            text = "Clientes registrados",
            style = MaterialTheme.typography.titleLarge
        )

        if (clientes.isEmpty()) {
            Text("Aún no hay clientes registrados.")
        } else {
            clientes.forEach { cliente ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = cliente.nombre,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text("Correo: ${cliente.email}")
                        Text("Teléfono: ${cliente.telefono}")
                        Text("Dirección: ${cliente.direccion}")

                        Row {
                            TextButton(onClick = { onEditar(cliente) }) {
                                Text("Editar")
                            }

                            TextButton(
                                onClick = {
                                    clientePendienteEliminar = cliente
                                }
                            ) {
                                Text("Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }

    clientePendienteEliminar?.let { cliente ->
        AlertDialog(
            onDismissRequest = {
                clientePendienteEliminar = null
            },
            title = {
                Text("Eliminar cliente")
            },
            text = {
                Text(
                    "¿Deseas eliminar a ${cliente.nombre}? " +
                            "Si tiene pedidos asociados, no se podrá eliminar."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEliminar(cliente)
                        clientePendienteEliminar = null
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        clientePendienteEliminar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}