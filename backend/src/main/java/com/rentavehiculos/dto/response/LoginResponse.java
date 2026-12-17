package com.rentavehiculos.dto.response;

/**
 * Respuesta del inicio de sesión: token JWT y datos del empleado autenticado.
 */
public record LoginResponse(
        String token,
        String tokenType,
        long expiresInSeconds,
        EmployeeResponse employee
) {

    public static LoginResponse of(String token, long expiresInSeconds, EmployeeResponse employee) {
        return new LoginResponse(token, "Bearer", expiresInSeconds, employee);
    }
}
