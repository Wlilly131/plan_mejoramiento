package com.ejemplo.biblioteca.exception;

/**
 * La operación incumple una regla de negocio (material ya prestado, socio con el máximo
 * de préstamos, eliminar algo con préstamos registrados...). Se traduce a 409 Conflict.
 */
public class OperacionNoPermitidaException extends RuntimeException {

    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
