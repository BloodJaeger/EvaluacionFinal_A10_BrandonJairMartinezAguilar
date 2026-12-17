package com.rentavehiculos.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Datos para registrar una nueva renta.
 * El empleado que registra la renta se toma del token JWT autenticado
 * y la tarifa diaria se congela desde el vehículo.
 */
public record RentalRequest(

        @NotNull(message = "El cliente es obligatorio")
        Long clientId,

        @NotNull(message = "El vehículo es obligatorio")
        Long vehicleId,

        @NotNull(message = "La fecha de inicio es obligatoria")
        @FutureOrPresent(message = "La fecha de inicio no puede ser anterior a hoy")
        LocalDate startDate,

        @NotNull(message = "La fecha de fin estimada es obligatoria")
        LocalDate estimatedEndDate
) {
}
