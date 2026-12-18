# Sistema de Gestión de Biblioteca — API REST

API REST en **Java 21 + Spring Boot 4.1** que aplica los cuatro pilares de la POO (abstracción, encapsulamiento, herencia y polimorfismo), con persistencia en **MySQL/MariaDB** mediante JPA, validaciones, manejo global de errores, documentación **Swagger** y pruebas automatizadas con **JUnit 5 + Mockito**.

Proyecto del *Plan de Mejoramiento 5T* · Tecnólogo en Análisis y Desarrollo de Software.

---

## 1. Requisitos

| Herramienta | Versión | Para qué |
|---|---|---|
| JDK | 21 (Temurin) | Compilar y ejecutar |
| IntelliJ IDEA | Community o Ultimate | IDE (trae Maven integrado) |
| XAMPP (MySQL/MariaDB) | Puerto 3306 | Base de datos |
| Postman | Cualquiera | Probar la API |

No hace falta instalar Maven: el proyecto incluye el *Maven Wrapper* (`mvnw` / `mvnw.cmd`).

## 2. Abrir el proyecto en IntelliJ IDEA

1. **File → Open…** y selecciona la carpeta `biblioteca` (la que contiene `pom.xml`). Elige **Open as Project** y confía en el proyecto.
2. Espera a que IntelliJ descargue las dependencias de Maven (barra de progreso abajo a la derecha).
3. **File → Project Structure → Project → SDK:** selecciona el JDK 21.
4. Si algo queda en rojo: panel **Maven** (lado derecho) → botón **Reload All Maven Projects**.

## 3. Base de datos

1. Abre el **XAMPP Control Panel** y pulsa **Start** en **MySQL**.
2. No hace falta crear nada: la base `bibliotecadb` y sus tablas se crean solas al arrancar (`createDatabaseIfNotExist=true` y `ddl-auto=update`).
3. La primera vez se cargan datos de ejemplo: 4 libros, 2 revistas y 3 socios.

**Credenciales fuera del código.** `application.properties` lee el usuario y la clave de variables de entorno:

```properties
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:}
```

Si no defines nada, usa lo de XAMPP por defecto (usuario `root` sin clave). Si tu MySQL tiene clave: **Run → Edit Configurations → Modify options → Environment variables** y agrega `DB_USER=...;DB_PASSWORD=...`.

**Sin MySQL (perfil `h2`):** para practicar sin XAMPP, agrega la variable de entorno `SPRING_PROFILES_ACTIVE=h2` en la misma ventana. Usa una base en memoria; los datos se pierden al detener la app.

> Con el MariaDB de XAMPP aparece en consola la advertencia `HHH000511 ... The 5.5.5 version for MySQLDialect is no longer supported`. Es informativa: MariaDB se anuncia como "5.5.5" ante el conector de MySQL. La API se probó completa contra el MariaDB 10.4 de XAMPP y funciona.

## 4. Ejecutar

Abre `src/main/java/com/ejemplo/biblioteca/BibliotecaApplication.java` y pulsa ▶ junto a `main`. En la consola debes ver:

```
Tomcat started on port 8080 (http)
Started BibliotecaApplication in ... seconds
```

| Recurso | URL |
|---|---|
| API | http://localhost:8080 |
| Swagger UI (documentación y pruebas desde el navegador) | http://localhost:8080/swagger-ui.html |
| Especificación OpenAPI (JSON) | http://localhost:8080/v3/api-docs |

Desde la terminal: `mvnw.cmd spring-boot:run` (Windows) o `./mvnw spring-boot:run`.

### Interfaz gráfica

Con la aplicación corriendo, abre **http://localhost:8080/**. Spring Boot sirve `src/main/resources/static/index.html` como página de inicio; ningún controlador usa la ruta `/`.

| Archivo | Qué hace |
|---|---|
| `static/index.html` | Estructura: menú lateral, las 5 vistas y las ventanas (formulario, confirmación, historial) |
| `static/styles.css` | Diseño índigo responsive; en el celular el menú pasa arriba y las tablas se ven como tarjetas |
| `static/app.js` | Llama a la API con `fetch()` (rutas relativas) y muestra los mensajes de `ErrorRespuesta` |

| Vista | Funciones |
|---|---|
| Resumen | Contadores de libros, revistas, socios y préstamos activos; préstamos activos con botón **Devolver** |
| Libros / Revistas | Listar, buscar, filtrar por disponibilidad, crear, editar y eliminar |
| Socios | CRUD, préstamos activos de cada socio (n / 3) e historial (`GET /socios/{id}/prestamos`) |
| Préstamos | Registrar (desplegables con socios y materiales disponibles), vista previa de la fecha límite y la multa, historial filtrable y **Registrar devolución** |

Las validaciones las hace la API: el formulario muestra cada mensaje de `errores` debajo de su campo, y los errores de negocio (409, 404) salen como aviso. No usa librerías externas, así que funciona sin internet.

## 5. Endpoints

| Recurso | Método y ruta | Respuesta |
|---|---|---|
| **Catálogo** (polimórfico) | `GET /materiales` · `GET /materiales/disponibles` · `GET /materiales/buscar?titulo=` · `GET /materiales/{id}` | 200 · 400 · 404 |
| **Libros** | `GET /libros` · `GET /libros/{id}` · `POST /libros` · `PUT /libros/{id}` · `DELETE /libros/{id}` | 200 · 201 · 204 · 400 · 404 · 409 |
| **Revistas** | `GET /revistas` · `GET /revistas/{id}` · `POST /revistas` · `PUT /revistas/{id}` · `DELETE /revistas/{id}` | 200 · 201 · 204 · 400 · 404 · 409 |
| **Socios** | `GET /socios` · `GET /socios/{id}` · `GET /socios/{id}/prestamos` · `POST /socios` · `PUT /socios/{id}` · `DELETE /socios/{id}` | 200 · 201 · 204 · 400 · 404 · 409 |
| **Préstamos** | `GET /prestamos?activos=true` · `GET /prestamos/{id}` · `POST /prestamos` · `PUT /prestamos/{id}/devolucion` | 200 · 201 · 400 · 404 · 409 |

Ejemplo de `POST /libros` (Body → raw → JSON):

```json
{
  "titulo": "El olvido que seremos",
  "autor": "Héctor Abad Faciolince",
  "isbn": "978-0000000059",
  "anioPublicacion": 2006
}
```

Ejemplo de `POST /prestamos`:

```json
{ "socioId": 1, "materialId": 1 }
```

Todas las respuestas de error tienen el mismo formato:

```json
{
  "estado": 400,
  "error": "Bad Request",
  "mensaje": "Los datos enviados no son válidos",
  "ruta": "/libros",
  "fecha": "2026-12-11T19:32:07",
  "errores": { "titulo": "El título debe tener entre 3 y 100 caracteres" }
}
```

## 6. Reglas de negocio

| Regla | Dónde vive | Código si falla |
|---|---|---|
| Título obligatorio, de 3 a 100 caracteres | `LibroRequest`, `RevistaRequest` (Bean Validation) | 400 |
| Año de publicación ≥ 1450 y no futuro | DTO (`@Min`) y setter de `Material` | 400 |
| ISBN único | `LibroService` | 409 |
| Documento del socio único | `SocioService` | 409 |
| Solo se presta material disponible | `PrestamoService` y `Material.prestar()` | 409 |
| Máximo 3 préstamos activos por socio | `PrestamoService` | 409 |
| Un libro se presta 15 días ($1.000/día de multa); una revista 3 días ($500/día) | `Libro` y `Revista` (polimorfismo) | — |
| No se devuelve dos veces un préstamo | `PrestamoService` y `Prestamo.registrarDevolucion()` | 409 |
| No se elimina un socio o material con préstamos registrados | Servicios | 409 |
| El id lo asigna la base de datos, nunca el cliente | DTOs sin `id` + `@GeneratedValue` | — |

## 7. Los 4 pilares de la POO en el código

| Pilar | Dónde verlo |
|---|---|
| **Abstracción** | [`Material`](src/main/java/com/ejemplo/biblioteca/model/Material.java) es `abstract` con métodos abstractos (`getTipo`, `diasMaximoPrestamo`, `multaPorDia`). La interfaz [`Prestable`](src/main/java/com/ejemplo/biblioteca/model/Prestable.java) define el contrato de lo que se puede prestar. |
| **Encapsulamiento** | Atributos `private`; setters que validan (`setAnioPublicacion`, `setTitulo`); sin `setId` ni `setDisponible` (solo `prestar()`/`devolver()` cambian la disponibilidad); `Socio.getPrestamos()` devuelve una lista de solo lectura. |
| **Herencia** | [`Libro`](src/main/java/com/ejemplo/biblioteca/model/Libro.java) y [`Revista`](src/main/java/com/ejemplo/biblioteca/model/Revista.java) `extends Material` y llaman a `super(...)`. En la base, `@Inheritance(SINGLE_TABLE)` guarda ambos en la tabla `materiales`. Las excepciones propias `extends RuntimeException`. |
| **Polimorfismo** | `diasMaximoPrestamo()` y `multaPorDia()` con `@Override`. [`Prestamo`](src/main/java/com/ejemplo/biblioteca/model/Prestamo.java) calcula la fecha límite y la multa sin saber si el material es libro o revista. `GET /materiales` devuelve una lista de `Material` donde cada elemento muestra sus propias reglas. |
| **Sobrecarga** | `Prestable.calcularMulta(long dias)` y `calcularMulta(LocalDate limite, LocalDate devolucion)`; constructores vacío y con parámetros. |

## 8. Arquitectura por capas (MVC)

```
src/main/java/com/ejemplo/biblioteca/
├── BibliotecaApplication.java   ← punto de entrada
├── controller/   ← reciben la petición HTTP y eligen el código de estado
├── service/      ← reglas de negocio (no conocen HTTP)
├── repository/   ← acceso a datos con Spring Data JPA (interfaces)
├── model/        ← entidades y jerarquía POO (Prestable, Material, Libro, Revista, Socio, Prestamo)
├── dto/          ← datos que entran y salen de la API (con validaciones)
├── exception/    ← excepciones del dominio y manejador global (@RestControllerAdvice)
└── config/       ← reloj, Swagger y datos iniciales
```

Relaciones JPA: `Socio 1 ── * Prestamo * ── 1 Material` (`@OneToMany` / `@ManyToOne`). Las dependencias se inyectan por constructor; ninguna clase crea sus dependencias con `new`.

## 9. Calidad: pruebas, cobertura y análisis estático

| Acción | Comando (Windows) | Resultado |
|---|---|---|
| Pruebas unitarias e integración | `mvnw.cmd test` | 68 pruebas, 0 fallos |
| Pruebas + verificación de cobertura (≥ 70 % en `service`) | `mvnw.cmd verify` | Reporte en `target/site/jacoco/index.html` |
| Análisis estático (Checkstyle) | `mvnw.cmd checkstyle:check` | Reglas en `config/checkstyle/checkstyle.xml` |
| Reporte HTML de Checkstyle | `mvnw.cmd checkstyle:checkstyle` | `target/reports/checkstyle.html` |

En IntelliJ también puedes hacer clic derecho sobre `src/test/java` → **Run 'All Tests'** (o **More Run/Debug → Run with Coverage**).

| Tipo de prueba | Archivo | Qué verifica |
|---|---|---|
| Unitarias del modelo | `model/MaterialTest`, `model/PrestamoTest` | Los 4 pilares, multas, fechas límite, validaciones |
| Unitarias de servicios (Mockito) | `service/*ServiceTest` | Reglas de negocio con repositorios simulados y reloj fijo |
| Integración de la API (MockMvc + H2) | `controller/BibliotecaApiIntegrationTest` | CRUD completo, préstamos, pruebas negativas y valores límite (400, 404, 405, 409, 415) |
| Interfaz web (MockMvc) | `controller/InterfazWebIntegrationTest` | `/` abre `index.html`, se sirven `app.js` y `styles.css`, y Swagger sigue respondiendo |

Resultados obtenidos al construir el proyecto (17/12/2026, con la interfaz gráfica):

| Métrica | Valor |
|---|---|
| Pruebas ejecutadas / aprobadas | 68 / 68 |
| Cobertura de líneas en `service` | 100 % (meta ≥ 70 %) |
| Cobertura de líneas total | 86 % |
| Alertas de Checkstyle | 1 en el primer reporte (línea de 121 caracteres en `DatosIniciales`) → 0 tras corregirla |

## 10. Postman

Importa `docs/Biblioteca_API.postman_collection.json` (**Import → File**). Tiene 46 peticiones en 6 carpetas: catálogo, CRUD de libros, revistas y socios, préstamos y pruebas negativas y de valores límite. Cada petición trae su prueba automática del código esperado. Para ejecutarlas todas: clic en la colección → **Run** → **Run Biblioteca API**. Arranca con la base recién creada para que los datos iniciales coincidan.

## 11. Git (sugerencia para el plan de calidad)

```powershell
git init -b main
git add .
git commit -m "feat: estructura inicial del proyecto biblioteca"
git checkout -b develop
git checkout -b feature/prestamos
```

Ramas: `main` (estable), `develop` (integración) y `feature/*` (una por funcionalidad). Mensajes de commit con prefijo: `feat:`, `fix:`, `test:`, `docs:`, `refactor:`.
