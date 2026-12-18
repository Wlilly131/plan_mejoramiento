# Prompt ajustado: interfaz web de la API Biblioteca (biblioteca2)

> Versión del prompt original corregida para que coincida con lo que **sí existe** en este proyecto.
> Cambios respecto al original:
> - Las rutas no usan `/api/v1`.
> - "Usuarios" se llaman **socios** y no tienen estado activo/inactivo.
> - Los errores llegan en `ErrorRespuesta` (`mensaje` y `errores`).
> - La devolución es `PUT /prestamos/{id}/devolucion`.
> - Swagger está en `/swagger-ui.html`.

---

Crea una interfaz web moderna, limpia y responsive en `src/main/resources/static/`. Debe abrirse sola al entrar a **http://localhost:8080/**, gracias a la página de bienvenida de Spring Boot. Debe consumir los endpoints REST que ya existen en este proyecto:

| Recurso | Endpoints |
|---|---|
| Libros | `GET /libros` · `GET /libros/{id}` · `POST /libros` · `PUT /libros/{id}` · `DELETE /libros/{id}` |
| Revistas | `GET /revistas` · `GET /revistas/{id}` · `POST /revistas` · `PUT /revistas/{id}` · `DELETE /revistas/{id}` |
| Materiales (libros + revistas) | `GET /materiales` · `GET /materiales/disponibles` · `GET /materiales/buscar?titulo=` · `GET /materiales/{id}` |
| Socios | `GET /socios` · `GET /socios/{id}` · `GET /socios/{id}/prestamos` · `POST /socios` · `PUT /socios/{id}` · `DELETE /socios/{id}` |
| Préstamos | `GET /prestamos` · `GET /prestamos?activos=true` · `GET /prestamos/{id}` · `POST /prestamos` · `PUT /prestamos/{id}/devolucion` |

**Datos de cada recurso**
- **Libro:** `titulo` (3–100), `autor`, `isbn` (10–17 caracteres: dígitos, guiones o X) y `anioPublicacion` (≥ 1450). Se presta 15 días, con multa de $1.000 por día.
- **Revista:** `titulo`, `anioPublicacion` y `numeroEdicion` (> 0). Se presta 3 días, con multa de $500 por día.
- **Socio:** `nombre`, `documento` (6–12 dígitos) y `correo`.
- **Préstamo:** se crea con `socioId` y `materialId`. La respuesta trae `estado` (`ACTIVO`, `VENCIDO` o `DEVUELTO`), `fechaLimite`, `diasRetraso` y `multa`.

## 1. Archivos en `src/main/resources/static/`

**`index.html`:** panel con barra lateral; en el celular pasa a pestañas. Secciones:
- **Resumen:**
  - Tarjetas con contadores: total de libros, total de revistas, socios y préstamos activos (cuántos están vencidos).
  - Tabla de préstamos activos con un botón rápido **Devolver**.
- **Libros:**
  - Tabla con búsqueda por título, autor o ISBN y filtro de disponibilidad.
  - Insignia **Disponible** / **Prestado**.
  - Ventana para crear y editar; eliminar con confirmación.
- **Revistas:** igual que Libros, con el número de edición.
- **Socios:**
  - Tabla con nombre, documento y correo, más una insignia de préstamos activos (`n / 3`), calculada a partir de `GET /prestamos?activos=true`.
  - CRUD completo y botón **Historial** (`GET /socios/{id}/prestamos`).
- **Préstamos:**
  - Formulario para registrar un préstamo: el socio y el material se eligen en desplegables cargados de `GET /socios` y `GET /materiales/disponibles`.
  - Antes de confirmar, mostrar la fecha límite y la multa diaria del material.
  - Historial con filtros (todos, activos, vencidos, devueltos) y botón **Registrar devolución** (`PUT /prestamos/{id}/devolucion`). Si hubo multa, mostrarla.

**`styles.css`:** estilo de panel de biblioteca:
- Paleta azul oscuro / índigo y blanco.
- Tarjetas con sombra suave, insignias de estado y ventanas limpias.
- Botones claros y diseño responsive.

**`app.js`:**
- Usar `fetch()` con rutas relativas, para que funcione en cualquier puerto.
- Mostrar avisos (*toasts*) claros:
  - En éxito (200, 201, 204).
  - En los errores controlados (400, 404, 409): leer `mensaje` de `ErrorRespuesta` y mostrar cada error de `errores` debajo de su campo del formulario.

## 2. Verificaciones

- Que ningún controlador esté mapeado a `/` y le quite la ruta a `index.html`.
- Que Swagger siga funcionando en `/swagger-ui.html` (y en `/swagger-ui/index.html`).
- Que `mvnw verify` siga pasando: pruebas, cobertura y Checkstyle.

## 3. Sugerencias incluidas

- Indicador de conexión con la API en la barra lateral.
- Multa estimada de los préstamos vencidos: días de retraso × multa diaria del material.
- Confirmación antes de eliminar y de devolver.
- Enlace directo a Swagger.
- Datos protegidos contra inyección de HTML: el texto del usuario se inserta como texto, no como HTML.
