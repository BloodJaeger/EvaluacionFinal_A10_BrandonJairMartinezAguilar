package com.rentavehiculos.service;

import com.rentavehiculos.dto.response.RentalResponse;
import com.rentavehiculos.dto.response.VehicleResponse;
import com.rentavehiculos.entity.RentalStatus;
import com.rentavehiculos.entity.VehicleStatus;
import com.rentavehiculos.repository.RentalRepository;
import com.rentavehiculos.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Reportes simples y directos (requisito de la sección de reportes):
 * 1) rentas realizadas, 2) rentas activas y 3) vehículos disponibles.
 */
@Service
public class ReportService {

    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;

    public ReportService(RentalRepository rentalRepository, VehicleRepository vehicleRepository) {
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
    }

    /**
     * Reporte 1: rentas realizadas (histórico completo).
     * Todos los filtros son opcionales: estado, fecha de inicio desde y hasta.
     */
    @Transactional(readOnly = true)
    public List<RentalResponse> rentalsReport(RentalStatus status, LocalDate from, LocalDate to) {
        return rentalRepository.findAllDetailed().stream()
                .filter(rental -> status == null || rental.getStatus() == status)
                .filter(rental -> from == null || !rental.getStartDate().isBefore(from))
                .filter(rental -> to == null || !rental.getStartDate().isAfter(to))
                .map(RentalResponse::from)
                .toList();
    }

    /** Reporte 2: rentas activas (vehículos actualmente en poder de un cliente). */
    @Transactional(readOnly = true)
    public List<RentalResponse> activeRentals() {
        return rentalRepository.findByStatusDetailed(RentalStatus.ACTIVA).stream()
                .map(RentalResponse::from)
                .toList();
    }

    /** Reporte 3: vehículos disponibles para rentar en este momento. */
    @Transactional(readOnly = true)
    public List<VehicleResponse> availableVehicles() {
        return vehicleRepository.findByStatusOrderByPlateAsc(VehicleStatus.DISPONIBLE).stream()
                .map(VehicleResponse::from)
                .toList();
    }
}
