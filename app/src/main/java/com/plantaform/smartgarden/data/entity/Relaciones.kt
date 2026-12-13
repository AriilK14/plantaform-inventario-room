/*
 * Clases de relación de Room (consultas con datos relacionados)
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.data.entity

import androidx.room.Embedded
import androidx.room.Relation

// Planta + su categoría + su proveedor: se usa en la lista y en la pantalla de detalle.
data class PlantaConDetalle(
    @Embedded val planta: Planta,
    @Relation(parentColumn = "categoriaId", entityColumn = "idCategoria")
    val categoria: Categoria,
    @Relation(parentColumn = "proveedorId", entityColumn = "idProveedor")
    val proveedor: Proveedor
)

// Relación 1:N – una categoría con todas sus plantas (para mostrar el conteo).
data class CategoriaConPlantas(
    @Embedded val categoria: Categoria,
    @Relation(parentColumn = "idCategoria", entityColumn = "categoriaId")
    val plantas: List<Planta>
)

// Relación 1:N – un proveedor con todas las plantas que aportó.
data class ProveedorConPlantas(
    @Embedded val proveedor: Proveedor,
    @Relation(parentColumn = "idProveedor", entityColumn = "proveedorId")
    val plantas: List<Planta>
)
