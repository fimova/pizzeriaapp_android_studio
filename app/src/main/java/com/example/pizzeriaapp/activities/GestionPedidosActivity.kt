package com.example.pizzeriaapp.activities

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.pizzeriaapp.ui.screens.GestionPedidosRoute
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.ui.viewmodel.PizzeriaViewModelFactory
import com.example.pizzeriaapp.ui.viewmodel.SolicitudNotificacionPedido
import com.example.pizzeriaapp.notifications.PedidoNotificacionService
import com.example.pizzeriaapp.PizzeriaApplication
import com.example.pizzeriaapp.ui.viewmodel.PedidoGestionUiState
import com.example.pizzeriaapp.utils.formatearCLP
import com.example.pizzeriaapp.notifications.NotificacionesLocales

class GestionPedidosActivity : ComponentActivity() {

    private var solicitudPendiente: SolicitudNotificacionPedido? = null

    private val permisoNotificaciones =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { concedido ->
            val solicitud = solicitudPendiente
            solicitudPendiente = null

            if (solicitud != null) {
                if (concedido) {
                    iniciarServicioNotificacion(solicitud)
                } else {
                    Toast.makeText(
                        this,
                        "No se concedió permiso para mostrar notificaciones.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

    private var accionNotificacionLocalPendiente: (() -> Unit)? = null

    private val permisoNotificacionesLocales =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { concedido ->
            val accion = accionNotificacionLocalPendiente
            accionNotificacionLocalPendiente = null

            if (concedido) {
                accion?.invoke()
            } else {
                Toast.makeText(
                    this,
                    "No se concedió permiso para las notificaciones locales.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository =
            (application as PizzeriaApplication).pizzeriaRepository
        val viewModelFactory = PizzeriaViewModelFactory(repository)


        setContent {
            PizzeriaAppTheme {
                GestionPedidosRoute(
                    viewModelFactory = viewModelFactory,
                    onNotificarPedido = ::gestionarSolicitudNotificacion,
                    onCompartirPedido = ::compartirPedido,
                    onMostrarPromocionLocal = ::mostrarPromocionLocal,
                    onProgramarRecordatorioLocal = ::programarRecordatorioLocal,
                    modifier = Modifier.safeDrawingPadding()
                )
            }
        }
    }

    private fun gestionarSolicitudNotificacion(
        solicitud: SolicitudNotificacionPedido
    ) {
        val permisoNecesario =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED

        if (permisoNecesario) {
            solicitudPendiente = solicitud
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            iniciarServicioNotificacion(solicitud)
        }
    }

    private fun iniciarServicioNotificacion(
        solicitud: SolicitudNotificacionPedido
    ) {
        val intent = Intent(this, PedidoNotificacionService::class.java).apply {
            putExtra(
                PedidoNotificacionService.EXTRA_PEDIDO_ID,
                solicitud.pedidoId
            )
            putExtra(
                PedidoNotificacionService.EXTRA_ESTADO,
                solicitud.estado.name
            )
        }

        startService(intent)
    }

    private fun ejecutarConPermisoNotificacionesLocales(
        accion: () -> Unit
    ) {
        val permisoNecesario =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED

        if (permisoNecesario) {
            accionNotificacionLocalPendiente = accion
            permisoNotificacionesLocales.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        } else {
            accion()
        }
    }

    private fun mostrarPromocionLocal() {
        ejecutarConPermisoNotificacionesLocales {
            val mostrada = NotificacionesLocales.mostrarPromocion(this)

            val mensaje = if (mostrada) {
                "Notificación de promoción mostrada en este dispositivo."
            } else {
                "No se pudo mostrar. Revisa que las notificaciones estén habilitadas."
            }

            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        }
    }

    private fun programarRecordatorioLocal() {
        ejecutarConPermisoNotificacionesLocales {
            val programado =
                NotificacionesLocales.programarRecordatorio(this)

            val mensaje = if (programado) {
                "Recordatorio local programado para aproximadamente 10 segundos después."
            } else {
                "No se pudo programar. Revisa que las notificaciones estén habilitadas."
            }

            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        }
    }

    private fun compartirPedido(pedido: PedidoGestionUiState) {
        val contenido = buildString {
            appendLine("Pedido #${pedido.id}")
            appendLine("Cliente: ${pedido.nombreCliente}")
            appendLine("Estado: ${pedido.estado.etiqueta}")

            pedido.repartidorNombre?.let { nombre ->
                appendLine("Repartidor: $nombre")
            }

            appendLine()
            appendLine("Productos:")
            pedido.productos.forEach { producto ->
                appendLine("• $producto")
            }

            appendLine()
            appendLine("Subtotal: ${formatearCLP(pedido.total.subtotal)}")

            if (pedido.total.descuento > 0.0) {
                appendLine(
                    "Descuento: -${formatearCLP(pedido.total.descuento)}"
                )
            }

            appendLine("IVA: +${formatearCLP(pedido.total.impuestos)}")
            appendLine("Total: ${formatearCLP(pedido.total.totalFinal)}")
        }

        val intentCompartir = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Pedido #${pedido.id} - Pizzería")
            putExtra(Intent.EXTRA_TEXT, contenido)
        }

        startActivity(
            Intent.createChooser(intentCompartir, "Compartir pedido")
        )
    }
}