package com.rentavehiculos.controller;

import com.rentavehiculos.dto.response.RentalResponse;
import com.rentavehiculos.dto.response.VehicleResponse;
import com.rentavehiculos.entity.RentalStatus;
import com.rentavehiculos.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * Reportes simples del sistema (solo consulta).
 */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * GET /api/reports/rentals?status=FINALIZADA&from=2026-01-01&to=2026-12-31
     * Rentas realizadas (todos los filtros son opcionales, fechas en formato ISO).
     */
    @GetMapping("/rentals")
    public List<RentalResponse> rentalsReport(
            @RequestParam(required = false) RentalStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.rentalsReport(status, from, to);
    }

    /** GET /api/reports/active-rentals */
    @GetMapping("/active-rentals")
    public List<RentalResponse> activeRentals() {
        return reportService.activeRentals();
    }

    /** GET /api/reports/available-vehicles */
    @GetMapping("/available-vehicles")
    public List<VehicleResponse> availableVehicles() {
        return reportService.availableVehicles();
    }
}
