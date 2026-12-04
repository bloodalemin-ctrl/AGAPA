package com.escom.agpaa.exceptions;

/** Credenciales inválidas → HTTP 401 {"detail": ...}. */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String mensaje) { super(mensaje); }
}
