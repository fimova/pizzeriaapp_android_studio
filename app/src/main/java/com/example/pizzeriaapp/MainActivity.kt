package com.example.pizzeriaapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.pizzeriaapp.activities.GestionPedidosActivity
import com.example.pizzeriaapp.activities.SeguimientoRepartidoresActivity
import com.example.pizzeriaapp.ui.Greeting
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.ui.viewmodel.PizzeriaViewModelFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.ui.screens.AccesoScreen
import com.example.pizzeriaapp.ui.viewmodel.AccesoViewModel
import com.example.pizzeriaapp.ui.screens.VistaClienteScreen
import com.example.pizzeriaapp.ui.viewmodel.VistaClienteViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = (application as PizzeriaApplication).pizzeriaRepository
        val viewModelFactory = PizzeriaViewModelFactory(repository)

        registrarEnlaceExterno(intent)

        setContent {
            PizzeriaAppTheme {
                val accesoViewModel: AccesoViewModel = viewModel(
                    factory = viewModelFactory
                )

                val autenticado by accesoViewModel.autenticado
                    .observeAsState(initial = false)
                val errorAcceso by accesoViewModel.error.observeAsState()
                val mensajeAcceso by accesoViewModel.mensaje.observeAsState()

                val vistaClienteViewModel: VistaClienteViewModel = viewModel(
                    factory = viewModelFactory
                )

                val clienteVista by vistaClienteViewModel.cliente.observeAsState()
                val pedidosCliente by vistaClienteViewModel.pedidos
                    .observeAsState(initial = emptyList())
                val errorCliente by vistaClienteViewModel.error.observeAsState()

                if (autenticado) {
                    Greeting(
                        viewModelFactory = viewModelFactory,
                        onAbrirGestionPedidos = {
                            startActivity(
                                Intent(
                                    this@MainActivity,
                                    GestionPedidosActivity::class.java
                                )
                            )
                        },
                        onAbrirSeguimientoRepartidores = {
                            startActivity(
                                Intent(
                                    this@MainActivity,
                                    SeguimientoRepartidoresActivity::class.java
                                )
                            )
                        },
                        onCerrarSesion = accesoViewModel::cerrarSesion
                    )
                } else {
                    val clienteActual = clienteVista

                    if (clienteActual != null) {
                        VistaClienteScreen(
                            cliente = clienteActual,
                            pedidos = pedidosCliente,
                            onRecargarPedidos = vistaClienteViewModel::recargarPedidos,
                            onVolverAlAcceso = vistaClienteViewModel::cerrarSesion
                        )
                    } else {
                        AccesoScreen(
                            error = errorAcceso,
                            mensaje = mensajeAcceso,
                            onIniciarSesion = accesoViewModel::iniciarSesion,
                            onRecuperarContrasena = accesoViewModel::recuperarContrasena,
                            onLimpiarMensajes = accesoViewModel::limpiarMensajes,
                            errorCliente = errorCliente,
                            onIdentificarCliente =
                                vistaClienteViewModel::identificarCliente,
                            onLimpiarErrorCliente =
                                vistaClienteViewModel::limpiarError
                        )
                    }
                }
            }
        }
    }

    private fun registrarEnlaceExterno(intent: Intent?) {
        Log.i(
            "EnlaceExterno",
            "Intent recibido: action=${intent?.action}, data=${intent?.data}"
        )

        if (intent?.action != Intent.ACTION_VIEW) return

        val uri = intent.data ?: return
        if (uri.scheme != "pizzeriaapp" || uri.host != "confirmacion") return

        val pedidoId = uri.getQueryParameter("id")

        val mensaje = if (pedidoId != null) {
            "Enlace de confirmación recibido para el pedido #$pedidoId."
        } else {
            "Enlace de confirmación recibido: $uri"
        }

        Log.i("EnlaceExterno", mensaje)
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        registrarEnlaceExterno(intent)
    }
}