package com.ejemplo.biblioteca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la API de la biblioteca.
 * {@code @SpringBootApplication} activa la configuración automática y el escaneo
 * de componentes desde este paquete hacia abajo (controller, service, repository...).
 */
@SpringBootApplication
public class BibliotecaApplication {

    public static void main(String[] args) {

        SpringApplication.run(BibliotecaApplication.class, args);
    }
}
