package com.rentavehiculos.controller;

import com.rentavehiculos.dto.request.VehicleRequest;
import com.rentavehiculos.dto.request.VehicleStatusRequest;
import com.rentavehiculos.dto.response.VehicleResponse;
import com.rentavehiculos.entity.VehicleStatus;
import com.rentavehiculos.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CRUD de vehículos y cambio manual de estado (mantenimiento).
 */
@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    /** GET /api/vehicles?status=DISPONIBLE&categoryId=1 (ambos filtros opcionales). */
    @GetMapping
    public List<VehicleResponse> findAll(@RequestParam(required = false) VehicleStatus status,
                                         @RequestParam(required = false) Long categoryId) {
        return vehicleService.findAll(status, categoryId);
    }

    /** GET /api/vehicles/{id} */
    @GetMapping("/{id}")
    public VehicleResponse findById(@PathVariable Long id) {
        return vehicleService.findById(id);
    }

    /** POST /api/vehicles */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse create(@Valid @RequestBody VehicleRequest request) {
        return vehicleService.create(request);
    }

    /** PUT /api/vehicles/{id} */
    @PutMapping("/{id}")
    public VehicleResponse update(@PathVariable Long id, @Valid @RequestBody VehicleRequest request) {
        return vehicleService.update(id, request);
    }

    /**
     * PATCH /api/vehicles/{id}/status
     * Solo permite DISPONIBLE <-> MANTENIMIENTO. RENTADO solo lo asigna el
     * registro de una renta (RN-02).
     */
    @PatchMapping("/{id}/status")
    public VehicleResponse updateStatus(@PathVariable Long id, @Valid @RequestBody VehicleStatusRequest request) {
        return vehicleService.updateStatus(id, request);
    }

    /** DELETE /api/vehicles/{id} (409 si el vehículo tiene rentas registradas). */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        vehicleService.delete(id);
    }
}
