/*
 * ViewModel del inventario: expone los datos con StateFlow y coordina el CRUD
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.plantaform.smartgarden.PlantaformApp
import com.plantaform.smartgarden.data.entity.Categoria
import com.plantaform.smartgarden.data.entity.CategoriaConPlantas
import com.plantaform.smartgarden.data.entity.Planta
import com.plantaform.smartgarden.data.entity.PlantaConDetalle
import com.plantaform.smartgarden.data.entity.Proveedor
import com.plantaform.smartgarden.data.entity.ProveedorConPlantas
import com.plantaform.smartgarden.data.prefs.PreferenciasUsuario
import com.plantaform.smartgarden.data.repository.InventarioRepository
import com.plantaform.smartgarden.domain.CategoriaForm
import com.plantaform.smartgarden.domain.PlantaForm
import com.plantaform.smartgarden.domain.ProveedorForm
import com.plantaform.smartgarden.domain.Validador
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class InventarioViewModel(
    private val repositorio: InventarioRepository,
    private val preferencias: PreferenciasUsuario
) : ViewModel() {

    // Texto del buscador de plantas
    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    // Lista de plantas: cambia sola cuando cambia la búsqueda o la base de datos
    val plantas: StateFlow<List<PlantaConDetalle>> = _busqueda
        .flatMapLatest { texto ->
            if (texto.isBlank()) repositorio.plantas else repositorio.buscarPlantas(texto)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val categorias: StateFlow<List<CategoriaConPlantas>> = repositorio.categoriasConPlantas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val proveedores: StateFlow<List<ProveedorConPlantas>> = repositorio.proveedoresConPlantas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // null = todavía cargando desde DataStore; "" = no hay usuario guardado
    val ultimoUsuario: StateFlow<String?> = preferencias.ultimoUsuario
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // Mensajes de una sola vez para el Snackbar (éxito o error)
    private val _mensajes = MutableSharedFlow<String>()
    val mensajes: SharedFlow<String> = _mensajes.asSharedFlow()

    fun cambiarBusqueda(texto: String) { _busqueda.value = texto }

    fun detallePlanta(id: Long): Flow<PlantaConDetalle?> = repositorio.detallePlanta(id)

    // Publica el resultado de una operación como mensaje y ejecuta alTerminar si salió bien
    private fun procesar(resultado: Result<Unit>, exito: String, alTerminar: () -> Unit = {}) {
        viewModelScope.launch {
            resultado
                .onSuccess { _mensajes.emit(exito); alTerminar() }
                .onFailure { _mensajes.emit(it.message ?: "Ocurrió un error") }
        }
    }

    // ---------- PLANTAS ----------
    // Valida primero; si hay errores los devuelve a la UI sin tocar la base
    fun guardarPlanta(form: PlantaForm, alTerminar: () -> Unit): Map<String, String> {
        val errores = Validador.validarPlanta(form)
        if (errores.isNotEmpty()) return errores
        viewModelScope.launch {
            val esNueva = form.idPlanta == 0L
            procesar(
                repositorio.guardarPlanta(form.aEntidad()),
                if (esNueva) "Planta registrada" else "Planta actualizada",
                alTerminar
            )
        }
        return emptyMap()
    }

    fun eliminarPlanta(planta: Planta, alTerminar: () -> Unit) {
        viewModelScope.launch {
            procesar(repositorio.eliminarPlanta(planta), "Planta \"${planta.nombre}\" eliminada", alTerminar)
        }
    }

    // ---------- CATEGORÍAS ----------
    fun guardarCategoria(form: CategoriaForm, alTerminar: () -> Unit): Map<String, String> {
        val errores = Validador.validarCategoria(form)
        if (errores.isNotEmpty()) return errores
        viewModelScope.launch {
            procesar(repositorio.guardarCategoria(form.aEntidad()), "Categoría guardada", alTerminar)
        }
        return emptyMap()
    }

    fun eliminarCategoria(categoria: Categoria) {
        viewModelScope.launch {
            procesar(repositorio.eliminarCategoria(categoria), "Categoría eliminada")
        }
    }

    // ---------- PROVEEDORES ----------
    fun guardarProveedor(form: ProveedorForm, alTerminar: () -> Unit): Map<String, String> {
        val errores = Validador.validarProveedor(form)
        if (errores.isNotEmpty()) return errores
        viewModelScope.launch {
            procesar(repositorio.guardarProveedor(form.aEntidad()), "Proveedor guardado", alTerminar)
        }
        return emptyMap()
    }

    fun eliminarProveedor(proveedor: Proveedor) {
        viewModelScope.launch {
            procesar(repositorio.eliminarProveedor(proveedor), "Proveedor eliminado")
        }
    }

    // ---------- PREFERENCIA (DataStore) ----------
    fun guardarUsuario(nombre: String, alTerminar: () -> Unit): String? {
        Validador.validarUsuario(nombre)?.let { return it }
        viewModelScope.launch {
            preferencias.guardarUltimoUsuario(nombre)
            _mensajes.emit("Bienvenido, ${nombre.trim()}")
            alTerminar()
        }
        return null
    }

    companion object {
        // Fábrica: obtiene repositorio y preferencias desde PlantaformApp
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PlantaformApp
                InventarioViewModel(app.repositorio, app.preferencias)
            }
        }
    }
}
