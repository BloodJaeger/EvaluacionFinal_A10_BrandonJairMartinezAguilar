package com.rentavehiculos.controller;

import com.rentavehiculos.dto.response.VehicleCategoryResponse;
import com.rentavehiculos.service.VehicleCategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Consulta del catálogo de categorías de vehículos (solo lectura).
 */
@RestController
@RequestMapping("/api/vehicle-categories")
public class VehicleCategoryController {

    private final VehicleCategoryService categoryService;

    public VehicleCategoryController(VehicleCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /** GET /api/vehicle-categories */
    @GetMapping
    public List<VehicleCategoryResponse> findAll() {
        return categoryService.findAll();
    }

    /** GET /api/vehicle-categories/{id} */
    @GetMapping("/{id}")
    public VehicleCategoryResponse findById(@PathVariable Long id) {
        return categoryService.findById(id);
    }
}
