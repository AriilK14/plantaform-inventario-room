/*
 * Entidad Planta – tabla "plantas" (el "bien" del inventario Plantaform)
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Cada planta pertenece a UNA categoría y viene de UN proveedor (relaciones N:1).
// onDelete = RESTRICT: no se puede borrar una categoría o proveedor con plantas asociadas.
@Entity(
    tableName = "plantas",
    foreignKeys = [
        ForeignKey(
            entity = Categoria::class,
            parentColumns = ["idCategoria"],
            childColumns = ["categoriaId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = Proveedor::class,
            parentColumns = ["idProveedor"],
            childColumns = ["proveedorId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("categoriaId"), Index("proveedorId")] // índices para las FK
)
data class Planta(
    @PrimaryKey(autoGenerate = true) val idPlanta: Long = 0,     // PK autoincremental
    val nombre: String,                                           // nombre común
    val especie: String,                                          // nombre científico/variedad
    val cantidad: Int,                                            // unidades en stock (0–9999)
    val riegoCadaDias: Int,                                       // frecuencia de riego (1–30)
    val ubicacion: String,                                        // estante o módulo del huerto
    val fechaRegistro: Long = System.currentTimeMillis(),         // fecha de ingreso (epoch ms)
    val categoriaId: Long,                                        // FK → categorias
    val proveedorId: Long                                         // FK → proveedores
)
