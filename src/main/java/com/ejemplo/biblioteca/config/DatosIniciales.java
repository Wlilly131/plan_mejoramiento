package com.ejemplo.biblioteca.config;

import com.ejemplo.biblioteca.model.Libro;
import com.ejemplo.biblioteca.model.Revista;
import com.ejemplo.biblioteca.model.Socio;
import com.ejemplo.biblioteca.repository.MaterialRepository;
import com.ejemplo.biblioteca.repository.SocioRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga datos de ejemplo al arrancar, solo si las tablas están vacías.
 * No se ejecuta con el perfil "test" para que las pruebas partan de una base limpia.
 */
@Component
@Profile("!test")
public class DatosIniciales implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DatosIniciales.class);

    private final MaterialRepository materialRepository;
    private final SocioRepository socioRepository;

    public DatosIniciales(MaterialRepository materialRepository, SocioRepository socioRepository) {
        this.materialRepository = materialRepository;
        this.socioRepository = socioRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (materialRepository.count() == 0) {
            materialRepository.saveAll(List.of(
                    new Libro("Cien años de soledad", 1967, "Gabriel García Márquez", "978-0000000011"),
                    new Libro("La vorágine", 1924, "José Eustasio Rivera", "978-0000000028"),
                    new Libro("María", 1867, "Jorge Isaacs", "978-0000000035"),
                    new Libro("Clean Code", 2008, "Robert C. Martin", "978-0000000042"),
                    new Revista("Tecnología al Día", 2025, 45),
                    new Revista("Historia y Cultura", 2023, 12)));
            LOG.info("Datos iniciales: 4 libros y 2 revistas cargados");
        }
        if (socioRepository.count() == 0) {
            socioRepository.saveAll(List.of(
                    new Socio("Ana Gómez", "1001001001", "ana.gomez@correo.com"),
                    new Socio("Carlos Pérez", "1002002002", "carlos.perez@correo.com"),
                    new Socio("Luisa Martínez", "1003003003", "luisa.martinez@correo.com")));
            LOG.info("Datos iniciales: 3 socios cargados");
        }
    }
}
