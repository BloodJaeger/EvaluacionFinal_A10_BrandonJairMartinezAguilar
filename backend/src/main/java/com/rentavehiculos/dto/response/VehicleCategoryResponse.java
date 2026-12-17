package com.rentavehiculos.dto.response;

import com.rentavehiculos.entity.CategoryCode;
import com.rentavehiculos.entity.VehicleCategory;

import java.math.BigDecimal;

/**
 * Categoría de vehículo expuesta por la API.
 */
public record VehicleCategoryResponse(
        Long id,
        CategoryCode code,
        String name,
        String description,
        BigDecimal baseDailyRate
) {

    public static VehicleCategoryResponse from(VehicleCategory category) {
        return new VehicleCategoryResponse(
                category.getId(),
                category.getCode(),
                category.getName(),
                category.getDescription(),
                category.getBaseDailyRate()
        );
    }
}
