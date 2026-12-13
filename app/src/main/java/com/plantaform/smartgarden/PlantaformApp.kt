/*
 * Clase Application: contenedor manual de dependencias (BD, repositorio, preferencias)
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden

import android.app.Application
import com.plantaform.smartgarden.data.db.PlantaformDatabase
import com.plantaform.smartgarden.data.prefs.PreferenciasUsuario
import com.plantaform.smartgarden.data.repository.InventarioRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class PlantaformApp : Application() {

    // Alcance de corrutinas de toda la app (para la carga inicial de datos)
    private val alcanceApp = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // "by lazy": se crean la primera vez que se usan
    val baseDatos by lazy { PlantaformDatabase.obtenerInstancia(this) }
    val repositorio by lazy {
        InventarioRepository(baseDatos.categoriaDao(), baseDatos.proveedorDao(), baseDatos.plantaDao())
    }
    val preferencias by lazy { PreferenciasUsuario(this) }

    // Al iniciar la app se cargan datos de ejemplo si la base está vacía
    override fun onCreate() {
        super.onCreate()
        alcanceApp.launch { repositorio.sembrarDatosSiVacio() }
    }
}
