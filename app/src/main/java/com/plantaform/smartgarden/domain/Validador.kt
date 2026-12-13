/*
 * Reglas de validación del inventario (Kotlin puro, se prueba con JUnit sin emulador)
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.domain

object Validador {

    // Límites del negocio (se documentan en los casos de prueba límite)
    const val NOMBRE_MIN = 3
    const val NOMBRE_MAX = 50
    const val CANTIDAD_MIN = 0
    const val CANTIDAD_MAX = 9999
    const val RIEGO_MIN = 1
    const val RIEGO_MAX = 30
    const val DESCRIPCION_MAX = 120
    val TIPOS_PROVEEDOR = listOf("Donante", "Vivero", "Compra")

    private val REGEX_TELEFONO = Regex("^09\\d{8}$")
    private val REGEX_EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val REGEX_USUARIO = Regex("^[A-Za-z0-9_.]{3,30}$")

    // Texto obligatorio con longitud mínima y máxima; devuelve null si es válido
    fun validarTexto(valor: String, campo: String, min: Int = NOMBRE_MIN, max: Int = NOMBRE_MAX): String? {
        val t = valor.trim()
        return when {
            t.isEmpty() -> "$campo: campo obligatorio"
            t.length < min -> "$campo: mínimo $min caracteres"
            t.length > max -> "$campo: máximo $max caracteres"
            else -> null
        }
    }

    // Entero obligatorio dentro de un rango [min, max]
    fun validarEntero(valor: String, campo: String, min: Int, max: Int): String? {
        val t = valor.trim()
        if (t.isEmpty()) return "$campo: campo obligatorio"
        val n = t.toIntOrNull() ?: return "$campo: debe ser un número entero"
        return when {
            n < min -> "$campo: el valor mínimo es $min"
            n > max -> "$campo: el valor máximo es $max"
            else -> null
        }
    }

    // Celular ecuatoriano: 10 dígitos que empiezan con 09
    fun validarTelefono(valor: String): String? =
        if (REGEX_TELEFONO.matches(valor.trim())) null
        else "Teléfono: 10 dígitos y debe empezar con 09"

    // Formato básico de correo electrónico
    fun validarEmail(valor: String): String? =
        if (REGEX_EMAIL.matches(valor.trim())) null
        else "Correo: formato inválido (ej. vivero@correo.com)"

    // Usuario guardado en DataStore: 3–30 letras, números, punto o guion bajo
    fun validarUsuario(valor: String): String? =
        if (REGEX_USUARIO.matches(valor.trim())) null
        else "Usuario: 3 a 30 caracteres, sin espacios (letras, números, . o _)"

    // Valida el formulario completo de planta; el mapa vacío significa "todo correcto"
    fun validarPlanta(f: PlantaForm): Map<String, String> = buildMap {
        validarTexto(f.nombre, "Nombre")?.let { put("nombre", it) }
        validarTexto(f.especie, "Especie")?.let { put("especie", it) }
        validarEntero(f.cantidad, "Cantidad", CANTIDAD_MIN, CANTIDAD_MAX)?.let { put("cantidad", it) }
        validarEntero(f.riegoCadaDias, "Riego (días)", RIEGO_MIN, RIEGO_MAX)?.let { put("riego", it) }
        validarTexto(f.ubicacion, "Ubicación", 2, 40)?.let { put("ubicacion", it) }
        if (f.categoriaId == null) put("categoria", "Selecciona una categoría")
        if (f.proveedorId == null) put("proveedor", "Selecciona un proveedor")
    }

    // Valida el formulario de categoría (descripción opcional, máx. 120)
    fun validarCategoria(f: CategoriaForm): Map<String, String> = buildMap {
        validarTexto(f.nombre, "Nombre")?.let { put("nombre", it) }
        if (f.descripcion.trim().length > DESCRIPCION_MAX) {
            put("descripcion", "Descripción: máximo $DESCRIPCION_MAX caracteres")
        }
    }

    // Valida el formulario de proveedor
    fun validarProveedor(f: ProveedorForm): Map<String, String> = buildMap {
        validarTexto(f.nombre, "Nombre")?.let { put("nombre", it) }
        if (f.tipo !in TIPOS_PROVEEDOR) put("tipo", "Tipo: elige Donante, Vivero o Compra")
        validarTelefono(f.telefono)?.let { put("telefono", it) }
        validarEmail(f.email)?.let { put("email", it) }
    }
}
