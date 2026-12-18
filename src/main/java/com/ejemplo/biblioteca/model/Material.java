package com.ejemplo.biblioteca.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import java.time.Year;

/**
 * Clase base (padre) de todo el material de la biblioteca.
 *
 * <ul>
 *   <li><b>Abstracción:</b> es {@code abstract}; no existe un "material" genérico, solo
 *       libros y revistas. Agrupa lo común y deja abstractas las reglas que cambian.</li>
 *   <li><b>Encapsulamiento:</b> atributos {@code private}; los cambios pasan por métodos que validan.</li>
 *   <li><b>Herencia:</b> Libro y Revista heredan sus atributos y métodos ({@code extends Material}).</li>
 *   <li><b>Polimorfismo:</b> {@link #diasMaximoPrestamo()} y {@link #multaPorDia()} responden
 *       distinto según el objeto real.</li>
 * </ul>
 *
 * <p>En la base de datos todo el material vive en una sola tabla ({@code SINGLE_TABLE});
 * la columna {@code tipo_material} indica si la fila es un LIBRO o una REVISTA.</p>
 */
@Entity
@Table(name = "materiales")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_material")
@JsonPropertyOrder({"id", "tipo", "titulo", "anioPublicacion", "disponible", "diasMaximoPrestamo", "multaPorDia"})
public abstract class Material implements Prestable {

    public static final int LONGITUD_MAXIMA_TITULO = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = LONGITUD_MAXIMA_TITULO)
    private String titulo;

    @Column(name = "anio_publicacion", nullable = false)
    private int anioPublicacion;

    @Column(nullable = false)
    private boolean disponible = true;

    /** Constructor vacío: lo exige JPA. Es protected porque la clase es abstracta. */
    protected Material() {
    }

    /** Sobrecarga del constructor: crea el material con sus datos validados. */
    protected Material(String titulo, int anioPublicacion) {
        setTitulo(titulo);
        setAnioPublicacion(anioPublicacion);
    }

    // ---------- Métodos abstractos: cada subclase los implementa a su manera ----------

    /** Tipo de material (LIBRO, REVISTA). Aparece en el JSON como "tipo". */
    public abstract String getTipo();

    @Override
    @JsonProperty("diasMaximoPrestamo")
    public abstract int diasMaximoPrestamo();

    @Override
    @JsonProperty("multaPorDia")
    public abstract long multaPorDia();

    // ---------- Comportamiento común ----------

    /** Marca el material como prestado. Protege el estado: no se presta dos veces. */
    public void prestar() {
        if (!disponible) {
            throw new IllegalStateException("El material '" + titulo + "' ya está prestado");
        }
        disponible = false;
    }

    /** Marca el material como disponible otra vez. */
    public void devolver() {
        disponible = true;
    }

    /** Usa métodos polimórficos: el texto cambia según sea libro o revista. */
    public String descripcion() {
        return getTipo() + ": " + titulo + " (" + anioPublicacion + "), préstamo máximo de "
                + diasMaximoPrestamo() + " días";
    }

    // ---------- Getters y setters con validación (encapsulamiento) ----------

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título es obligatorio");
        }
        if (titulo.trim().length() > LONGITUD_MAXIMA_TITULO) {
            throw new IllegalArgumentException("El título no puede superar " + LONGITUD_MAXIMA_TITULO + " caracteres");
        }
        this.titulo = titulo.trim();
    }

    public int getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(int anioPublicacion) {
        if (anioPublicacion < 0) {
            throw new IllegalArgumentException("El año de publicación no puede ser negativo");
        }
        if (anioPublicacion > Year.now().getValue()) {
            throw new IllegalArgumentException("El año de publicación no puede ser futuro");
        }
        this.anioPublicacion = anioPublicacion;
    }

    public boolean isDisponible() {
        return disponible;
    }
}
