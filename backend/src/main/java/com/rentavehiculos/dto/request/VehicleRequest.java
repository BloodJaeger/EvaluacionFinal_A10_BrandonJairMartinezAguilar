package com.rentavehiculos.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Datos para registrar o actualizar un vehículo.
 * El estado no se define aquí: se gestiona con el flujo de renta/devolución
 * (y con el endpoint específico de cambio de estado para mantenimiento).
 */
public record VehicleRequest(

        @NotBlank(message = "La placa es obligatoria")
        @Size(max = 10, message = "La placa no puede superar los 10 caracteres")
        @Pattern(regexp = "^[A-Za-z]{3}-?[0-9]{3,4}$",
                message = "La placa debe tener el formato ABC-1234")
        String plate,

        @NotBlank(message = "El modelo es obligatorio")
        @Size(max = 80, message = "El modelo no puede superar los 80 caracteres")
        String model,

        @Size(max = 300, message = "Las características no pueden superar los 300 caracteres")
        String characteristics,

        @NotNull(message = "La tarifa diaria es obligatoria")
        @DecimalMin(value = "0.01", message = "La tarifa diaria debe ser mayor que 0")
        @Digits(integer = 8, fraction = 2, message = "La tarifa diaria admite como máximo 8 enteros y 2 decimales")
        BigDecimal dailyRate,

        @NotNull(message = "La categoría es obligatoria")
        Long categoryId
) {
}
