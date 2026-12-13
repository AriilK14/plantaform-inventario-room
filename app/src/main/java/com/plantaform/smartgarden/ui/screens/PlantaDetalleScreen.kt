/*
 * Detalle de planta: muestra los datos relacionados (planta–categoría–proveedor) y permite editar/eliminar
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.plantaform.smartgarden.ui.InventarioViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PlantaDetalleScreen(vm: InventarioViewModel, idPlanta: Long, onEditar: (Long) -> Unit, onEliminada: () -> Unit) {
    // Flow del detalle: si la planta se edita, la pantalla se actualiza sola
    val detalle by remember(idPlanta) { vm.detallePlanta(idPlanta) }.collectAsStateWithLifecycle(initialValue = null)
    var confirmar by remember { mutableStateOf(false) }
    val d = detalle ?: run { EstadoVacio("Cargando planta…"); return }
    val formato = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Bloque("Planta") {
            Dato("Nombre", d.planta.nombre)
            Dato("Especie", d.planta.especie)
            Dato("Cantidad", "${d.planta.cantidad} unidades")
            Dato("Riego", "cada ${d.planta.riegoCadaDias} día(s)")
            Dato("Ubicación", d.planta.ubicacion)
            Dato("Registrada", formato.format(Date(d.planta.fechaRegistro)))
        }
        // Datos que vienen de la tabla "categorias" por la relación @Relation
        Bloque("Categoría") {
            Dato("Nombre", d.categoria.nombre)
            Dato("Descripción", d.categoria.descripcion.ifBlank { "—" })
        }
        // Datos que vienen de la tabla "proveedores" por la relación @Relation
        Bloque("Proveedor / donante") {
            Dato("Nombre", d.proveedor.nombre)
            Dato("Tipo", d.proveedor.tipo)
            Dato("Teléfono", d.proveedor.telefono)
            Dato("Correo", d.proveedor.email)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { onEditar(d.planta.idPlanta) }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Edit, contentDescription = null); Text(" Editar")
            }
            Button(
                onClick = { confirmar = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.weight(1f)
            ) { Icon(Icons.Default.Delete, contentDescription = null); Text(" Eliminar") }
        }
    }

    // DELETE con confirmación
    if (confirmar) {
        ConfirmarEliminar(
            nombre = d.planta.nombre,
            onConfirmar = { confirmar = false; vm.eliminarPlanta(d.planta, onEliminada) },
            onCancelar = { confirmar = false }
        )
    }
}

// Tarjeta con título para agrupar datos
@Composable
private fun Bloque(titulo: String, contenido: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            contenido()
        }
    }
}

// Fila "etiqueta: valor"
@Composable
private fun Dato(etiqueta: String, valor: String) {
    Row {
        Text("$etiqueta: ", fontWeight = FontWeight.SemiBold)
        Text(valor)
    }
}
