package com.ejemplo.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Préstamo de un material a un socio.
 * Relaciones: muchos préstamos pertenecen a un socio y a un material ({@code @ManyToOne}).
 */
@Entity
@Table(name = "prestamos")
public class Prestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "socio_id", nullable = false)
    private Socio socio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Column(name = "fecha_prestamo", nullable = false)
    private LocalDate fechaPrestamo;

    @Column(name = "fecha_limite", nullable = false)
    private LocalDate fechaLimite;

    @Column(name = "fecha_devolucion")
    private LocalDate fechaDevolucion;

    @Column(nullable = false)
    private long multa;

    /** Constructor vacío para JPA. */
    protected Prestamo() {
    }

    public Prestamo(Socio socio, Material material, LocalDate fechaPrestamo) {
        if (socio == null || material == null || fechaPrestamo == null) {
            throw new IllegalArgumentException("Socio, material y fecha del préstamo son obligatorios");
        }
        this.socio = socio;
        this.material = material;
        this.fechaPrestamo = fechaPrestamo;
        // Polimorfismo: el material real (libro o revista) decide cuántos días se presta.
        this.fechaLimite = fechaPrestamo.plusDays(material.diasMaximoPrestamo());
        material.prestar();
        socio.agregarPrestamo(this);
    }

    /** Un préstamo está activo mientras no se haya devuelto el material. */
    public boolean estaActivo() {
        return fechaDevolucion == null;
    }

    /** Vencido: sigue activo y ya pasó la fecha límite. */
    public boolean estaVencido(LocalDate hoy) {
        return estaActivo() && hoy.isAfter(fechaLimite);
    }

    /** Días de retraso a una fecha dada (0 si está a tiempo). */
    public long diasRetraso(LocalDate fecha) {
        return Math.max(0, ChronoUnit.DAYS.between(fechaLimite, fecha));
    }

    /**
     * Registra la devolución y calcula la multa.
     * Polimorfismo + sobrecarga: calcularMulta(fechaLimite, fecha) usa la multa diaria del material real.
     */
    public void registrarDevolucion(LocalDate fecha) {
        if (!estaActivo()) {
            throw new IllegalStateException("El préstamo " + id + " ya fue devuelto");
        }
        if (fecha == null || fecha.isBefore(fechaPrestamo)) {
            throw new IllegalArgumentException("La fecha de devolución no puede ser anterior a la del préstamo");
        }
        this.fechaDevolucion = fecha;
        this.multa = material.calcularMulta(fechaLimite, fecha);
        material.devolver();
    }

    public Long getId() {
        return id;
    }

    public Socio getSocio() {
        return socio;
    }

    public Material getMaterial() {
        return material;
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public LocalDate getFechaLimite() {
        return fechaLimite;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public long getMulta() {
        return multa;
    }
}
