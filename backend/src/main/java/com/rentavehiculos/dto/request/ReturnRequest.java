package com.rentavehiculos.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Datos para registrar la devolución de un vehículo (cierre de la renta).
 * Si reportedFault es true, el vehículo pasa a MANTENIMIENTO; en caso
 * contrario vuelve a DISPONIBLE.
 */
public record ReturnRequest(

        @NotNull(message = "La fecha real de devolución es obligatoria")
        LocalDate actualEndDate,

        boolean reportedFault,

        @Size(max = 300, message = "Las observaciones no pueden superar los 300 caracteres")
        String returnNotes
) {
}
