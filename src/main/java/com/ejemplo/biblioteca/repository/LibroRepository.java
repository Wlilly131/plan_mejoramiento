package com.ejemplo.biblioteca.repository;

import com.ejemplo.biblioteca.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {

    boolean existsByIsbn(String isbn);

    /** Para actualizar: ¿otro libro (distinto de este id) ya usa ese ISBN? */
    boolean existsByIsbnAndIdNot(String isbn, Long id);
}
