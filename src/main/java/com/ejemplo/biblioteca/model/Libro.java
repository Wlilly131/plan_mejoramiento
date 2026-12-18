package com.ejemplo.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Libro: hereda de {@link Material} y agrega autor e ISBN.
 * Sobrescribe las reglas de préstamo: 15 días y $1.000 de multa diaria.
 */
@Entity
@DiscriminatorValue("LIBRO")
public class Libro extends Material {

    public static final int DIAS_PRESTAMO = 15;
    public static final long MULTA_DIARIA = 1_000;

    @Column(length = 100)
    private String autor;

    @Column(unique = true, length = 17)
    private String isbn;

    /** Constructor vacío para JPA. */
    protected Libro() {
        super();
    }

    public Libro(String titulo, int anioPublicacion, String autor, String isbn) {
        super(titulo, anioPublicacion);     // primera línea: construye la parte del padre
        setAutor(autor);
        setIsbn(isbn);
    }

    @Override
    public String getTipo() {
        return "LIBRO";
    }

    @Override
    public int diasMaximoPrestamo() {
        return DIAS_PRESTAMO;
    }

    @Override
    public long multaPorDia() {
        return MULTA_DIARIA;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        if (autor == null || autor.isBlank()) {
            throw new IllegalArgumentException("El autor es obligatorio");
        }
        this.autor = autor.trim();
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("El ISBN es obligatorio");
        }
        this.isbn = isbn.trim();
    }
}
