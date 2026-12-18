package com.ejemplo.biblioteca.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Beans generales de la aplicación. */
@Configuration
public class ConfiguracionGeneral {

    /** Reloj del sistema. Se declara como bean para poder reemplazarlo por uno fijo en las pruebas. */
    @Bean
    public Clock reloj() {
        return Clock.systemDefaultZone();
    }

    /** Datos que muestra Swagger UI en http://localhost:8080/swagger-ui.html */
    @Bean
    public OpenAPI documentacionApi() {
        return new OpenAPI().info(new Info()
                .title("API Sistema de Gestión de Biblioteca")
                .version("1.0.0")
                .description("Plan de Mejoramiento 5T: POO con Java y Spring Boot. "
                        + "CRUD de libros, revistas y socios, y gestión de préstamos con multas."));
    }
}
