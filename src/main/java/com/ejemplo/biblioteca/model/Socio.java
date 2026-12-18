package com.ejemplo.biblioteca.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Persona inscrita en la biblioteca que puede pedir material prestado.
 * Relación: un socio tiene muchos préstamos ({@code @OneToMany}).
 */
@Entity
@Table(name = "socios")
@JsonPropertyOrder({"id", "nombre", "documento", "correo"})
public class Socio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, unique = true, length = 12)
    private String documento;

    @Column(nullable = false, length = 120)
    private String correo;

    /**
     * Lado "uno" de la relación. mappedBy indica que la llave foránea está en Prestamo.socio.
     * {@code @JsonIgnore} evita un ciclo infinito al generar el JSON (socio → préstamo → socio...).
     */
    @OneToMany(mappedBy = "socio")
    @JsonIgnore
    private List<Prestamo> prestamos = new ArrayList<>();

    /** Constructor vacío para JPA. */
    protected Socio() {
    }

    public Socio(String nombre, String documento, String correo) {
        setNombre(nombre);
        setDocumento(documento);
        setCorreo(correo);
    }

    /** Lo llama Prestamo al crearse, para mantener los dos lados de la relación sincronizados. */
    void agregarPrestamo(Prestamo prestamo) {
        prestamos.add(prestamo);
    }

    /** Cuenta los préstamos que el socio todavía no ha devuelto. */
    public long contarPrestamosActivos() {
        return prestamos.stream().filter(Prestamo::estaActivo).count();
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        this.nombre = nombre.trim();
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        if (documento == null || documento.isBlank()) {
            throw new IllegalArgumentException("El documento es obligatorio");
        }
        this.documento = documento.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("El correo es obligatorio");
        }
        this.correo = correo.trim().toLowerCase();
    }

    /** Lista de solo lectura: desde afuera no se pueden agregar ni quitar préstamos. */
    public List<Prestamo> getPrestamos() {
        return Collections.unmodifiableList(prestamos);
    }
}
