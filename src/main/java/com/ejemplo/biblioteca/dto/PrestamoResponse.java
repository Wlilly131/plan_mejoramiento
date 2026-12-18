package com.ejemplo.biblioteca.dto;

import com.ejemplo.biblioteca.model.Prestamo;
import java.time.LocalDate;

/**
 * DTO de salida de un préstamo. Evita exponer las entidades completas y sus relaciones
 * (que podrían generar ciclos en el JSON) y agrega datos calculados como el estado.
 */
public record PrestamoResponse(
        Long id,
        Long socioId,
        String socioNombre,
        Long materialId,
        String materialTitulo,
        String materialTipo,
        LocalDate fechaPrestamo,
        LocalDate fechaLimite,
        LocalDate fechaDevolucion,
        long diasRetraso,
        long multa,
        String estado) {

    /** Convierte la entidad en DTO. "hoy" permite calcular el estado y el retraso actual. */
    public static PrestamoResponse desde(Prestamo prestamo, LocalDate hoy) {
        String estado;
        if (!prestamo.estaActivo()) {
            estado = "DEVUELTO";
        } else if (prestamo.estaVencido(hoy)) {
            estado = "VENCIDO";
        } else {
            estado = "ACTIVO";
        }
        LocalDate referencia = prestamo.estaActivo() ? hoy : prestamo.getFechaDevolucion();
        return new PrestamoResponse(
                prestamo.getId(),
                prestamo.getSocio().getId(),
                prestamo.getSocio().getNombre(),
                prestamo.getMaterial().getId(),
                prestamo.getMaterial().getTitulo(),
                prestamo.getMaterial().getTipo(),
                prestamo.getFechaPrestamo(),
                prestamo.getFechaLimite(),
                prestamo.getFechaDevolucion(),
                prestamo.diasRetraso(referencia),
                prestamo.getMulta(),
                estado);
    }
}
