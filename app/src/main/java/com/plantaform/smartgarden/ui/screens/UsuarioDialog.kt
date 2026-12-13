/*
 * Diálogo para guardar el último usuario en DataStore (preferencia simple)
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

// onGuardar devuelve un mensaje de error o null si se guardó correctamente
@Composable
fun UsuarioDialog(actual: String, onGuardar: (String) -> String?, onCerrar: () -> Unit) {
    var nombre by remember { mutableStateOf(actual) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Usuario de Plantaform") },
        text = {
            Column {
                Text("Se guardará como último usuario con DataStore y se recordará al reabrir la app.")
                CampoTexto(nombre, { nombre = it; error = null }, "Usuario", error)
            }
        },
        confirmButton = { TextButton(onClick = { error = onGuardar(nombre) }) { Text("Guardar") } }
    )
}
