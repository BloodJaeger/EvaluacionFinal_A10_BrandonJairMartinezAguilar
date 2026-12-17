package com.rentavehiculos.repository;

import com.rentavehiculos.entity.CategoryCode;
import com.rentavehiculos.entity.VehicleCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos del catálogo de categorías de vehículos.
 */
public interface VehicleCategoryRepository extends JpaRepository<VehicleCategory, Long> {

    /** Lista las categorías en el orden del catálogo. */
    List<VehicleCategory> findAllByOrderByIdAsc();

    /** Busca una categoría por su código (ECONOMICO, SEDAN, SUV). */
    Optional<VehicleCategory> findByCode(CategoryCode code);
}
