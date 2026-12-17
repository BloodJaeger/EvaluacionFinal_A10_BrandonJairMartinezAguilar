package com.rentavehiculos.dto.request;

import com.rentavehiculos.entity.VehicleStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Cambio manual de estado de un vehículo (por ejemplo: enviarlo a
 * MANTENIMIENTO o devolverlo a DISPONIBLE tras la reparación).
 * No se permite pasar a RENTADO por esta vía: eso solo ocurre al registrar
 * una renta (regla RN-08).
 */
public record VehicleStatusRequest(

        @NotNull(message = "El estado es obligatorio")
        VehicleStatus status
) {
}
