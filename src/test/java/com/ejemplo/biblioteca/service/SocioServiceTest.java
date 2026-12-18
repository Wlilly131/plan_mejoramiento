package com.ejemplo.biblioteca.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ejemplo.biblioteca.dto.SocioRequest;
import com.ejemplo.biblioteca.exception.OperacionNoPermitidaException;
import com.ejemplo.biblioteca.exception.RecursoDuplicadoException;
import com.ejemplo.biblioteca.exception.RecursoNoEncontradoException;
import com.ejemplo.biblioteca.model.Socio;
import com.ejemplo.biblioteca.repository.PrestamoRepository;
import com.ejemplo.biblioteca.repository.SocioRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class SocioServiceTest {

    @Mock
    private SocioRepository socioRepository;

    @Mock
    private PrestamoRepository prestamoRepository;

    @InjectMocks
    private SocioService socioService;

    private final SocioRequest request = new SocioRequest("Ana Gómez", "1001001001", "ana.gomez@correo.com");

    @Test
    void listar() {
        Socio socio = new Socio("Ana Gómez", "1001001001", "ana.gomez@correo.com");
        when(socioRepository.findAll(any(Sort.class))).thenReturn(List.of(socio));

        assertThat(socioService.listar()).containsExactly(socio);
    }

    @Test
    void crearSocioValido() {
        when(socioRepository.existsByDocumento("1001001001")).thenReturn(false);
        when(socioRepository.save(any(Socio.class))).thenAnswer(inv -> inv.getArgument(0));

        Socio creado = socioService.crear(request);

        assertThat(creado.getNombre()).isEqualTo("Ana Gómez");
        assertThat(creado.getDocumento()).isEqualTo("1001001001");
    }

    @Test
    void crearConDocumentoDuplicado() {
        when(socioRepository.existsByDocumento("1001001001")).thenReturn(true);

        assertThatThrownBy(() -> socioService.crear(request)).isInstanceOf(RecursoDuplicadoException.class);
        verify(socioRepository, never()).save(any());
    }

    @Test
    void actualizarYDocumentoDeOtroSocio() {
        Socio socio = new Socio("Nombre viejo", "999999", "viejo@correo.com");
        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));
        when(socioRepository.existsByDocumentoAndIdNot("1001001001", 1L)).thenReturn(false, true);
        when(socioRepository.save(socio)).thenReturn(socio);

        Socio actualizado = socioService.actualizar(1L, request);
        assertThat(actualizado.getNombre()).isEqualTo("Ana Gómez");
        assertThat(actualizado.getCorreo()).isEqualTo("ana.gomez@correo.com");

        assertThatThrownBy(() -> socioService.actualizar(1L, request)).isInstanceOf(RecursoDuplicadoException.class);
    }

    @Test
    void buscarInexistente() {
        when(socioRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> socioService.buscarPorId(7L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("No existe un socio con id 7");
    }

    @Test
    void eliminarConYSinPrestamos() {
        Socio socio = new Socio("Ana Gómez", "1001001001", "ana.gomez@correo.com");
        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));
        when(prestamoRepository.existsBySocioId(1L)).thenReturn(true, false);

        assertThatThrownBy(() -> socioService.eliminar(1L)).isInstanceOf(OperacionNoPermitidaException.class);
        verify(socioRepository, never()).delete(any());

        socioService.eliminar(1L);
        verify(socioRepository).delete(socio);
    }
}
