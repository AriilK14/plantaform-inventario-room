/*
 * Repositorio del inventario: única puerta de acceso a los datos para el ViewModel
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.plantaform.smartgarden.data.dao.CategoriaDao
import com.plantaform.smartgarden.data.dao.PlantaDao
import com.plantaform.smartgarden.data.dao.ProveedorDao
import com.plantaform.smartgarden.data.entity.Categoria
import com.plantaform.smartgarden.data.entity.CategoriaConPlantas
import com.plantaform.smartgarden.data.entity.Planta
import com.plantaform.smartgarden.data.entity.PlantaConDetalle
import com.plantaform.smartgarden.data.entity.Proveedor
import com.plantaform.smartgarden.data.entity.ProveedorConPlantas
import kotlinx.coroutines.flow.Flow

class InventarioRepository(
    private val categoriaDao: CategoriaDao,
    private val proveedorDao: ProveedorDao,
    private val plantaDao: PlantaDao
) {
    // ---------- Lecturas reactivas (Flow) ----------
    val plantas: Flow<List<PlantaConDetalle>> = plantaDao.obtenerConDetalle()
    val categoriasConPlantas: Flow<List<CategoriaConPlantas>> = categoriaDao.obtenerConPlantas()
    val proveedoresConPlantas: Flow<List<ProveedorConPlantas>> = proveedorDao.obtenerConPlantas()

    fun buscarPlantas(texto: String): Flow<List<PlantaConDetalle>> = plantaDao.buscar(texto.trim())
    fun detallePlanta(id: Long): Flow<PlantaConDetalle?> = plantaDao.obtenerDetallePorId(id)

    // ---------- Escrituras con manejo de errores ----------
    // Ejecuta una operación de BD y traduce errores técnicos a mensajes para el usuario
    private suspend fun ejecutar(mensajeRestriccion: String, bloque: suspend () -> Unit): Result<Unit> =
        try {
            bloque()
            Result.success(Unit)
        } catch (e: SQLiteConstraintException) {
            Result.failure(Exception(mensajeRestriccion))
        } catch (e: Exception) {
            Result.failure(Exception("Error inesperado en la base de datos: ${e.message}"))
        }

    // Inserta si es nueva (id = 0) o actualiza si ya existe
    suspend fun guardarCategoria(c: Categoria) =
        ejecutar("Ya existe una categoría con ese nombre") {
            if (c.idCategoria == 0L) categoriaDao.insertar(c) else categoriaDao.actualizar(c)
        }

    suspend fun eliminarCategoria(c: Categoria) =
        ejecutar("No se puede eliminar \"${c.nombre}\": tiene plantas asociadas") {
            categoriaDao.eliminar(c)
        }

    suspend fun guardarProveedor(p: Proveedor) =
        ejecutar("Ya existe un proveedor con ese correo") {
            if (p.idProveedor == 0L) proveedorDao.insertar(p) else proveedorDao.actualizar(p)
        }

    suspend fun eliminarProveedor(p: Proveedor) =
        ejecutar("No se puede eliminar \"${p.nombre}\": tiene plantas asociadas") {
            proveedorDao.eliminar(p)
        }

    suspend fun guardarPlanta(p: Planta) =
        ejecutar("La categoría o el proveedor seleccionado ya no existe") {
            if (p.idPlanta == 0L) plantaDao.insertar(p) else plantaDao.actualizar(p)
        }

    suspend fun eliminarPlanta(p: Planta) =
        ejecutar("No se pudo eliminar la planta") { plantaDao.eliminar(p) }

    // ---------- Datos de ejemplo Plantaform (solo si la base está vacía) ----------
    suspend fun sembrarDatosSiVacio() {
        if (categoriaDao.contar() > 0 || plantaDao.contar() > 0) return

        val hierbas = categoriaDao.insertar(Categoria(nombre = "Hierbas aromáticas", descripcion = "Albahaca, menta, cilantro"))
        val hortalizas = categoriaDao.insertar(Categoria(nombre = "Hortalizas de hoja", descripcion = "Lechugas y espinacas para huerto interior"))
        val suculentas = categoriaDao.insertar(Categoria(nombre = "Suculentas", descripcion = "Plantas de bajo riego"))
        val kits = categoriaDao.insertar(Categoria(nombre = "Kits Smart Garden", descripcion = "Cápsulas de semillas para el huerto inteligente"))

        val vivero = proveedorDao.insertar(Proveedor(nombre = "Vivero Los Andes", tipo = "Vivero", telefono = "0991234567", email = "ventas@viveroandes.ec"))
        val semillas = proveedorDao.insertar(Proveedor(nombre = "Semillas del Valle", tipo = "Compra", telefono = "0987654321", email = "pedidos@semillasvalle.ec"))
        val donante = proveedorDao.insertar(Proveedor(nombre = "Club de Huertos UTI", tipo = "Donante", telefono = "0961112233", email = "huertos@uti.edu.ec"))

        listOf(
            Planta(nombre = "Albahaca genovesa", especie = "Ocimum basilicum", cantidad = 24, riegoCadaDias = 2, ubicacion = "Estante A1", categoriaId = hierbas, proveedorId = vivero),
            Planta(nombre = "Menta", especie = "Mentha spicata", cantidad = 12, riegoCadaDias = 2, ubicacion = "Estante A2", categoriaId = hierbas, proveedorId = donante),
            Planta(nombre = "Lechuga crespa", especie = "Lactuca sativa", cantidad = 18, riegoCadaDias = 1, ubicacion = "Módulo B1", categoriaId = hortalizas, proveedorId = semillas),
            Planta(nombre = "Aloe vera", especie = "Aloe barbadensis", cantidad = 6, riegoCadaDias = 14, ubicacion = "Ventana C1", categoriaId = suculentas, proveedorId = vivero),
            Planta(nombre = "Cápsula tomate cherry", especie = "Solanum lycopersicum", cantidad = 10, riegoCadaDias = 3, ubicacion = "Bodega D1", categoriaId = kits, proveedorId = semillas)
        ).forEach { plantaDao.insertar(it) }
    }
}
