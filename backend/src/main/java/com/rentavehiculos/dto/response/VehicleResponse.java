package com.rentavehiculos.dto.response;

import com.rentavehiculos.entity.Vehicle;
import com.rentavehiculos.entity.VehicleStatus;

import java.math.BigDecimal;

/**
 * Vehículo expuesto por la API, con su categoría anidada.
 */
public record VehicleResponse(
        Long id,
        String plate,
        String model,
        String characteristics,
        BigDecimal dailyRate,
        VehicleStatus status,
        VehicleCategoryResponse category
) {

    public static VehicleResponse from(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getPlate(),
                vehicle.getModel(),
                vehicle.getCharacteristics(),
                vehicle.getDailyRate(),
                vehicle.getStatus(),
                vehicle.getCategory() == null ? null : VehicleCategoryResponse.from(vehicle.getCategory())
        );
    }
}
