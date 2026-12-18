package com.ejemplo.biblioteca.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para crear o actualizar un libro.
 * Define exactamente qué datos acepta la API (el id no se recibe: lo asigna la base de datos).
 */
public class LibroRequest {

    @Schema(example = "Cien años de soledad")
    @NotBlank(message = "El título es obligatorio")
    @Size(min = 3, max = 100, message = "El título debe tener entre 3 y 100 caracteres")
    private String titulo;

    @Schema(example = "Gabriel García Márquez")
    @NotBlank(message = "El autor es obligatorio")
    @Size(max = 100, message = "El autor no puede superar 100 caracteres")
    private String autor;

    @Schema(example = "978-0000000011")
    @NotBlank(message = "El ISBN es obligatorio")
    @Pattern(regexp = "^[0-9Xx-]{10,17}$",
            message = "El ISBN debe tener entre 10 y 17 caracteres: dígitos, guiones o X")
    private String isbn;

    @Schema(example = "1967")
    @NotNull(message = "El año de publicación es obligatorio")
    @Min(value = 1450, message = "El año de publicación no puede ser anterior a 1450")
    private Integer anioPublicacion;

    public LibroRequest() {
    }

    public LibroRequest(String titulo, String autor, String isbn, Integer anioPublicacion) {
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.anioPublicacion = anioPublicacion;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Integer getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(Integer anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }
}
