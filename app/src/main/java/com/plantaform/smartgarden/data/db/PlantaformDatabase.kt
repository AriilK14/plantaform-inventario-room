/*
 * Base de datos Room del inventario Plantaform
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.plantaform.smartgarden.data.dao.CategoriaDao
import com.plantaform.smartgarden.data.dao.PlantaDao
import com.plantaform.smartgarden.data.dao.ProveedorDao
import com.plantaform.smartgarden.data.entity.Categoria
import com.plantaform.smartgarden.data.entity.Planta
import com.plantaform.smartgarden.data.entity.Proveedor

// Declara las 3 tablas y la versión del esquema. exportSchema guarda el JSON en app/schemas.
@Database(
    entities = [Categoria::class, Proveedor::class, Planta::class],
    version = 1,
    exportSchema = true
)
abstract class PlantaformDatabase : RoomDatabase() {

    // Room genera la implementación de cada DAO
    abstract fun categoriaDao(): CategoriaDao
    abstract fun proveedorDao(): ProveedorDao
    abstract fun plantaDao(): PlantaDao

    companion object {
        const val NOMBRE_BD = "plantaform_inventario.db"

        @Volatile
        private var instancia: PlantaformDatabase? = null

        // Singleton: una sola conexión a la base para toda la app (thread-safe)
        fun obtenerInstancia(context: Context): PlantaformDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    PlantaformDatabase::class.java,
                    NOMBRE_BD
                ).build().also { instancia = it }
            }
    }
}
