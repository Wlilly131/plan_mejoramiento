package com.ejemplo.biblioteca.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pruebas de los 4 pilares de la POO sobre la jerarquía Material → Libro, Revista. */
class MaterialTest {

    private final Libro libro = new Libro("Cien años de soledad", 1967, "Gabriel García Márquez", "978-0000000011");
    private final Revista revista = new Revista("Tecnología al Día", 2025, 45);

    @Test
    @DisplayName("Polimorfismo: la misma llamada responde distinto según el objeto real")
    void polimorfismoEnReglasDePrestamo() {
        List<Material> catalogo = List.of(libro, revista);

        assertThat(catalogo).extracting(Material::getTipo).containsExactly("LIBRO", "REVISTA");
        assertThat(catalogo).extracting(Material::diasMaximoPrestamo).containsExactly(15, 3);
        assertThat(catalogo).extracting(Material::multaPorDia).containsExactly(1_000L, 500L);
    }

    @Test
    @DisplayName("Abstracción: Libro y Revista se pueden usar a través de la interfaz Prestable")
    void usoATravesDeLaInterfaz() {
        Prestable prestable = revista;
        assertThat(prestable.diasMaximoPrestamo()).isEqualTo(Revista.DIAS_PRESTAMO);
        assertThat(prestable.calcularMulta(2)).isEqualTo(1_000);
    }

    @Test
    @DisplayName("La multa por días depende del tipo de material y no es negativa")
    void calcularMultaPorDias() {
        assertThat(libro.calcularMulta(3)).isEqualTo(3_000);
        assertThat(revista.calcularMulta(3)).isEqualTo(1_500);
        assertThat(libro.calcularMulta(0)).isZero();
        assertThat(libro.calcularMulta(-2)).isZero();
    }

    @Test
    @DisplayName("Sobrecarga: calcularMulta también recibe fechas")
    void sobrecargaDeCalcularMultaConFechas() {
        LocalDate limite = LocalDate.of(2026, 12, 1);
        assertThat(libro.calcularMulta(limite, limite.plusDays(4))).isEqualTo(4_000);
        assertThat(libro.calcularMulta(limite, limite.minusDays(1))).isZero();
    }

    @Test
    @DisplayName("descripcion() usa métodos polimórficos")
    void descripcionPolimorfica() {
        assertThat(libro.descripcion()).isEqualTo(
                "LIBRO: Cien años de soledad (1967), préstamo máximo de 15 días");
        assertThat(revista.descripcion()).contains("REVISTA", "3 días");
    }

    @Test
    @DisplayName("Encapsulamiento: el año no puede ser futuro ni negativo y el valor anterior se conserva")
    void encapsulamientoDelAnio() {
        int anioFuturo = Year.now().getValue() + 1;
        assertThatThrownBy(() -> libro.setAnioPublicacion(anioFuturo))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("futuro");
        assertThatThrownBy(() -> libro.setAnioPublicacion(-5))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(libro.getAnioPublicacion()).isEqualTo(1967);
    }

    @Test
    @DisplayName("Encapsulamiento: el título es obligatorio, máximo 100 caracteres y se guarda sin espacios")
    void encapsulamientoDelTitulo() {
        assertThatThrownBy(() -> libro.setTitulo("   ")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> libro.setTitulo(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> libro.setTitulo("x".repeat(101))).isInstanceOf(IllegalArgumentException.class);

        libro.setTitulo("  María  ");
        assertThat(libro.getTitulo()).isEqualTo("María");
    }

    @Test
    @DisplayName("Libro exige autor e ISBN; Revista exige edición positiva")
    void validacionesDeLasSubclases() {
        assertThatThrownBy(() -> new Libro("María", 1867, " ", "978-0000000035"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("autor");
        assertThatThrownBy(() -> new Libro("María", 1867, "Jorge Isaacs", null))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("ISBN");
        assertThatThrownBy(() -> new Revista("Semanario", 2024, 0))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("edición");
    }

    @Test
    @DisplayName("Un material no se puede prestar dos veces; al devolverlo queda disponible")
    void prestarYDevolver() {
        assertThat(libro.isDisponible()).isTrue();

        libro.prestar();
        assertThat(libro.isDisponible()).isFalse();
        assertThatThrownBy(libro::prestar)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ya está prestado");

        libro.devolver();
        assertThat(libro.isDisponible()).isTrue();
    }

    @Test
    @DisplayName("Getters de las subclases")
    void gettersDeSubclases() {
        assertThat(libro.getAutor()).isEqualTo("Gabriel García Márquez");
        assertThat(libro.getIsbn()).isEqualTo("978-0000000011");
        assertThat(revista.getNumeroEdicion()).isEqualTo(45);
        assertThat(libro.getId()).isNull();
    }
}
