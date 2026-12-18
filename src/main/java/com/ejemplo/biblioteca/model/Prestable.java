package com.ejemplo.biblioteca.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Contrato de todo lo que la biblioteca puede prestar.
 *
 * <p><b>Abstracción:</b> la interfaz dice QUÉ debe saber hacer un material prestable,
 * no CÓMO lo hace. Cada clase concreta (Libro, Revista) define sus propias reglas.</p>
 */
public interface Prestable {

    /** Días que se puede tener el material antes de pagar multa. */
    int diasMaximoPrestamo();

    /** Valor de la multa por cada día de retraso, en pesos. */
    long multaPorDia();

    /**
     * Multa total a partir de los días de retraso.
     * Método por defecto: todas las clases que implementan la interfaz lo heredan.
     */
    default long calcularMulta(long diasRetraso) {
        if (diasRetraso <= 0) {
            return 0;
        }
        return diasRetraso * multaPorDia();
    }

    /**
     * Sobrecarga de {@link #calcularMulta(long)}: mismo nombre, distintos parámetros.
     * Calcula los días de retraso entre la fecha límite y la fecha real de devolución.
     */
    default long calcularMulta(LocalDate fechaLimite, LocalDate fechaDevolucion) {
        return calcularMulta(ChronoUnit.DAYS.between(fechaLimite, fechaDevolucion));
    }
}
