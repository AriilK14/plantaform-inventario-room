/*
 * Pantalla de categorías: CRUD completo con diálogo de formulario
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.plantaform.smartgarden.data.entity.Categoria
import com.plantaform.smartgarden.domain.CategoriaForm
import com.plantaform.smartgarden.ui.InventarioViewModel

@Composable
fun CategoriasScreen(vm: InventarioViewModel) {
    val categorias by vm.categorias.collectAsStateWithLifecycle()
    var formulario by remember { mutableStateOf<CategoriaForm?>(null) }   // null = diálogo cerrado
    var porEliminar by remember { mutableStateOf<Categoria?>(null) }

    Box(Modifier.fillMaxSize()) {
        if (categorias.isEmpty()) EstadoVacio("No hay categorías registradas.")
        LazyColumn(
            contentPadding = PaddingValues(12.dp, 12.dp, 12.dp, 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categorias, key = { it.categoria.idCategoria }) { item ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(item.categoria.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (item.categoria.descripcion.isNotBlank()) Text(item.categoria.descripcion, style = MaterialTheme.typography.bodySmall)
                            // Conteo obtenido con la relación 1:N CategoriaConPlantas
                            Text("${item.plantas.size} planta(s)", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelMedium)
                        }
                        IconButton(onClick = { formulario = CategoriaForm.desde(item.categoria) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar")
                        }
                        IconButton(onClick = { porEliminar = item.categoria }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { formulario = CategoriaForm() },
            containerColor = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Default.Add, contentDescription = "Nueva categoría") }
    }

    formulario?.let { inicial ->
        CategoriaDialog(inicial, vm, onCerrar = { formulario = null })
    }
    porEliminar?.let { c ->
        ConfirmarEliminar(c.nombre, onConfirmar = { vm.eliminarCategoria(c); porEliminar = null }, onCancelar = { porEliminar = null })
    }
}

// Diálogo de alta/edición de categoría con validación
@Composable
private fun CategoriaDialog(inicial: CategoriaForm, vm: InventarioViewModel, onCerrar: () -> Unit) {
    var form by remember { mutableStateOf(inicial) }
    var errores by remember { mutableStateOf(emptyMap<String, String>()) }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(if (form.idCategoria == 0L) "Nueva categoría" else "Editar categoría") },
        text = {
            Column {
                CampoTexto(form.nombre, { form = form.copy(nombre = it); errores = errores - "nombre" }, "Nombre *", errores["nombre"])
                CampoTexto(form.descripcion, { form = form.copy(descripcion = it); errores = errores - "descripcion" }, "Descripción (opcional)", errores["descripcion"])
            }
        },
        confirmButton = { TextButton(onClick = { errores = vm.guardarCategoria(form, onCerrar) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}
