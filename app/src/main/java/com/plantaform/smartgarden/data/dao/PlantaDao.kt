/*
 * DAO de plantas – CRUD y consultas con datos relacionados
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
import com.plantaform.smartgarden.data.entity.Planta
import com.plantaform.smartgarden.data.entity.PlantaConDetalle
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantaDao {

    // CREATE: inserta una planta; falla si la FK no existe
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(planta: Planta): Long

    // UPDATE por clave primaria
    @Update
    suspend fun actualizar(planta: Planta): Int

    // DELETE de una planta
    @Delete
    suspend fun eliminar(planta: Planta): Int

    // READ: todas las plantas con su categoría y proveedor (relación)
    @Transaction
    @Query("SELECT * FROM plantas ORDER BY nombre ASC")
    fun obtenerConDetalle(): Flow<List<PlantaConDetalle>>

    // READ: búsqueda por nombre o especie (LIKE)
    @Transaction
    @Query(
        "SELECT * FROM plantas " +
            "WHERE nombre LIKE '%' || :texto || '%' OR especie LIKE '%' || :texto || '%' " +
            "ORDER BY nombre ASC"
    )
    fun buscar(texto: String): Flow<List<PlantaConDetalle>>

    // READ: detalle de una sola planta (null si fue eliminada)
    @Transaction
    @Query("SELECT * FROM plantas WHERE idPlanta = :id")
    fun obtenerDetallePorId(id: Long): Flow<PlantaConDetalle?>

    // Conteo usado para sembrar datos de ejemplo
    @Query("SELECT COUNT(*) FROM plantas")
    suspend fun contar(): Int
}
