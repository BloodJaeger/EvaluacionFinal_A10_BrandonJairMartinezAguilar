package com.rentavehiculos.dto.response;

import com.rentavehiculos.entity.Rental;
import com.rentavehiculos.entity.RentalStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Renta expuesta por la API, con cliente, vehículo y empleado anidados.
 */
public record RentalResponse(
        Long id,
        ClientResponse client,
        VehicleResponse vehicle,
        EmployeeResponse employee,
        LocalDate startDate,
        LocalDate estimatedEndDate,
        LocalDate actualEndDate,
        BigDecimal dailyRate,
        BigDecimal totalAmount,
        RentalStatus status,
        boolean reportedFault,
        String returnNotes,
        Instant createdAt
) {

    public static RentalResponse from(Rental rental) {
        return new RentalResponse(
                rental.getId(),
                ClientResponse.from(rental.getClient()),
                VehicleResponse.from(rental.getVehicle()),
                EmployeeResponse.from(rental.getEmployee()),
                rental.getStartDate(),
                rental.getEstimatedEndDate(),
                rental.getActualEndDate(),
                rental.getDailyRate(),
                rental.getTotalAmount(),
                rental.getStatus(),
                rental.isReportedFault(),
                rental.getReturnNotes(),
                rental.getCreatedAt()
        );
    }
}
