/*
 * Entidad Proveedor – tabla "proveedores" (viveros, compras y donantes)
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Origen de cada planta. El campo "tipo" distingue si llegó por donación,
// desde un vivero o por compra. El correo es único.
@Entity(
    tableName = "proveedores",
    indices = [Index(value = ["email"], unique = true)]
)
data class Proveedor(
    @PrimaryKey(autoGenerate = true) val idProveedor: Long = 0, // PK autoincremental
    val nombre: String,                                          // nombre del vivero/donante
    val tipo: String,                                            // "Donante", "Vivero" o "Compra"
    val telefono: String,                                        // celular Ecuador: 09XXXXXXXX
    val email: String                                            // correo de contacto (único)
)
