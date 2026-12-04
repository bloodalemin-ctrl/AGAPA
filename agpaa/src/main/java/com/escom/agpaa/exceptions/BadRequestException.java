package com.escom.agpaa.exceptions;

/** Regla de negocio o dato inválido → HTTP 400 {"detail": ...}. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String mensaje) { super(mensaje); }
}
