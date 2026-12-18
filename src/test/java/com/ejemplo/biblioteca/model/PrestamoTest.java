package com.ejemplo.biblioteca.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PrestamoTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 1);

    private Socio socio;
    private Libro libro;
    private Revista revista;

    @BeforeEach
    void preparar() {
        socio = new Socio("Ana Gómez", "1001001001", "Ana.Gomez@Correo.com");
        libro = new Libro("La vorágine", 1924, "José Eustasio Rivera", "978-0000000028");
        revista = new Revista("Historia y Cultura", 2023, 12);
    }

    @Test
    @DisplayName("La fecha límite depende del tipo de material (polimorfismo)")
    void fechaLimiteSegunElTipo() {
        assertThat(new Prestamo(socio, libro, HOY).getFechaLimite()).isEqualTo(HOY.plusDays(15));
        assertThat(new Prestamo(socio, revista, HOY).getFechaLimite()).isEqualTo(HOY.plusDays(3));
    }

    @Test
    @DisplayName("Al prestar, el material queda no disponible y el socio registra el préstamo")
    void prestarActualizaMaterialYSocio() {
        Prestamo prestamo = new Prestamo(socio, libro, HOY);

        assertThat(libro.isDisponible()).isFalse();
        assertThat(prestamo.estaActivo()).isTrue();
        assertThat(prestamo.getSocio()).isSameAs(socio);
        assertThat(prestamo.getMaterial()).isSameAs(libro);
        assertThat(prestamo.getFechaPrestamo()).isEqualTo(HOY);
        assertThat(socio.getPrestamos()).containsExactly(prestamo);
        assertThat(socio.contarPrestamosActivos()).isEqualTo(1);
    }

    @Test
    @DisplayName("Devolución a tiempo: sin multa y el material vuelve a estar disponible")
    void devolucionATiempo() {
        Prestamo prestamo = new Prestamo(socio, libro, HOY);

        prestamo.registrarDevolucion(HOY.plusDays(10));

        assertThat(prestamo.getMulta()).isZero();
        assertThat(prestamo.estaActivo()).isFalse();
        assertThat(prestamo.getFechaDevolucion()).isEqualTo(HOY.plusDays(10));
        assertThat(libro.isDisponible()).isTrue();
        assertThat(socio.contarPrestamosActivos()).isZero();
    }

    @Test
    @DisplayName("Devolución con retraso: la multa usa la tarifa diaria del material real")
    void devolucionConRetraso() {
        Prestamo prestamoRevista = new Prestamo(socio, revista, HOY);
        Prestamo prestamoLibro = new Prestamo(socio, libro, HOY);

        prestamoRevista.registrarDevolucion(HOY.plusDays(3 + 4));   // 4 días tarde x $500
        prestamoLibro.registrarDevolucion(HOY.plusDays(15 + 2));    // 2 días tarde x $1.000

        assertThat(prestamoRevista.getMulta()).isEqualTo(2_000);
        assertThat(prestamoLibro.getMulta()).isEqualTo(2_000);
    }

    @Test
    @DisplayName("No se puede devolver dos veces ni con una fecha anterior al préstamo")
    void reglasDeDevolucion() {
        Prestamo prestamo = new Prestamo(socio, libro, HOY);

        assertThatThrownBy(() -> prestamo.registrarDevolucion(HOY.minusDays(1)))
                .isInstanceOf(IllegalArgumentException.class);

        prestamo.registrarDevolucion(HOY);
        assertThatThrownBy(() -> prestamo.registrarDevolucion(HOY))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ya fue devuelto");
    }

    @Test
    @DisplayName("Vencimiento y días de retraso")
    void vencimiento() {
        Prestamo prestamo = new Prestamo(socio, revista, HOY);   // límite: HOY + 3

        assertThat(prestamo.estaVencido(HOY.plusDays(3))).isFalse();
        assertThat(prestamo.estaVencido(HOY.plusDays(4))).isTrue();
        assertThat(prestamo.diasRetraso(HOY.plusDays(1))).isZero();
        assertThat(prestamo.diasRetraso(HOY.plusDays(5))).isEqualTo(2);
    }

    @Test
    @DisplayName("Socio, material y fecha son obligatorios")
    void datosObligatorios() {
        assertThatThrownBy(() -> new Prestamo(null, libro, HOY)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Prestamo(socio, null, HOY)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Prestamo(socio, libro, null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Socio: encapsula su lista de préstamos y normaliza el correo")
    void encapsulamientoDelSocio() {
        new Prestamo(socio, libro, HOY);

        assertThatThrownBy(() -> socio.getPrestamos().clear())
                .isInstanceOf(UnsupportedOperationException.class);
        assertThat(socio.getCorreo()).isEqualTo("ana.gomez@correo.com");
        assertThatThrownBy(() -> socio.setNombre(" ")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> socio.setDocumento(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> socio.setCorreo("")).isInstanceOf(IllegalArgumentException.class);
    }
}
