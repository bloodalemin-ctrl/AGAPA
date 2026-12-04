package com.escom.agpaa.exceptions;

/** Recurso inexistente → HTTP 404 {"detail": ...}. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String mensaje) { super(mensaje); }
}
