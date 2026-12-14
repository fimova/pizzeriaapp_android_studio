package com.example.pizzeriaapp.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.pizzeriaapp.model.EstadoPedido
import android.os.Handler
import android.os.Looper

class PedidoNotificacionService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        val pedidoId =
            intent?.getLongExtra(EXTRA_PEDIDO_ID, -1L) ?: -1L

        val estado = intent
            ?.getStringExtra(EXTRA_ESTADO)
            ?.let { nombre ->
                runCatching { EstadoPedido.valueOf(nombre) }.getOrNull()
            }

        if (
            pedidoId < 0L ||
            estado == null ||
            (estado != EstadoPedido.EN_CAMINO &&
                    estado != EstadoPedido.ENTREGADO)
        ) {
            stopSelf(startId)
            return START_NOT_STICKY
        }

        Handler(Looper.getMainLooper()).postDelayed({
            val permisoConcedido =
                Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                        ContextCompat.checkSelfPermission(
                            this@PedidoNotificacionService,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED

            if (permisoConcedido) {
                crearCanalNotificaciones()

                val texto = when (estado) {
                    EstadoPedido.EN_CAMINO ->
                        "El pedido #$pedidoId está en camino."

                    EstadoPedido.ENTREGADO ->
                        "El pedido #$pedidoId fue entregado."

                    else -> ""
                }

                if (texto.isNotEmpty()) {
                    val notificacion =
                        NotificationCompat.Builder(
                            this@PedidoNotificacionService,
                            CHANNEL_ID
                        )
                            .setSmallIcon(android.R.drawable.ic_dialog_info)
                            .setContentTitle("Actualización del pedido")
                            .setContentText(texto)
                            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                            .setAutoCancel(true)
                            .build()

                    NotificationManagerCompat
                        .from(this@PedidoNotificacionService)
                        .notify(pedidoId.hashCode(), notificacion)
                }
            }

            stopSelf(startId)
        }, 3_000L)

        return START_NOT_STICKY
    }

    private fun crearCanalNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CHANNEL_ID,
                "Estado de pedidos",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Actualizaciones sobre el estado de los pedidos."
            }

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(canal)
        }
    }

    companion object {
        const val EXTRA_PEDIDO_ID =
            "com.example.pizzeriaapp.extra.PEDIDO_ID"
        const val EXTRA_ESTADO =
            "com.example.pizzeriaapp.extra.ESTADO"

        private const val CHANNEL_ID = "estado_pedidos"
    }
}