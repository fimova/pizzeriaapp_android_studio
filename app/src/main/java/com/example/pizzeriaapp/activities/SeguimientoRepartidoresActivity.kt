package com.example.pizzeriaapp.activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.ui.Modifier
import com.example.pizzeriaapp.PizzeriaApplication
import com.example.pizzeriaapp.ui.screens.SeguimientoRepartidoresRoute
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.ui.viewmodel.PizzeriaViewModelFactory

class SeguimientoRepartidoresActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository =
            (application as PizzeriaApplication).pizzeriaRepository
        val viewModelFactory = PizzeriaViewModelFactory(repository)

        setContent {
            PizzeriaAppTheme {
                SeguimientoRepartidoresRoute(
                    viewModelFactory = viewModelFactory,
                    modifier = Modifier.safeDrawingPadding()
                )
            }
        }
    }
}