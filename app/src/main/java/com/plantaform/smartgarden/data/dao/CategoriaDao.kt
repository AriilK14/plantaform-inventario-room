/*
 * DAO de categorías – operaciones CRUD sobre la tabla "categorias"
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
import com.plantaform.smartgarden.data.entity.Categoria
import com.plantaform.smartgarden.data.entity.CategoriaConPlantas
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoriaDao {

    // CREATE: ABORT lanza excepción si el nombre ya existe (índice único)
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(categoria: Categoria): Long

    // UPDATE: actualiza por clave primaria; devuelve filas afectadas
    @Update
    suspend fun actualizar(categoria: Categoria): Int

    // DELETE: falla si la categoría tiene plantas (FK RESTRICT)
    @Delete
    suspend fun eliminar(categoria: Categoria): Int

    // READ: lista reactiva ordenada; Flow emite de nuevo con cada cambio
    @Query("SELECT * FROM categorias ORDER BY nombre ASC")
    fun obtenerTodas(): Flow<List<Categoria>>

    // READ con relación 1:N (categoría + sus plantas)
    @Transaction
    @Query("SELECT * FROM categorias ORDER BY nombre ASC")
    fun obtenerConPlantas(): Flow<List<CategoriaConPlantas>>

    // Conteo usado para sembrar datos de ejemplo solo la primera vez
    @Query("SELECT COUNT(*) FROM categorias")
    suspend fun contar(): Int
}
