package com.rentavehiculos.exception;

/**
 * La operación solicitada viola una regla de negocio (por ejemplo: rentar un
 * vehículo que no está DISPONIBLE) -> HTTP 409 Conflict.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
