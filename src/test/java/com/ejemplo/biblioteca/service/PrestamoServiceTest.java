package com.ejemplo.biblioteca.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ejemplo.biblioteca.dto.PrestamoRequest;
import com.ejemplo.biblioteca.dto.PrestamoResponse;
import com.ejemplo.biblioteca.exception.OperacionNoPermitidaException;
import com.ejemplo.biblioteca.exception.RecursoNoEncontradoException;
import com.ejemplo.biblioteca.model.Libro;
import com.ejemplo.biblioteca.model.Material;
import com.ejemplo.biblioteca.model.Prestamo;
import com.ejemplo.biblioteca.model.Revista;
import com.ejemplo.biblioteca.model.Socio;
import com.ejemplo.biblioteca.repository.MaterialRepository;
import com.ejemplo.biblioteca.repository.PrestamoRepository;
import com.ejemplo.biblioteca.repository.SocioRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class PrestamoServiceTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 1);
    private static final ZoneId ZONA = ZoneId.of("America/Bogota");

    @Mock
    private PrestamoRepository prestamoRepository;

    @Mock
    private SocioRepository socioRepository;

    @Mock
    private MaterialRepository materialRepository;

    private PrestamoService prestamoService;
    private Socio socio;
    private Libro libro;
    private Revista revista;

    @BeforeEach
    void preparar() {
        // Reloj fijo: "hoy" siempre es 1 de diciembre de 2026, así las fechas son predecibles.
        Clock reloj = Clock.fixed(HOY.atStartOfDay(ZONA).toInstant(), ZONA);
        prestamoService = new PrestamoService(prestamoRepository, socioRepository, materialRepository, reloj);

        socio = new Socio("Ana Gómez", "1001001001", "ana.gomez@correo.com");
        libro = new Libro("La vorágine", 1924, "José Eustasio Rivera", "978-0000000028");
        revista = new Revista("Historia y Cultura", 2023, 12);
        ReflectionTestUtils.setField(socio, "id", 1L);
        ReflectionTestUtils.setField(libro, "id", 10L);
        ReflectionTestUtils.setField(revista, "id", 20L);
    }

    private void prepararBusquedas(Long materialId, Material material) {
        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));
        when(materialRepository.findById(materialId)).thenReturn(Optional.of(material));
    }

    @Test
    @DisplayName("Prestar un libro: fecha límite a 15 días y el libro queda no disponible")
    void prestarLibro() {
        prepararBusquedas(10L, libro);
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        PrestamoResponse respuesta = prestamoService.prestar(new PrestamoRequest(1L, 10L));

        assertThat(respuesta.fechaPrestamo()).isEqualTo(HOY);
        assertThat(respuesta.fechaLimite()).isEqualTo(HOY.plusDays(15));
        assertThat(respuesta.materialTipo()).isEqualTo("LIBRO");
        assertThat(respuesta.socioNombre()).isEqualTo("Ana Gómez");
        assertThat(respuesta.estado()).isEqualTo("ACTIVO");
        assertThat(libro.isDisponible()).isFalse();
    }

    @Test
    @DisplayName("Prestar una revista: fecha límite a 3 días (polimorfismo)")
    void prestarRevista() {
        prepararBusquedas(20L, revista);
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        PrestamoResponse respuesta = prestamoService.prestar(new PrestamoRequest(1L, 20L));

        assertThat(respuesta.fechaLimite()).isEqualTo(HOY.plusDays(3));
        assertThat(respuesta.materialTipo()).isEqualTo("REVISTA");
    }

    @Test
    @DisplayName("Prestar con socio o material inexistente: 404 y no se guarda")
    void prestarConDatosInexistentes() {
        when(socioRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> prestamoService.prestar(new PrestamoRequest(99L, 10L)))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("socio");

        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));
        when(materialRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> prestamoService.prestar(new PrestamoRequest(1L, 99L)))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("material");

        verify(prestamoRepository, never()).save(any());
    }

    @Test
    @DisplayName("No se presta un material que ya está prestado")
    void prestarMaterialNoDisponible() {
        libro.prestar();
        prepararBusquedas(10L, libro);

        assertThatThrownBy(() -> prestamoService.prestar(new PrestamoRequest(1L, 10L)))
                .isInstanceOf(OperacionNoPermitidaException.class)
                .hasMessageContaining("no está disponible");
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Un socio no puede tener más de 3 préstamos activos")
    void prestarSuperaElMaximo() {
        for (int i = 1; i <= PrestamoService.MAXIMO_PRESTAMOS_ACTIVOS; i++) {
            new Prestamo(socio, new Revista("Revista " + i, 2024, i), HOY);
        }
        prepararBusquedas(10L, libro);

        assertThatThrownBy(() -> prestamoService.prestar(new PrestamoRequest(1L, 10L)))
                .isInstanceOf(OperacionNoPermitidaException.class)
                .hasMessageContaining("3 préstamos activos");
        assertThat(libro.isDisponible()).isTrue();
    }

    @Test
    @DisplayName("Devolver con 5 días de retraso: multa de $5.000 para un libro")
    void devolverConRetraso() {
        Prestamo prestamo = new Prestamo(socio, libro, HOY.minusDays(20));   // límite: hace 5 días
        when(prestamoRepository.findById(7L)).thenReturn(Optional.of(prestamo));

        PrestamoResponse respuesta = prestamoService.devolver(7L);

        assertThat(respuesta.estado()).isEqualTo("DEVUELTO");
        assertThat(respuesta.fechaDevolucion()).isEqualTo(HOY);
        assertThat(respuesta.diasRetraso()).isEqualTo(5);
        assertThat(respuesta.multa()).isEqualTo(5_000);
        assertThat(libro.isDisponible()).isTrue();
    }

    @Test
    @DisplayName("Devolver dos veces o un préstamo inexistente")
    void devolverInvalido() {
        Prestamo prestamo = new Prestamo(socio, libro, HOY);
        prestamo.registrarDevolucion(HOY);
        when(prestamoRepository.findById(7L)).thenReturn(Optional.of(prestamo));
        when(prestamoRepository.findById(8L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> prestamoService.devolver(7L))
                .isInstanceOf(OperacionNoPermitidaException.class)
                .hasMessageContaining("ya fue devuelto");
        assertThatThrownBy(() -> prestamoService.devolver(8L))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    @DisplayName("Listar activos marca como VENCIDO lo que pasó la fecha límite")
    void listarActivosConVencidos() {
        Prestamo vencido = new Prestamo(socio, revista, HOY.minusDays(10));   // límite: hace 7 días
        when(prestamoRepository.findByFechaDevolucionIsNullOrderByFechaLimiteAsc()).thenReturn(List.of(vencido));

        List<PrestamoResponse> activos = prestamoService.listar(true);

        assertThat(activos).singleElement().satisfies(p -> {
            assertThat(p.estado()).isEqualTo("VENCIDO");
            assertThat(p.diasRetraso()).isEqualTo(7);
        });
    }

    @Test
    @DisplayName("Listar todos, obtener uno y listar por socio")
    void consultas() {
        Prestamo prestamo = new Prestamo(socio, libro, HOY);
        when(prestamoRepository.findAll(any(Sort.class))).thenReturn(List.of(prestamo));
        when(prestamoRepository.findById(1L)).thenReturn(Optional.of(prestamo));
        when(socioRepository.existsById(1L)).thenReturn(true);
        when(socioRepository.existsById(2L)).thenReturn(false);
        when(prestamoRepository.findBySocioIdOrderByFechaPrestamoDesc(1L)).thenReturn(List.of(prestamo));

        assertThat(prestamoService.listar(false)).hasSize(1);
        assertThat(prestamoService.obtener(1L).materialTitulo()).isEqualTo("La vorágine");
        assertThat(prestamoService.listarPorSocio(1L)).hasSize(1);
        assertThatThrownBy(() -> prestamoService.listarPorSocio(2L))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}
