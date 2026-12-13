/*
 * Formulario de planta (CREATE y UPDATE) con validación campo por campo
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.plantaform.smartgarden.domain.PlantaForm
import com.plantaform.smartgarden.domain.Validador
import com.plantaform.smartgarden.ui.InventarioViewModel
import kotlinx.coroutines.flow.first

@Composable
fun PlantaFormScreen(vm: InventarioViewModel, idPlanta: Long?, onTerminar: () -> Unit) {
    val categorias by vm.categorias.collectAsStateWithLifecycle()
    val proveedores by vm.proveedores.collectAsStateWithLifecycle()
    var form by remember { mutableStateOf(PlantaForm()) }
    var errores by remember { mutableStateOf(emptyMap<String, String>()) }
    var cargado by remember { mutableStateOf(idPlanta == null) }

    // Modo edición: carga una sola vez la planta desde Room
    if (idPlanta != null) {
        LaunchedEffect(idPlanta) {
            vm.detallePlanta(idPlanta).first()?.let { form = PlantaForm.desde(it.planta) }
            cargado = true
        }
    }
    if (!cargado) { CircularProgressIndicator(Modifier.padding(32.dp)); return }

    // Actualiza un campo y borra su error para que el usuario vea que lo corrigió
    fun cambiar(clave: String, nuevo: PlantaForm) { form = nuevo; errores = errores - clave }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        CampoTexto(form.nombre, { cambiar("nombre", form.copy(nombre = it)) }, "Nombre común *", errores["nombre"])
        CampoTexto(form.especie, { cambiar("especie", form.copy(especie = it)) }, "Especie / variedad *", errores["especie"])
        CampoTexto(form.cantidad, { cambiar("cantidad", form.copy(cantidad = it)) },
            "Cantidad (${Validador.CANTIDAD_MIN}–${Validador.CANTIDAD_MAX}) *", errores["cantidad"], KeyboardType.Number)
        CampoTexto(form.riegoCadaDias, { cambiar("riego", form.copy(riegoCadaDias = it)) },
            "Riego cada N días (${Validador.RIEGO_MIN}–${Validador.RIEGO_MAX}) *", errores["riego"], KeyboardType.Number)
        CampoTexto(form.ubicacion, { cambiar("ubicacion", form.copy(ubicacion = it)) }, "Ubicación (estante/módulo) *", errores["ubicacion"])

        Selector(
            etiqueta = "Categoría *",
            opciones = categorias.map { it.categoria.idCategoria to it.categoria.nombre },
            seleccionado = form.categoriaId,
            onSeleccion = { cambiar("categoria", form.copy(categoriaId = it)) },
            error = errores["categoria"]
        )
        Selector(
            etiqueta = "Proveedor / donante *",
            opciones = proveedores.map { it.proveedor.idProveedor to "${it.proveedor.nombre} (${it.proveedor.tipo})" },
            seleccionado = form.proveedorId,
            onSeleccion = { cambiar("proveedor", form.copy(proveedorId = it)) },
            error = errores["proveedor"]
        )

        // Guardar: el ViewModel valida; si hay errores se pintan en cada campo
        Button(
            onClick = { errores = vm.guardarPlanta(form, onTerminar) },
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
        ) { Text(if (form.idPlanta == 0L) "Registrar planta" else "Guardar cambios") }
    }
}
