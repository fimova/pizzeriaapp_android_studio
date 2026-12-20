package com.example.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun AccesoScreen(
    error: String?,
    mensaje: String?,
    onIniciarSesion: (String, String) -> Unit,
    onRecuperarContrasena: (String, String, String, String) -> Boolean,
    onLimpiarMensajes: () -> Unit,
    errorCliente: String?,
    onIdentificarCliente: (String, String) -> Boolean,
    onLimpiarErrorCliente: () -> Unit,
    modifier: Modifier = Modifier
) {
    var recuperando by remember { mutableStateOf(false) }
    var modoCliente by remember { mutableStateOf(false) }

    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var nuevaContrasena by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }

    var correoCliente by remember { mutableStateOf("") }
    var telefonoCliente by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = when {
                recuperando -> "Recuperación local"
                modoCliente -> "Consulta de pedidos"
                else -> "Acceso del personal"
            },
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = when {
                recuperando -> "Recupera la cuenta de demostración."
                modoCliente ->
                    "Consulta local para demostración. No sincroniza datos con otros dispositivos."
                else -> "Acceso de demostración."
            }
        )

        if (modoCliente) {
            errorCliente?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            OutlinedTextField(
                value = correoCliente,
                onValueChange = { correoCliente = it },
                label = { Text("Correo registrado") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = telefonoCliente,
                onValueChange = { telefonoCliente = it },
                label = { Text("Teléfono registrado") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val identificado = onIdentificarCliente(
                        correoCliente,
                        telefonoCliente
                    )

                    if (identificado) {
                        correoCliente = ""
                        telefonoCliente = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Consultar mis pedidos")
            }

            TextButton(
                onClick = {
                    modoCliente = false
                    onLimpiarErrorCliente()
                    onLimpiarMensajes()
                }
            ) {
                Text("Volver al acceso del personal")
            }
        } else if (recuperando) {
            error?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }

            mensaje?.let {
                Text(text = it, color = MaterialTheme.colorScheme.primary)
            }

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = codigo,
                onValueChange = { codigo = it },
                label = { Text("Código local de recuperación") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = nuevaContrasena,
                onValueChange = { nuevaContrasena = it },
                label = { Text("Nueva contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = confirmacion,
                onValueChange = { confirmacion = it },
                label = { Text("Confirmar contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val actualizada = onRecuperarContrasena(
                        correo,
                        codigo,
                        nuevaContrasena,
                        confirmacion
                    )

                    if (actualizada) {
                        recuperando = false
                        codigo = ""
                        nuevaContrasena = ""
                        confirmacion = ""
                        contrasena = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cambiar contraseña")
            }

            TextButton(
                onClick = {
                    recuperando = false
                    onLimpiarMensajes()
                }
            ) {
                Text("Volver al acceso")
            }
        } else {
            error?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }

            mensaje?.let {
                Text(text = it, color = MaterialTheme.colorScheme.primary)
            }

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = contrasena,
                onValueChange = { contrasena = it },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onIniciarSesion(correo, contrasena)
                    contrasena = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ingresar")
            }

            TextButton(
                onClick = {
                    recuperando = true
                    onLimpiarMensajes()
                }
            ) {
                Text("¿Olvidaste tu contraseña?")
            }

            TextButton(
                onClick = {
                    modoCliente = true
                    onLimpiarMensajes()
                    onLimpiarErrorCliente()
                }
            ) {
                Text("Vista cliente")
            }
        }
    }
}