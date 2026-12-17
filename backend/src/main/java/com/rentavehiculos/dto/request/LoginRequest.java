package com.rentavehiculos.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Credenciales de inicio de sesión de un empleado.
 * El número de empleado actúa como usuario.
 */
public record LoginRequest(

        @NotBlank(message = "El número de empleado es obligatorio")
        String employeeNumber,

        @NotBlank(message = "La contraseña es obligatoria")
        String password
) {
}
