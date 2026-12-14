package com.example.pizzeriaapp

import android.app.Application
import android.content.IntentFilter
import android.net.ConnectivityManager
import androidx.core.content.ContextCompat
import com.example.data.repository.PizzeriaRepository
import com.example.data.repository.PizzeriaRepositoryContract
import com.example.pizzeriaapp.broadcast.WifiSyncReceiver

class PizzeriaApplication : Application() {

    val pizzeriaRepository: PizzeriaRepositoryContract by lazy {
        PizzeriaRepository()
    }

    // registrado mientras el proceso de la app siga activo
    // si android termina el proceso o se fuerza la detención, este registro dinámico deja de existir
    // hasta que la aplicación vuelva a iniciarse
    private val wifiSyncReceiver = WifiSyncReceiver()

    @Suppress("DEPRECATION")
    override fun onCreate() {
        super.onCreate()

        ContextCompat.registerReceiver(
            this,
            wifiSyncReceiver,
            IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }
}