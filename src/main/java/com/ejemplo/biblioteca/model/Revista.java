package com.ejemplo.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Revista: hereda de {@link Material} y agrega el número de edición.
 * Sobrescribe las reglas de préstamo: 3 días y $500 de multa diaria.
 */
@Entity
@DiscriminatorValue("REVISTA")
public class Revista extends Material {

    public static final int DIAS_PRESTAMO = 3;
    public static final long MULTA_DIARIA = 500;

    @Column(name = "numero_edicion")
    private Integer numeroEdicion;

    /** Constructor vacío para JPA. */
    protected Revista() {
        super();
    }

    public Revista(String titulo, int anioPublicacion, int numeroEdicion) {
        super(titulo, anioPublicacion);
        setNumeroEdicion(numeroEdicion);
    }

    @Override
    public String getTipo() {
        return "REVISTA";
    }

    @Override
    public int diasMaximoPrestamo() {
        return DIAS_PRESTAMO;
    }

    @Override
    public long multaPorDia() {
        return MULTA_DIARIA;
    }

    public Integer getNumeroEdicion() {
        return numeroEdicion;
    }

    public void setNumeroEdicion(int numeroEdicion) {
        if (numeroEdicion <= 0) {
            throw new IllegalArgumentException("El número de edición debe ser mayor que cero");
        }
        this.numeroEdicion = numeroEdicion;
    }
}
