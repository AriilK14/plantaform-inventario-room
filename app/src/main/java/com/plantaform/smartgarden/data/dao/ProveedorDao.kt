/*
 * DAO de proveedores – operaciones CRUD sobre la tabla "proveedores"
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.plantaform.smartgarden.data.entity.Proveedor
import com.plantaform.smartgarden.data.entity.ProveedorConPlantas
import kotlinx.coroutines.flow.Flow

@Dao
interface ProveedorDao {

    // CREATE: ABORT si el correo ya está registrado (índice único)
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(proveedor: Proveedor): Long

    // UPDATE por clave primaria
    @Update
    suspend fun actualizar(proveedor: Proveedor): Int

    // DELETE: falla si el proveedor tiene plantas (FK RESTRICT)
    @Delete
    suspend fun eliminar(proveedor: Proveedor): Int

    // READ: lista reactiva de proveedores
    @Query("SELECT * FROM proveedores ORDER BY nombre ASC")
    fun obtenerTodos(): Flow<List<Proveedor>>

    // READ con relación 1:N (proveedor + plantas aportadas)
    @Transaction
    @Query("SELECT * FROM proveedores ORDER BY nombre ASC")
    fun obtenerConPlantas(): Flow<List<ProveedorConPlantas>>
}
