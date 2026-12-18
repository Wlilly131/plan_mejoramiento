package com.ejemplo.biblioteca.repository;

import com.ejemplo.biblioteca.model.Material;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio polimórfico: devuelve libros y revistas juntos, cada uno con su tipo real.
 * Spring Data JPA genera la implementación a partir de la interfaz y del nombre de cada método.
 */
@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {

    List<Material> findByDisponibleTrueOrderByTituloAsc();

    List<Material> findByTituloContainingIgnoreCaseOrderByTituloAsc(String texto);
}
