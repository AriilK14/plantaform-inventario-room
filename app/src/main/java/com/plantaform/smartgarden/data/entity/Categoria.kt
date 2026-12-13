/*
 * Entidad Categoria – tabla "categorias" del inventario Plantaform
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Agrupa las plantas por tipo (hierbas, hortalizas, suculentas, kits).
// El índice único impide categorías con el mismo nombre.
@Entity(
    tableName = "categorias",
    indices = [Index(value = ["nombre"], unique = true)]
)
data class Categoria(
    @PrimaryKey(autoGenerate = true) val idCategoria: Long = 0, // PK autoincremental
    val nombre: String,                                          // nombre único de la categoría
    val descripcion: String                                      // texto opcional (máx. 120)
)
