package com.ejemplo.biblioteca.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** DTO de entrada para registrar un préstamo: qué socio se lleva qué material. */
public class PrestamoRequest {

    @Schema(example = "1")
    @NotNull(message = "El id del socio es obligatorio")
    @Positive(message = "El id del socio debe ser positivo")
    private Long socioId;

    @Schema(example = "1")
    @NotNull(message = "El id del material es obligatorio")
    @Positive(message = "El id del material debe ser positivo")
    private Long materialId;

    public PrestamoRequest() {
    }

    public PrestamoRequest(Long socioId, Long materialId) {
        this.socioId = socioId;
        this.materialId = materialId;
    }

    public Long getSocioId() {
        return socioId;
    }

    public void setSocioId(Long socioId) {
        this.socioId = socioId;
    }

    public Long getMaterialId() {
        return materialId;
    }

    public void setMaterialId(Long materialId) {
        this.materialId = materialId;
    }
}
