/*
 * Pruebas unitarias de las validaciones (casos normales, límite y de error)
 * Autor: Ariel Israel Cadena Raza
 * Fecha: 13/12/2026
 */
package com.plantaform.smartgarden.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadorTest {

    // Formulario base válido; cada prueba cambia un solo campo
    private val plantaValida = PlantaForm(
        nombre = "Albahaca genovesa", especie = "Ocimum basilicum", cantidad = "24",
        riegoCadaDias = "2", ubicacion = "Estante A1", categoriaId = 1, proveedorId = 1
    )

    @Test fun cp01_plantaNormal_esValida() =
        assertTrue(Validador.validarPlanta(plantaValida).isEmpty())

    @Test fun cp07_cantidadCero_limiteInferior_esValida() =
        assertTrue(Validador.validarPlanta(plantaValida.copy(cantidad = "0")).isEmpty())

    @Test fun cp08a_cantidad9999_limiteSuperior_esValida() =
        assertTrue(Validador.validarPlanta(plantaValida.copy(cantidad = "9999")).isEmpty())

    @Test fun cp08b_cantidad10000_fueraDeRango() =
        assertEquals("Cantidad: el valor máximo es 9999", Validador.validarPlanta(plantaValida.copy(cantidad = "10000"))["cantidad"])

    @Test fun cp09a_nombreDe3Caracteres_esValido() =
        assertNull(Validador.validarTexto("Ajo", "Nombre"))

    @Test fun cp09b_nombreDe2Caracteres_esError() =
        assertEquals("Nombre: mínimo 3 caracteres", Validador.validarTexto("Aj", "Nombre"))

    @Test fun cp10_riegoLimites() {
        assertNull(Validador.validarEntero("1", "Riego (días)", 1, 30))
        assertNull(Validador.validarEntero("30", "Riego (días)", 1, 30))
        assertEquals("Riego (días): el valor máximo es 30", Validador.validarEntero("31", "Riego (días)", 1, 30))
    }

    @Test fun cp11_nombreVacio_esError() =
        assertEquals("Nombre: campo obligatorio", Validador.validarPlanta(plantaValida.copy(nombre = "   "))["nombre"])

    @Test fun cp12_cantidadNoEntera_esError() {
        assertEquals("Cantidad: debe ser un número entero", Validador.validarPlanta(plantaValida.copy(cantidad = "12.5"))["cantidad"])
        assertEquals("Cantidad: el valor mínimo es 0", Validador.validarPlanta(plantaValida.copy(cantidad = "-5"))["cantidad"])
    }

    @Test fun cp15_telefonoYCorreoInvalidos() {
        val errores = Validador.validarProveedor(ProveedorForm(nombre = "Vivero X", tipo = "Vivero", telefono = "12345", email = "correo@"))
        assertEquals("Teléfono: 10 dígitos y debe empezar con 09", errores["telefono"])
        assertEquals("Correo: formato inválido (ej. vivero@correo.com)", errores["email"])
    }

    @Test fun cp16_sinCategoriaNiProveedor_esError() {
        val errores = Validador.validarPlanta(plantaValida.copy(categoriaId = null, proveedorId = null))
        assertEquals("Selecciona una categoría", errores["categoria"])
        assertEquals("Selecciona un proveedor", errores["proveedor"])
    }

    @Test fun cp06_usuarioDataStore() {
        assertNull(Validador.validarUsuario("ariel.cadena"))
        assertTrue(Validador.validarUsuario("ab") != null)        // muy corto
        assertTrue(Validador.validarUsuario("ariel cadena") != null) // con espacio
    }
}
