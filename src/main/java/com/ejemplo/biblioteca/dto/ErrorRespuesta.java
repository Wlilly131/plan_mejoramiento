package com.ejemplo.biblioteca.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Cuerpo uniforme de todas las respuestas de error de la API.
 * "errores" solo aparece en los errores de validación (detalle por campo).
 */
public record ErrorRespuesta(
        int estado,
        String error,
        String mensaje,
        String ruta,
        LocalDateTime fecha,
        Map<String, String> errores) {
}
