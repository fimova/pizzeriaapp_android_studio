package com.example.pizzeriaapp.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.pizzeriaapp.model.PromocionesDemo
import java.time.LocalDate

object NotificacionesLocales {

    internal const val ACTION_RECORDATORIO_LOCAL =
        "com.example.pizzeriaapp.action.RECORDATORIO_LOCAL"

    private const val CHANNEL_ID = "promociones_recordatorios"
    private const val ID_NOTIFICACION_PROMOCION = 9201
    private const val ID_NOTIFICACION_RECORDATORIO = 9202
    private const val CODIGO_SOLICITUD_RECORDATORIO = 9203
    private const val DEMORA_RECORDATORIO_MILLIS = 10_000L

    fun mostrarPromocion(context: Context): Boolean {
        val promocion = PromocionesDemo.promocionActual
        val hoy = LocalDate.now()

        val diaFin = promocion.fechaFin.dayOfMonth
            .toString()
            .padStart(2, '0')
        val mesFin = promocion.fechaFin.monthValue
            .toString()
            .padStart(2, '0')
        val anioFin = promocion.fechaFin.year
            .toString()
            .padStart(4, '0')

        val fechaFin = "$diaFin/$mesFin/$anioFin"

        val texto = if (promocion.estaVigente(hoy)) {
            "${promocion.nombre} está vigente hasta el $fechaFin. " +
                    "Consulta sus detalles en el catálogo de esta aplicación."
        } else {
            "La promoción ${promocion.nombre} no está vigente hoy. " +
                    "Revisa el catálogo de la aplicación."
        }

        return mostrarNotificacion(
            context = context,
            id = ID_NOTIFICACION_PROMOCION,
            titulo = "Promoción local",
            texto = texto
        )
    }

    fun programarRecordatorio(context: Context): Boolean {
        val contextoApp = context.applicationContext
        val permisoConcedido =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(
                        contextoApp,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED

        if (
            !permisoConcedido ||
            !NotificationManagerCompat
                .from(contextoApp)
                .areNotificationsEnabled()
        ) {
            return false
        }
        val alarmManager = contextoApp.getSystemService(
            Context.ALARM_SERVICE
        ) as? AlarmManager ?: return false

        val intent = Intent(
            contextoApp,
            RecordatorioLocalReceiver::class.java
        ).apply {
            action = ACTION_RECORDATORIO_LOCAL
        }

        val pendingIntent = PendingIntent.getBroadcast(
            contextoApp,
            CODIGO_SOLICITUD_RECORDATORIO,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                System.currentTimeMillis() + DEMORA_RECORDATORIO_MILLIS,
                pendingIntent
            )
            true
        } catch (_: SecurityException) {
            false
        }
    }

    internal fun mostrarRecordatorio(context: Context): Boolean {
        return mostrarNotificacion(
            context = context,
            id = ID_NOTIFICACION_RECORDATORIO,
            titulo = "Recordatorio local",
            texto = "Recuerda revisar los pedidos y el catálogo de promociones en la app!"
        )
    }

    private fun mostrarNotificacion(
        context: Context,
        id: Int,
        titulo: String,
        texto: String
    ): Boolean {
        val contextoApp = context.applicationContext

        val permisoConcedido =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(
                        contextoApp,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED

        val notificacionesHabilitadas =
            NotificationManagerCompat
                .from(contextoApp)
                .areNotificationsEnabled()

        if (!permisoConcedido || !notificacionesHabilitadas) {
            return false
        }

        crearCanal(contextoApp)

        val notificacion = NotificationCompat.Builder(
            contextoApp,
            CHANNEL_ID
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat
                .from(contextoApp)
                .notify(id, notificacion)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CHANNEL_ID,
                "Promociones y recordatorios",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description =
                    "Avisos locales de demostración de la pizzería."
            }

            context.getSystemService(NotificationManager::class.java)
                ?.createNotificationChannel(canal)
        }
    }
}

class RecordatorioLocalReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (
            intent?.action !=
            NotificacionesLocales.ACTION_RECORDATORIO_LOCAL
        ) {
            return
        }

        NotificacionesLocales.mostrarRecordatorio(context)
    }
}