/*
 * Estados de formulario (lo que el usuario escribe, aún sin validar)
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.domain

import com.plantaform.smartgarden.data.entity.Categoria
import com.plantaform.smartgarden.data.entity.Planta
import com.plantaform.smartgarden.data.entity.Proveedor

// Los números se guardan como texto para poder validar entradas como "abc" o "12.5"
data class PlantaForm(
    val idPlanta: Long = 0,
    val nombre: String = "",
    val especie: String = "",
    val cantidad: String = "",
    val riegoCadaDias: String = "",
    val ubicacion: String = "",
    val categoriaId: Long? = null,
    val proveedorId: Long? = null,
    val fechaRegistro: Long = 0
) {
    // Convierte el formulario ya validado en entidad Room
    fun aEntidad(): Planta = Planta(
        idPlanta = idPlanta,
        nombre = nombre.trim(),
        especie = especie.trim(),
        cantidad = cantidad.trim().toInt(),
        riegoCadaDias = riegoCadaDias.trim().toInt(),
        ubicacion = ubicacion.trim(),
        fechaRegistro = if (fechaRegistro == 0L) System.currentTimeMillis() else fechaRegistro,
        categoriaId = requireNotNull(categoriaId),
        proveedorId = requireNotNull(proveedorId)
    )

    companion object {
        // Carga una planta existente en el formulario (modo edición)
        fun desde(p: Planta) = PlantaForm(
            p.idPlanta, p.nombre, p.especie, p.cantidad.toString(), p.riegoCadaDias.toString(),
            p.ubicacion, p.categoriaId, p.proveedorId, p.fechaRegistro
        )
    }
}

data class CategoriaForm(
    val idCategoria: Long = 0,
    val nombre: String = "",
    val descripcion: String = ""
) {
    fun aEntidad() = Categoria(idCategoria, nombre.trim(), descripcion.trim())

    companion object {
        fun desde(c: Categoria) = CategoriaForm(c.idCategoria, c.nombre, c.descripcion)
    }
}

data class ProveedorForm(
    val idProveedor: Long = 0,
    val nombre: String = "",
    val tipo: String = "Vivero",
    val telefono: String = "",
    val email: String = ""
) {
    fun aEntidad() = Proveedor(idProveedor, nombre.trim(), tipo, telefono.trim(), email.trim().lowercase())

    companion object {
        fun desde(p: Proveedor) = ProveedorForm(p.idProveedor, p.nombre, p.tipo, p.telefono, p.email)
    }
}
