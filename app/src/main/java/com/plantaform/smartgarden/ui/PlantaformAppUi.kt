/*
 * Estructura principal de la app: barra superior, navegación inferior y cambio de pantallas
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.plantaform.smartgarden.ui.screens.CategoriasScreen
import com.plantaform.smartgarden.ui.screens.PlantaDetalleScreen
import com.plantaform.smartgarden.ui.screens.PlantaFormScreen
import com.plantaform.smartgarden.ui.screens.PlantasScreen
import com.plantaform.smartgarden.ui.screens.ProveedoresScreen
import com.plantaform.smartgarden.ui.screens.UsuarioDialog

// Pantallas posibles de la app (navegación basada en estado)
sealed interface Pantalla {
    data object Plantas : Pantalla
    data object Categorias : Pantalla
    data object Proveedores : Pantalla
    data class FormPlanta(val idPlanta: Long?) : Pantalla   // null = registrar, id = editar
    data class DetallePlanta(val idPlanta: Long) : Pantalla
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantaformAppUi(vm: InventarioViewModel) {
    var pantalla by remember { mutableStateOf<Pantalla>(Pantalla.Plantas) }
    var mostrarUsuario by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val usuario by vm.ultimoUsuario.collectAsStateWithLifecycle()

    // Muestra en un Snackbar cada mensaje de éxito o error del ViewModel
    LaunchedEffect(Unit) { vm.mensajes.collect { snackbar.showSnackbar(it) } }

    // Si DataStore no tiene usuario guardado, se pide al abrir la app
    LaunchedEffect(usuario) { if (usuario == "") mostrarUsuario = true }

    val esPrincipal = pantalla == Pantalla.Plantas ||
        pantalla == Pantalla.Categorias || pantalla == Pantalla.Proveedores

    // Botón "atrás" del sistema en formularios y detalle vuelve a la lista
    BackHandler(enabled = !esPrincipal) { pantalla = Pantalla.Plantas }

    val titulo = when (pantalla) {
        Pantalla.Plantas -> "Inventario de plantas"
        Pantalla.Categorias -> "Categorías"
        Pantalla.Proveedores -> "Proveedores y donantes"
        is Pantalla.FormPlanta -> if ((pantalla as Pantalla.FormPlanta).idPlanta == null) "Registrar planta" else "Editar planta"
        is Pantalla.DetallePlanta -> "Detalle de planta"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(titulo)
                        Text(
                            "Plantaform · Usuario: ${usuario ?: "…"}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                navigationIcon = {
                    if (!esPrincipal) {
                        IconButton(onClick = { pantalla = Pantalla.Plantas }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { mostrarUsuario = true }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Cambiar usuario")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            if (esPrincipal) {
                NavigationBar {
                    NavigationBarItem(
                        selected = pantalla == Pantalla.Plantas,
                        onClick = { pantalla = Pantalla.Plantas },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Plantas") }
                    )
                    NavigationBarItem(
                        selected = pantalla == Pantalla.Categorias,
                        onClick = { pantalla = Pantalla.Categorias },
                        icon = { Icon(Icons.Default.Star, contentDescription = null) },
                        label = { Text("Categorías") }
                    )
                    NavigationBarItem(
                        selected = pantalla == Pantalla.Proveedores,
                        onClick = { pantalla = Pantalla.Proveedores },
                        icon = { Icon(Icons.Default.Person, contentDescription = null) },
                        label = { Text("Proveedores") }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (val p = pantalla) {
                Pantalla.Plantas -> PlantasScreen(
                    vm = vm,
                    onAgregar = { pantalla = Pantalla.FormPlanta(null) },
                    onVer = { id -> pantalla = Pantalla.DetallePlanta(id) }
                )
                Pantalla.Categorias -> CategoriasScreen(vm)
                Pantalla.Proveedores -> ProveedoresScreen(vm)
                is Pantalla.FormPlanta -> PlantaFormScreen(
                    vm = vm,
                    idPlanta = p.idPlanta,
                    onTerminar = { pantalla = Pantalla.Plantas }
                )
                is Pantalla.DetallePlanta -> PlantaDetalleScreen(
                    vm = vm,
                    idPlanta = p.idPlanta,
                    onEditar = { id -> pantalla = Pantalla.FormPlanta(id) },
                    onEliminada = { pantalla = Pantalla.Plantas }
                )
            }
        }
    }

    // Diálogo para guardar el usuario en DataStore
    if (mostrarUsuario) {
        UsuarioDialog(
            actual = usuario ?: "",
            onGuardar = { nombre -> vm.guardarUsuario(nombre) { mostrarUsuario = false } },
            onCerrar = { if (!usuario.isNullOrBlank()) mostrarUsuario = false }
        )
    }
}
