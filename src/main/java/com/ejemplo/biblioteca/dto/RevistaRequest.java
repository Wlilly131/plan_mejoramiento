package com.ejemplo.biblioteca.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** DTO de entrada para crear o actualizar una revista. */
public class RevistaRequest {

    @Schema(example = "Tecnología al Día")
    @NotBlank(message = "El título es obligatorio")
    @Size(min = 3, max = 100, message = "El título debe tener entre 3 y 100 caracteres")
    private String titulo;

    @Schema(example = "2025")
    @NotNull(message = "El año de publicación es obligatorio")
    @Min(value = 1450, message = "El año de publicación no puede ser anterior a 1450")
    private Integer anioPublicacion;

    @Schema(example = "45")
    @NotNull(message = "El número de edición es obligatorio")
    @Positive(message = "El número de edición debe ser mayor que cero")
    private Integer numeroEdicion;

    public RevistaRequest() {
    }

    public RevistaRequest(String titulo, Integer anioPublicacion, Integer numeroEdicion) {
        this.titulo = titulo;
        this.anioPublicacion = anioPublicacion;
        this.numeroEdicion = numeroEdicion;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Integer getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(Integer anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }

    public Integer getNumeroEdicion() {
        return numeroEdicion;
    }

    public void setNumeroEdicion(Integer numeroEdicion) {
        this.numeroEdicion = numeroEdicion;
    }
}
