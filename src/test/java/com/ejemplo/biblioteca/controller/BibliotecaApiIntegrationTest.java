package com.ejemplo.biblioteca.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.Year;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/**
 * Pruebas de integración de la API completa (controlador → servicio → repositorio → H2).
 * Cada prueba corre en una transacción que se revierte al final: la base queda limpia.
 * Los ids se leen de las respuestas, nunca se suponen.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BibliotecaApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // ---------- Utilidades ----------

    private static String libroJson(String titulo, String isbn, int anio) {
        return """
                {"titulo":"%s","autor":"Gabriel García Márquez","isbn":"%s","anioPublicacion":%d}
                """.formatted(titulo, isbn, anio);
    }

    private ResultActions enviar(String metodo, String ruta, String json) throws Exception {
        var peticion = switch (metodo) {
            case "POST" -> post(ruta);
            case "PUT" -> put(ruta);
            default -> throw new IllegalArgumentException(metodo);
        };
        return mockMvc.perform(peticion.contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private long crear(String ruta, String json) throws Exception {
        String cuerpo = enviar("POST", ruta, json)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(cuerpo, "$.id")).longValue();
    }

    private long crearSocio(String documento) throws Exception {
        return crear("/socios", """
                {"nombre":"Ana Gómez","documento":"%s","correo":"ana@correo.com"}
                """.formatted(documento));
    }

    // ---------- Casos funcionales ----------

    @Nested
    @DisplayName("Casos funcionales del CRUD")
    class Funcionales {

        @Test
        @DisplayName("CP-01 a CP-06: ciclo CRUD completo de un libro")
        void cicloCrudDeLibro() throws Exception {
            long id = crear("/libros", libroJson("Cien años de soledad", "978-0000000011", 1967));

            mockMvc.perform(get("/libros/" + id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.titulo").value("Cien años de soledad"))
                    .andExpect(jsonPath("$.tipo").value("LIBRO"))
                    .andExpect(jsonPath("$.diasMaximoPrestamo").value(15))
                    .andExpect(jsonPath("$.disponible").value(true));

            mockMvc.perform(get("/libros")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));

            enviar("PUT", "/libros/" + id, libroJson("Cien años de soledad (edición especial)", "978-0000000011", 2007))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.titulo").value("Cien años de soledad (edición especial)"))
                    .andExpect(jsonPath("$.anioPublicacion").value(2007));

            mockMvc.perform(delete("/libros/" + id)).andExpect(status().isNoContent());
            mockMvc.perform(get("/libros/" + id)).andExpect(status().isNotFound());
            mockMvc.perform(delete("/libros/" + id)).andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CP-08: el id lo asigna el servidor aunque el cliente lo envíe")
        void elClienteNoDecideElId() throws Exception {
            String json = """
                    {"id":500,"titulo":"María","autor":"Jorge Isaacs","isbn":"978-0000000035","anioPublicacion":1867}
                    """;
            long id = crear("/libros", json);
            org.assertj.core.api.Assertions.assertThat(id).isNotEqualTo(500L);
        }

        @Test
        @DisplayName("CRUD de revistas y de socios")
        void crudRevistasYSocios() throws Exception {
            long revista = crear("/revistas", """
                    {"titulo":"Tecnología al Día","anioPublicacion":2025,"numeroEdicion":45}
                    """);
            enviar("PUT", "/revistas/" + revista, """
                    {"titulo":"Tecnología al Día","anioPublicacion":2025,"numeroEdicion":46}
                    """).andExpect(status().isOk()).andExpect(jsonPath("$.numeroEdicion").value(46));
            mockMvc.perform(get("/revistas")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
            mockMvc.perform(get("/revistas/" + revista)).andExpect(jsonPath("$.diasMaximoPrestamo").value(3));
            mockMvc.perform(delete("/revistas/" + revista)).andExpect(status().isNoContent());

            long socio = crearSocio("1001001001");
            enviar("PUT", "/socios/" + socio, """
                    {"nombre":"Ana María Gómez","documento":"1001001001","correo":"ANA@CORREO.COM"}
                    """).andExpect(status().isOk()).andExpect(jsonPath("$.correo").value("ana@correo.com"));
            mockMvc.perform(get("/socios/" + socio)).andExpect(jsonPath("$.nombre").value("Ana María Gómez"));
            mockMvc.perform(get("/socios")).andExpect(jsonPath("$", hasSize(1)));
            mockMvc.perform(delete("/socios/" + socio)).andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("Catálogo polimórfico: cada material muestra su tipo y sus propias reglas")
        void catalogoPolimorfico() throws Exception {
            crear("/libros", libroJson("Cien años de soledad", "978-0000000011", 1967));
            crear("/revistas", """
                    {"titulo":"Historia y Cultura","anioPublicacion":2023,"numeroEdicion":12}
                    """);

            mockMvc.perform(get("/materiales"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[?(@.tipo == 'LIBRO')].diasMaximoPrestamo", hasItem(15)))
                    .andExpect(jsonPath("$[?(@.tipo == 'REVISTA')].diasMaximoPrestamo", hasItem(3)))
                    .andExpect(jsonPath("$[?(@.tipo == 'LIBRO')].autor", hasItem("Gabriel García Márquez")))
                    .andExpect(jsonPath("$[?(@.tipo == 'REVISTA')].numeroEdicion", hasItem(12)));

            mockMvc.perform(get("/materiales/buscar").param("titulo", "SOLEDAD"))
                    .andExpect(jsonPath("$", hasSize(1)));
        }

        @Test
        @DisplayName("Flujo de préstamo: prestar, no prestar dos veces, devolver y consultar historial")
        void flujoDePrestamo() throws Exception {
            long socio = crearSocio("1002002002");
            long libro = crear("/libros", libroJson("La vorágine", "978-0000000028", 1924));
            String solicitud = """
                    {"socioId":%d,"materialId":%d}
                    """.formatted(socio, libro);

            String cuerpo = enviar("POST", "/prestamos", solicitud)
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.estado").value("ACTIVO"))
                    .andExpect(jsonPath("$.materialTipo").value("LIBRO"))
                    .andReturn().getResponse().getContentAsString();
            long prestamo = ((Number) JsonPath.read(cuerpo, "$.id")).longValue();

            enviar("POST", "/prestamos", solicitud)
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.mensaje").value(org.hamcrest.Matchers.containsString("no está disponible")));

            mockMvc.perform(get("/materiales/disponibles"))
                    .andExpect(jsonPath("$[*].id", not(hasItem((int) libro))));
            mockMvc.perform(get("/prestamos").param("activos", "true")).andExpect(jsonPath("$", hasSize(1)));

            mockMvc.perform(put("/prestamos/" + prestamo + "/devolucion"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.estado").value("DEVUELTO"))
                    .andExpect(jsonPath("$.multa").value(0));

            mockMvc.perform(put("/prestamos/" + prestamo + "/devolucion")).andExpect(status().isConflict());
            mockMvc.perform(get("/prestamos/" + prestamo)).andExpect(jsonPath("$.estado").value("DEVUELTO"));
            mockMvc.perform(get("/prestamos")).andExpect(jsonPath("$", hasSize(1)));
            mockMvc.perform(get("/socios/" + socio + "/prestamos")).andExpect(jsonPath("$", hasSize(1)));

            // No se eliminan registros con historial de préstamos.
            mockMvc.perform(delete("/socios/" + socio)).andExpect(status().isConflict());
            mockMvc.perform(delete("/libros/" + libro)).andExpect(status().isConflict());
        }

        @Test
        @DisplayName("La documentación Swagger (OpenAPI) está disponible")
        void documentacionSwagger() throws Exception {
            mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.info.title").value("API Sistema de Gestión de Biblioteca"));
        }
    }

    // ---------- Pruebas negativas y de valores límite ----------

    @Nested
    @DisplayName("Pruebas negativas y de valores límite")
    class Negativas {

        @Test
        @DisplayName("CP-N01/N02: título vacío o ausente → 400 con el detalle del campo")
        void tituloVacioOAusente() throws Exception {
            enviar("POST", "/libros", libroJson("", "978-0000000011", 1967))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.estado").value(400))
                    .andExpect(jsonPath("$.errores.titulo").exists());
            enviar("POST", "/libros", """
                    {"autor":"Jorge Isaacs","isbn":"978-0000000035","anioPublicacion":1867}
                    """).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errores.titulo").exists());
        }

        @Test
        @DisplayName("CP-N03 a N06: valores límite del título (3 y 100 caracteres)")
        void limitesDelTitulo() throws Exception {
            enviar("POST", "/libros", libroJson("ab", "978-0000000101", 2000)).andExpect(status().isBadRequest());
            enviar("POST", "/libros", libroJson("abc", "978-0000000102", 2000)).andExpect(status().isCreated());
            enviar("POST", "/libros", libroJson("x".repeat(100), "978-0000000103", 2000))
                    .andExpect(status().isCreated());
            enviar("POST", "/libros", libroJson("x".repeat(101), "978-0000000104", 2000))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CP-N07: valores límite del año (1450 y el año actual)")
        void limitesDelAnio() throws Exception {
            int actual = Year.now().getValue();
            enviar("POST", "/libros", libroJson("Incunable", "978-0000000201", 1449)).andExpect(status().isBadRequest());
            enviar("POST", "/libros", libroJson("Incunable", "978-0000000202", 1450)).andExpect(status().isCreated());
            enviar("POST", "/libros", libroJson("Novedad", "978-0000000203", actual)).andExpect(status().isCreated());
            enviar("POST", "/libros", libroJson("Del futuro", "978-0000000204", actual + 1))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.mensaje").value("El año de publicación no puede ser futuro"));
        }

        @Test
        @DisplayName("CP-N08: ISBN repetido → 409")
        void isbnDuplicado() throws Exception {
            crear("/libros", libroJson("Cien años de soledad", "978-0000000011", 1967));
            enviar("POST", "/libros", libroJson("Otro título", "978-0000000011", 1990))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.estado").value(409));
        }

        @Test
        @DisplayName("CP-N09/N10: id inexistente → 404 con mensaje claro")
        void idInexistente() throws Exception {
            mockMvc.perform(get("/libros/9999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.mensaje").value("No existe un libro con id 9999"))
                    .andExpect(jsonPath("$.ruta").value("/libros/9999"));
            enviar("PUT", "/libros/9999", libroJson("Cualquiera", "978-0000000011", 1967))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CP-N13: texto donde va un número → 400 (no 500)")
        void idConTexto() throws Exception {
            mockMvc.perform(get("/libros/abc"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.mensaje").value("El valor 'abc' no es válido para el parámetro 'id'"));
        }

        @Test
        @DisplayName("JSON mal formado → 400; sin Content-Type JSON → 415; método no permitido → 405")
        void erroresDeLaPeticion() throws Exception {
            enviar("POST", "/libros", "{\"titulo\": \"Sin cerrar\"").andExpect(status().isBadRequest());
            mockMvc.perform(post("/libros").contentType(MediaType.TEXT_PLAIN).content("hola"))
                    .andExpect(status().isUnsupportedMediaType());
            mockMvc.perform(patch("/libros/1")).andExpect(status().isMethodNotAllowed());
        }

        @Test
        @DisplayName("Ruta o parámetro inexistente → 404 / 400")
        void rutaYParametro() throws Exception {
            mockMvc.perform(get("/no-existe")).andExpect(status().isNotFound());
            mockMvc.perform(get("/materiales/buscar")).andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Socio: documento repetido → 409; correo inválido → 400")
        void validacionesDeSocio() throws Exception {
            crearSocio("1003003003");
            enviar("POST", "/socios", """
                    {"nombre":"Otra persona","documento":"1003003003","correo":"otra@correo.com"}
                    """).andExpect(status().isConflict());
            enviar("POST", "/socios", """
                    {"nombre":"Otra persona","documento":"1004004004","correo":"sin-arroba"}
                    """).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errores.correo").exists());
        }

        @Test
        @DisplayName("Préstamo con datos faltantes → 400; con socio inexistente → 404")
        void prestamosInvalidos() throws Exception {
            enviar("POST", "/prestamos", "{}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errores.socioId").exists())
                    .andExpect(jsonPath("$.errores.materialId").exists());
            enviar("POST", "/prestamos", "{\"socioId\":9999,\"materialId\":1}").andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Un socio no puede tener más de 3 préstamos activos → 409")
        void maximoDePrestamos() throws Exception {
            long socio = crearSocio("1005005005");
            for (int i = 1; i <= 4; i++) {
                long revista = crear("/revistas", """
                        {"titulo":"Revista %d","anioPublicacion":2024,"numeroEdicion":%d}
                        """.formatted(i, i));
                var resultado = enviar("POST", "/prestamos", """
                        {"socioId":%d,"materialId":%d}
                        """.formatted(socio, revista));
                resultado.andExpect(i <= 3 ? status().isCreated() : status().isConflict());
            }
        }
    }
}
