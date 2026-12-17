package com.rentavehiculos.exception;

/**
 * Credenciales incorrectas en el inicio de sesión -> HTTP 401.
 * El mensaje es intencionalmente genérico para no revelar qué dato falló.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException(String message) {
        super(message);
    }
}
