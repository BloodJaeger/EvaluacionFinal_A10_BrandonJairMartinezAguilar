package com.rentavehiculos.service;

import com.rentavehiculos.dto.response.VehicleCategoryResponse;
import com.rentavehiculos.entity.VehicleCategory;
import com.rentavehiculos.exception.ResourceNotFoundException;
import com.rentavehiculos.repository.VehicleCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Consulta del catálogo de categorías de vehículos (ECONOMICO, SEDAN, SUV).
 * El catálogo es fijo: lo define database/schema.sql + data.sql.
 */
@Service
public class VehicleCategoryService {

    private final VehicleCategoryRepository categoryRepository;

    public VehicleCategoryService(VehicleCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<VehicleCategoryResponse> findAll() {
        return categoryRepository.findAllByOrderByIdAsc().stream()
                .map(VehicleCategoryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public VehicleCategoryResponse findById(Long id) {
        return VehicleCategoryResponse.from(getCategory(id));
    }

    /** Uso interno de otros servicios: devuelve la entidad o lanza 404. */
    public VehicleCategory getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la categoría con id " + id));
    }
}
