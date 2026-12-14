package com.example.pizzeriaapp.broadcast

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.pizzeriaapp.PizzeriaApplication

class WifiSyncReceiver : BroadcastReceiver() {

    // evita repetir la alerta si llegan varios avisos mientras Wi-Fi sigue conectado
    private var wifiEstabaConectado = false

    @Suppress("DEPRECATION")
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ConnectivityManager.CONNECTIVITY_ACTION) return

        val connectivityManager =
            context.getSystemService(ConnectivityManager::class.java)

        val network = connectivityManager.activeNetwork
        val capabilities =
            network?.let(connectivityManager::getNetworkCapabilities)

        val wifiConectado =
            capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true

        if (!wifiConectado) {
            wifiEstabaConectado = false
            return
        }

        if (wifiEstabaConectado) return
        wifiEstabaConectado = true

        val application =
            context.applicationContext as? PizzeriaApplication ?: return
        val cantidadPedidos =
            application.pizzeriaRepository.obtenerPedidos().size

        Log.i(
            TAG,
            "Wi-Fi detectado. $cantidadPedidos pedido(s) local(es) " +
                    "disponible(s) para sincronización simulada."
        )

        mostrarNotificacion(context, cantidadPedidos)
    }

    private fun mostrarNotificacion(
        context: Context,
        cantidadPedidos: Int
    ) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.i(TAG, "Sin permiso para mostrar la notificación de Wi-Fi.")
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Sincronización de pedidos",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Avisos de conexión Wi-Fi para pedidos locales."
            }

            context.getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }

        val notification =
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .setContentTitle("Conexión Wi-Fi detectada")
                .setContentText(
                    "$cantidadPedidos pedido(s) local(es) " +
                            "disponible(s) para sincronización."
                )
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()

        try {
            NotificationManagerCompat.from(context)
                .notify(NOTIFICATION_ID, notification)
        } catch (exception: SecurityException) {
            Log.w(TAG, "No se pudo publicar la notificación.", exception)
        }
    }

    companion object {
        private const val TAG = "WifiSyncReceiver"
        private const val CHANNEL_ID = "sincronizacion_pedidos"
        private const val NOTIFICATION_ID = 4001
    }
}