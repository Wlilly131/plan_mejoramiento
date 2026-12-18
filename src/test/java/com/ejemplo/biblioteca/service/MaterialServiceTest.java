package com.ejemplo.biblioteca.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.ejemplo.biblioteca.exception.RecursoNoEncontradoException;
import com.ejemplo.biblioteca.model.Libro;
import com.ejemplo.biblioteca.model.Material;
import com.ejemplo.biblioteca.model.Revista;
import com.ejemplo.biblioteca.repository.MaterialRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class MaterialServiceTest {

    @Mock
    private MaterialRepository materialRepository;

    @InjectMocks
    private MaterialService materialService;

    private final Libro libro = new Libro("María", 1867, "Jorge Isaacs", "978-0000000035");
    private final Revista revista = new Revista("Historia y Cultura", 2023, 12);

    @Test
    void listarDevuelveLibrosYRevistasJuntos() {
        when(materialRepository.findAll(any(Sort.class))).thenReturn(List.of(revista, libro));

        List<Material> catalogo = materialService.listar();

        assertThat(catalogo).extracting(Material::getTipo).containsExactly("REVISTA", "LIBRO");
    }

    @Test
    void disponiblesYBusquedaPorTitulo() {
        when(materialRepository.findByDisponibleTrueOrderByTituloAsc()).thenReturn(List.of(libro));
        when(materialRepository.findByTituloContainingIgnoreCaseOrderByTituloAsc("mar")).thenReturn(List.of(libro));

        assertThat(materialService.listarDisponibles()).containsExactly(libro);
        assertThat(materialService.buscarPorTitulo("  mar ")).containsExactly(libro);
    }

    @Test
    void buscarPorId() {
        when(materialRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(materialRepository.findById(2L)).thenReturn(Optional.empty());

        assertThat(materialService.buscarPorId(1L)).isSameAs(libro);
        assertThatThrownBy(() -> materialService.buscarPorId(2L))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}
