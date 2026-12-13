/*
 * Pantalla de listado de plantas (READ) con buscador y acceso a registro/detalle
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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.plantaform.smartgarden.ui.InventarioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantasScreen(vm: InventarioViewModel, onAgregar: () -> Unit, onVer: (Long) -> Unit) {
    val plantas by vm.plantas.collectAsStateWithLifecycle()
    val busqueda by vm.busqueda.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            // Buscador: filtra por nombre o especie usando la consulta LIKE del DAO
            OutlinedTextField(
                value = busqueda,
                onValueChange = vm::cambiarBusqueda,
                label = { Text("Buscar por nombre o especie") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(12.dp)
            )
            if (plantas.isEmpty()) {
                EstadoVacio(if (busqueda.isBlank()) "Aún no hay plantas. Pulsa + para registrar la primera." else "Sin resultados para \"$busqueda\"")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(plantas, key = { it.planta.idPlanta }) { item ->
                        // Cada tarjeta muestra datos de 3 tablas: planta, categoría y proveedor
                        Card(onClick = { onVer(item.planta.idPlanta) }, modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(item.planta.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(item.planta.especie, style = MaterialTheme.typography.bodySmall)
                                    Text("${item.categoria.nombre} · ${item.proveedor.nombre}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("${item.planta.cantidad}", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.secondary)
                                    Text("unidades", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = onAgregar,
            containerColor = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Default.Add, contentDescription = "Registrar planta") }
    }
}
