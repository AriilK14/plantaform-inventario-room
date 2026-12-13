/*
 * Preferencias simples con Jetpack DataStore (último usuario que usó la app)
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// Archivo de DataStore: /data/data/<paquete>/files/datastore/preferencias_plantaform.preferences_pb
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "preferencias_plantaform")

class PreferenciasUsuario(private val context: Context) {

    // Lee el último usuario como Flow; si el archivo falla devuelve vacío en vez de cerrar la app
    val ultimoUsuario: Flow<String> = context.dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs -> prefs[CLAVE_ULTIMO_USUARIO] ?: "" }

    // Guarda (o reemplaza) el último usuario de forma asíncrona y segura
    suspend fun guardarUltimoUsuario(nombre: String) {
        context.dataStore.edit { prefs -> prefs[CLAVE_ULTIMO_USUARIO] = nombre.trim() }
    }

    companion object {
        private val CLAVE_ULTIMO_USUARIO = stringPreferencesKey("ultimo_usuario")
    }
}
