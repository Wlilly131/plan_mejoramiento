package com.ejemplo.biblioteca.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ejemplo.biblioteca.dto.LibroRequest;
import com.ejemplo.biblioteca.exception.OperacionNoPermitidaException;
import com.ejemplo.biblioteca.exception.RecursoDuplicadoException;
import com.ejemplo.biblioteca.exception.RecursoNoEncontradoException;
import com.ejemplo.biblioteca.model.Libro;
import com.ejemplo.biblioteca.repository.LibroRepository;
import com.ejemplo.biblioteca.repository.PrestamoRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

/**
 * Pruebas unitarias del servicio con Mockito: los repositorios son objetos falsos (mocks),
 * así se prueba la regla de negocio sin base de datos. Esto es posible gracias a la
 * inyección de dependencias por constructor.
 */
@ExtendWith(MockitoExtension.class)
class LibroServiceTest {

    @Mock
    private LibroRepository libroRepository;

    @Mock
    private PrestamoRepository prestamoRepository;

    @InjectMocks
    private LibroService libroService;

    private final LibroRequest request =
            new LibroRequest("Cien años de soledad", "Gabriel García Márquez", " 978-0000000011 ", 1967);

    @Test
    @DisplayName("listar devuelve los libros ordenados del repositorio")
    void listar() {
        Libro libro = new Libro("María", 1867, "Jorge Isaacs", "978-0000000035");
        when(libroRepository.findAll(any(Sort.class))).thenReturn(List.of(libro));

        assertThat(libroService.listar()).containsExactly(libro);
    }

    @Test
    @DisplayName("crear guarda el libro con el ISBN sin espacios")
    void crearLibroValido() {
        when(libroRepository.existsByIsbn("978-0000000011")).thenReturn(false);
        when(libroRepository.save(any(Libro.class))).thenAnswer(inv -> inv.getArgument(0));

        Libro creado = libroService.crear(request);

        assertThat(creado.getTitulo()).isEqualTo("Cien años de soledad");
        assertThat(creado.getIsbn()).isEqualTo("978-0000000011");
        assertThat(creado.isDisponible()).isTrue();
        verify(libroRepository).save(any(Libro.class));
    }

    @Test
    @DisplayName("crear con ISBN repetido lanza RecursoDuplicadoException y no guarda")
    void crearConIsbnDuplicado() {
        when(libroRepository.existsByIsbn("978-0000000011")).thenReturn(true);

        assertThatThrownBy(() -> libroService.crear(request))
                .isInstanceOf(RecursoDuplicadoException.class)
                .hasMessageContaining("978-0000000011");
        verify(libroRepository, never()).save(any());
    }

    @Test
    @DisplayName("buscarPorId de un id inexistente lanza RecursoNoEncontradoException")
    void buscarInexistente() {
        when(libroRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> libroService.buscarPorId(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("No existe un libro con id 99");
    }

    @Test
    @DisplayName("actualizar cambia los datos del libro existente")
    void actualizar() {
        Libro existente = new Libro("Titulo viejo", 2000, "Autor viejo", "978-0000000099");
        when(libroRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(libroRepository.existsByIsbnAndIdNot("978-0000000011", 1L)).thenReturn(false);
        when(libroRepository.save(existente)).thenReturn(existente);

        Libro actualizado = libroService.actualizar(1L, request);

        assertThat(actualizado.getTitulo()).isEqualTo("Cien años de soledad");
        assertThat(actualizado.getAutor()).isEqualTo("Gabriel García Márquez");
        assertThat(actualizado.getAnioPublicacion()).isEqualTo(1967);
        assertThat(actualizado.getIsbn()).isEqualTo("978-0000000011");
    }

    @Test
    @DisplayName("actualizar con el ISBN de otro libro lanza RecursoDuplicadoException")
    void actualizarConIsbnDeOtroLibro() {
        Libro existente = new Libro("Titulo", 2000, "Autor", "978-0000000099");
        when(libroRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(libroRepository.existsByIsbnAndIdNot("978-0000000011", 1L)).thenReturn(true);

        assertThatThrownBy(() -> libroService.actualizar(1L, request))
                .isInstanceOf(RecursoDuplicadoException.class);
        assertThat(existente.getIsbn()).isEqualTo("978-0000000099");
    }

    @Test
    @DisplayName("eliminar borra el libro cuando no tiene préstamos")
    void eliminarSinPrestamos() {
        Libro libro = new Libro("María", 1867, "Jorge Isaacs", "978-0000000035");
        when(libroRepository.findById(3L)).thenReturn(Optional.of(libro));
        when(prestamoRepository.existsByMaterialId(3L)).thenReturn(false);

        libroService.eliminar(3L);

        verify(libroRepository).delete(libro);
    }

    @Test
    @DisplayName("eliminar un libro con préstamos lanza OperacionNoPermitidaException")
    void eliminarConPrestamos() {
        Libro libro = new Libro("María", 1867, "Jorge Isaacs", "978-0000000035");
        when(libroRepository.findById(3L)).thenReturn(Optional.of(libro));
        when(prestamoRepository.existsByMaterialId(3L)).thenReturn(true);

        assertThatThrownBy(() -> libroService.eliminar(3L))
                .isInstanceOf(OperacionNoPermitidaException.class);
        verify(libroRepository, never()).delete(any());
    }
}
