# Plantaform – Inventario local con Room y Jetpack Compose

**Autor:** Ariel Israel Cadena Raza · **Materia:** Aplicaciones Móviles (paralelo A) · **Docente:** Ing. Juan Francisco Pabón Alajo
**Universidad Tecnológica Indoamérica** · 13/12/2026

Módulo de inventario del PIS **Plantaform – Smart Garden**: registra plantas, categorías y proveedores/donantes en una base local Room (SQLite) con CRUD completo en Jetpack Compose.

## Tecnologías
- Kotlin 2.1 · Jetpack Compose (Material 3) · Room 2.6.1 con KSP · DataStore Preferences 1.1.1
- Arquitectura: UI (Compose) → ViewModel (StateFlow) → Repositorio → DAO → Room

## Modelo de datos
| Tabla | Clave | Relación |
|---|---|---|
| `categorias` | `idCategoria` (PK), `nombre` único | 1:N con plantas |
| `proveedores` | `idProveedor` (PK), `email` único | 1:N con plantas |
| `plantas` | `idPlanta` (PK), `categoriaId` (FK), `proveedorId` (FK) | N:1 con ambas, `ON DELETE RESTRICT` |

## Cómo ejecutar
1. Abrir la carpeta en Android Studio y esperar el *Gradle Sync*.
2. Ejecutar en un emulador con API 26 o superior.
3. Al primer inicio la app pide un usuario (DataStore) y carga datos de ejemplo.
4. Pruebas unitarias: clic derecho en `app/src/test/.../ValidadorTest` → *Run*.

## Validaciones principales
- Nombre: obligatorio, 3–50 caracteres · Cantidad: entero 0–9999 · Riego: entero 1–30 días
- Teléfono: `09XXXXXXXX` · Correo con formato válido · Categoría y proveedor obligatorios
- Categoría duplicada o borrado con plantas asociadas → mensaje claro (sin cerrar la app)
