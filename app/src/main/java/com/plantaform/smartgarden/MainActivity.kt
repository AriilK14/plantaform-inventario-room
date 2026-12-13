/*
 * Actividad principal: punto de entrada de la UI en Jetpack Compose
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.plantaform.smartgarden.ui.InventarioViewModel
import com.plantaform.smartgarden.ui.PlantaformAppUi
import com.plantaform.smartgarden.ui.theme.PlantaformTheme

class MainActivity : ComponentActivity() {

    // Crea el ViewModel con su fábrica y dibuja la app
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlantaformTheme {
                val vm: InventarioViewModel = viewModel(factory = InventarioViewModel.Factory)
                PlantaformAppUi(vm)
            }
        }
    }
}
