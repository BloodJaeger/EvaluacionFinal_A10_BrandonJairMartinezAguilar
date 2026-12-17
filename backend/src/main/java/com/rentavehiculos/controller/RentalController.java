package com.rentavehiculos.controller;

import com.rentavehiculos.dto.request.RentalRequest;
import com.rentavehiculos.dto.request.ReturnRequest;
import com.rentavehiculos.dto.response.RentalResponse;
import com.rentavehiculos.entity.RentalStatus;
import com.rentavehiculos.service.RentalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Registro de rentas y devoluciones (flujo crítico del sistema).
 */
@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    /** GET /api/rentals?status=ACTIVA (el filtro por estado es opcional). */
    @GetMapping
    public List<RentalResponse> findAll(@RequestParam(required = false) RentalStatus status) {
        return rentalService.findAll(status);
    }

    /** GET /api/rentals/{id} */
    @GetMapping("/{id}")
    public RentalResponse findById(@PathVariable Long id) {
        return rentalService.findById(id);
    }

    /**
     * POST /api/rentals
     * Registra una renta; el vehículo debe estar DISPONIBLE y pasa a RENTADO.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RentalResponse create(@Valid @RequestBody RentalRequest request) {
        return rentalService.create(request);
    }

    /**
     * POST /api/rentals/{id}/return
     * Registra la devolución: cierra la renta, calcula el total y actualiza
     * el estado del vehículo (DISPONIBLE o MANTENIMIENTO si se reporta falla).
     */
    @PostMapping("/{id}/return")
    public RentalResponse returnVehicle(@PathVariable Long id, @Valid @RequestBody ReturnRequest request) {
        return rentalService.returnVehicle(id, request);
    }
}
