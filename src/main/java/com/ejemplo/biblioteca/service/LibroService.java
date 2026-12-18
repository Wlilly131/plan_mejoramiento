package com.ejemplo.biblioteca.service;

import com.ejemplo.biblioteca.dto.LibroRequest;
import com.ejemplo.biblioteca.exception.OperacionNoPermitidaException;
import com.ejemplo.biblioteca.exception.RecursoDuplicadoException;
import com.ejemplo.biblioteca.exception.RecursoNoEncontradoException;
import com.ejemplo.biblioteca.model.Libro;
import com.ejemplo.biblioteca.repository.LibroRepository;
import com.ejemplo.biblioteca.repository.PrestamoRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de negocio de los libros. No conoce HTTP: informa los problemas con excepciones
 * del dominio y el manejador global las traduce a códigos de estado.
 */
@Service
@Transactional
public class LibroService {

    private final LibroRepository libroRepository;
    private final PrestamoRepository prestamoRepository;

    // Inyección de dependencias por constructor: Spring entrega los repositorios.
    public LibroService(LibroRepository libroRepository, PrestamoRepository prestamoRepository) {
        this.libroRepository = libroRepository;
        this.prestamoRepository = prestamoRepository;
    }

    @Transactional(readOnly = true)
    public List<Libro> listar() {
        return libroRepository.findAll(Sort.by("titulo"));
    }

    @Transactional(readOnly = true)
    public Libro buscarPorId(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un libro con id " + id));
    }

    /** Regla: el ISBN no se puede repetir. */
    public Libro crear(LibroRequest request) {
        String isbn = request.getIsbn().trim();
        if (libroRepository.existsByIsbn(isbn)) {
            throw new RecursoDuplicadoException("Ya existe un libro con ISBN " + isbn);
        }
        Libro libro = new Libro(request.getTitulo(), request.getAnioPublicacion(), request.getAutor(), isbn);
        return libroRepository.save(libro);
    }

    public Libro actualizar(Long id, LibroRequest request) {
        Libro libro = buscarPorId(id);
        String isbn = request.getIsbn().trim();
        if (libroRepository.existsByIsbnAndIdNot(isbn, id)) {
            throw new RecursoDuplicadoException("Ya existe otro libro con ISBN " + isbn);
        }
        libro.setTitulo(request.getTitulo());
        libro.setAutor(request.getAutor());
        libro.setIsbn(isbn);
        libro.setAnioPublicacion(request.getAnioPublicacion());
        return libroRepository.save(libro);
    }

    /** Regla: no se elimina un libro con préstamos registrados (se perdería el historial). */
    public void eliminar(Long id) {
        Libro libro = buscarPorId(id);
        if (prestamoRepository.existsByMaterialId(id)) {
            throw new OperacionNoPermitidaException(
                    "No se puede eliminar el libro " + id + " porque tiene préstamos registrados");
        }
        libroRepository.delete(libro);
    }
}
