/*
 * Pantalla de proveedores/donantes: CRUD completo con diálogo de formulario
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.plantaform.smartgarden.data.entity.Proveedor
import com.plantaform.smartgarden.domain.ProveedorForm
import com.plantaform.smartgarden.domain.Validador
import com.plantaform.smartgarden.ui.InventarioViewModel

@Composable
fun ProveedoresScreen(vm: InventarioViewModel) {
    val proveedores by vm.proveedores.collectAsStateWithLifecycle()
    var formulario by remember { mutableStateOf<ProveedorForm?>(null) }
    var porEliminar by remember { mutableStateOf<Proveedor?>(null) }

    Box(Modifier.fillMaxSize()) {
        if (proveedores.isEmpty()) EstadoVacio("No hay proveedores registrados.")
        LazyColumn(
            contentPadding = PaddingValues(12.dp, 12.dp, 12.dp, 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(proveedores, key = { it.proveedor.idProveedor }) { item ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(item.proveedor.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${item.proveedor.tipo} · ${item.proveedor.telefono}", style = MaterialTheme.typography.bodySmall)
                            Text(item.proveedor.email, style = MaterialTheme.typography.bodySmall)
                            Text("${item.plantas.size} planta(s) aportadas", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelMedium)
                        }
                        IconButton(onClick = { formulario = ProveedorForm.desde(item.proveedor) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar")
                        }
                        IconButton(onClick = { porEliminar = item.proveedor }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { formulario = ProveedorForm() },
            containerColor = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Default.Add, contentDescription = "Nuevo proveedor") }
    }

    formulario?.let { inicial -> ProveedorDialog(inicial, vm, onCerrar = { formulario = null }) }
    porEliminar?.let { p ->
        ConfirmarEliminar(p.nombre, onConfirmar = { vm.eliminarProveedor(p); porEliminar = null }, onCancelar = { porEliminar = null })
    }
}

// Diálogo de alta/edición de proveedor con selección de tipo y validaciones
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProveedorDialog(inicial: ProveedorForm, vm: InventarioViewModel, onCerrar: () -> Unit) {
    var form by remember { mutableStateOf(inicial) }
    var errores by remember { mutableStateOf(emptyMap<String, String>()) }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(if (form.idProveedor == 0L) "Nuevo proveedor" else "Editar proveedor") },
        text = {
            Column {
                CampoTexto(form.nombre, { form = form.copy(nombre = it); errores = errores - "nombre" }, "Nombre *", errores["nombre"])
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Validador.TIPOS_PROVEEDOR.forEach { tipo ->
                        FilterChip(selected = form.tipo == tipo, onClick = { form = form.copy(tipo = tipo) }, label = { Text(tipo) })
                    }
                }
                CampoTexto(form.telefono, { form = form.copy(telefono = it); errores = errores - "telefono" }, "Teléfono (09XXXXXXXX) *", errores["telefono"], KeyboardType.Phone)
                CampoTexto(form.email, { form = form.copy(email = it); errores = errores - "email" }, "Correo *", errores["email"], KeyboardType.Email)
            }
        },
        confirmButton = { TextButton(onClick = { errores = vm.guardarProveedor(form, onCerrar) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}
