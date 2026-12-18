package com.ejemplo.biblioteca.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ejemplo.biblioteca.dto.RevistaRequest;
import com.ejemplo.biblioteca.exception.OperacionNoPermitidaException;
import com.ejemplo.biblioteca.exception.RecursoNoEncontradoException;
import com.ejemplo.biblioteca.model.Revista;
import com.ejemplo.biblioteca.repository.PrestamoRepository;
import com.ejemplo.biblioteca.repository.RevistaRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class RevistaServiceTest {

    @Mock
    private RevistaRepository revistaRepository;

    @Mock
    private PrestamoRepository prestamoRepository;

    @InjectMocks
    private RevistaService revistaService;

    @Test
    void listarYCrear() {
        Revista revista = new Revista("Tecnología al Día", 2025, 45);
        when(revistaRepository.findAll(any(Sort.class))).thenReturn(List.of(revista));
        when(revistaRepository.save(any(Revista.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(revistaService.listar()).containsExactly(revista);
        Revista creada = revistaService.crear(new RevistaRequest("Historia y Cultura", 2023, 12));
        assertThat(creada.getNumeroEdicion()).isEqualTo(12);
        assertThat(creada.diasMaximoPrestamo()).isEqualTo(3);
    }

    @Test
    void actualizar() {
        Revista revista = new Revista("Vieja", 2020, 1);
        when(revistaRepository.findById(5L)).thenReturn(Optional.of(revista));
        when(revistaRepository.save(revista)).thenReturn(revista);

        Revista actualizada = revistaService.actualizar(5L, new RevistaRequest("Nueva", 2024, 7));

        assertThat(actualizada.getTitulo()).isEqualTo("Nueva");
        assertThat(actualizada.getAnioPublicacion()).isEqualTo(2024);
        assertThat(actualizada.getNumeroEdicion()).isEqualTo(7);
    }

    @Test
    void buscarInexistente() {
        when(revistaRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> revistaService.buscarPorId(9L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("No existe una revista con id 9");
    }

    @Test
    void eliminarConYSinPrestamos() {
        Revista revista = new Revista("Tecnología al Día", 2025, 45);
        when(revistaRepository.findById(5L)).thenReturn(Optional.of(revista));
        when(prestamoRepository.existsByMaterialId(5L)).thenReturn(true, false);

        assertThatThrownBy(() -> revistaService.eliminar(5L)).isInstanceOf(OperacionNoPermitidaException.class);
        verify(revistaRepository, never()).delete(any());

        revistaService.eliminar(5L);
        verify(revistaRepository).delete(revista);
    }
}
