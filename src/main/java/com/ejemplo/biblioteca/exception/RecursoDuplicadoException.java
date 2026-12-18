package com.ejemplo.biblioteca.exception;

/** Ya existe un registro con un dato que debe ser único (ISBN, documento). Se traduce a 409 Conflict. */
public class RecursoDuplicadoException extends RuntimeException {

    public RecursoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
