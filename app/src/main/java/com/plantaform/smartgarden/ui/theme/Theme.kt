/*
 * Tema Material 3 de Plantaform (morado y naranja institucional + verde planta)
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaPlantaform = lightColorScheme(
    primary = Color(0xFF5B2C83),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEBDDF7),
    onPrimaryContainer = Color(0xFF2A0E45),
    secondary = Color(0xFFE67E22),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE3C8),
    onSecondaryContainer = Color(0xFF4A2500),
    tertiary = Color(0xFF2E7D32),
    onTertiary = Color.White
)

// Envuelve toda la UI con los colores de la app
@Composable
fun PlantaformTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = EsquemaPlantaform, content = content)
}
