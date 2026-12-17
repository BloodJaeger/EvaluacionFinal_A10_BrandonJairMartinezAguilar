package com.rentavehiculos.service;

import com.rentavehiculos.dto.request.VehicleRequest;
import com.rentavehiculos.dto.request.VehicleStatusRequest;
import com.rentavehiculos.dto.response.VehicleResponse;
import com.rentavehiculos.entity.Vehicle;
import com.rentavehiculos.entity.VehicleCategory;
import com.rentavehiculos.entity.VehicleStatus;
import com.rentavehiculos.exception.BusinessRuleException;
import com.rentavehiculos.exception.ResourceNotFoundException;
import com.rentavehiculos.repository.RentalRepository;
import com.rentavehiculos.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Gestión de la flotilla de vehículos.
 */
@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleCategoryService categoryService;
    private final RentalRepository rentalRepository;

    public VehicleService(VehicleRepository vehicleRepository,
                          VehicleCategoryService categoryService,
                          RentalRepository rentalRepository) {
        this.vehicleRepository = vehicleRepository;
        this.categoryService = categoryService;
        this.rentalRepository = rentalRepository;
    }

    /** Lista vehículos con filtros opcionales por estado y categoría. */
    @Transactional(readOnly = true)
    public List<VehicleResponse> findAll(VehicleStatus status, Long categoryId) {
        List<Vehicle> vehicles;

        if (status != null) {
            vehicles = vehicleRepository.findByStatusOrderByPlateAsc(status);
        } else if (categoryId != null) {
            vehicles = vehicleRepository.findByCategoryIdOrderByPlateAsc(categoryId);
        } else {
            vehicles = vehicleRepository.findAllByOrderByPlateAsc();
        }

        // Si se envían ambos filtros, el segundo se aplica sobre el resultado del primero
        return vehicles.stream()
                .filter(v -> status == null || v.getStatus() == status)
                .filter(v -> categoryId == null || v.getCategory().getId().equals(categoryId))
                .map(VehicleResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public VehicleResponse findById(Long id) {
        return VehicleResponse.from(getVehicle(id));
    }

    /** Registra un vehículo nuevo; siempre nace DISPONIBLE. */
    @Transactional
    public VehicleResponse create(VehicleRequest request) {
        String plate = normalizePlate(request.plate());

        if (vehicleRepository.existsByPlate(plate)) {
            throw new BusinessRuleException("Ya existe un vehículo registrado con la placa " + plate);
        }

        VehicleCategory category = categoryService.getCategory(request.categoryId());

        Vehicle vehicle = new Vehicle();
        vehicle.setPlate(plate);
        vehicle.setCategory(category);
        applyChanges(vehicle, request);
        vehicle.setStatus(VehicleStatus.DISPONIBLE);

        return VehicleResponse.from(vehicleRepository.save(vehicle));
    }

    /** Actualiza los datos del vehículo (el estado no se modifica por esta vía). */
    @Transactional
    public VehicleResponse update(Long id, VehicleRequest request) {
        Vehicle vehicle = getVehicle(id);
        String plate = normalizePlate(request.plate());

        if (vehicleRepository.existsByPlateAndIdNot(plate, id)) {
            throw new BusinessRuleException("Ya existe otro vehículo registrado con la placa " + plate);
        }

        vehicle.setPlate(plate);
        vehicle.setCategory(categoryService.getCategory(request.categoryId()));
        applyChanges(vehicle, request);

        return VehicleResponse.from(vehicleRepository.save(vehicle));
    }

    /**
     * Cambio manual de estado (solo DISPONIBLE <-> MANTENIMIENTO).
     * Reglas:
     * - No se puede pasar a RENTADO manualmente: eso ocurre solo al registrar una renta (RN-02).
     * - Un vehículo RENTADO no puede cambiar de estado hasta registrar la devolución (RN-08).
     */
    @Transactional
    public VehicleResponse updateStatus(Long id, VehicleStatusRequest request) {
        Vehicle vehicle = getVehicle(id);
        VehicleStatus target = request.status();

        if (target == VehicleStatus.RENTADO) {
            throw new BusinessRuleException(
                    "El estado RENTADO solo se asigna automáticamente al registrar una renta");
        }
        if (vehicle.getStatus() == VehicleStatus.RENTADO) {
            throw new BusinessRuleException(
                    "El vehículo está RENTADO; primero debes registrar la devolución de la renta activa");
        }
        if (vehicle.getStatus() == target) {
            return VehicleResponse.from(vehicle); // sin cambios
        }

        vehicle.setStatus(target);
        return VehicleResponse.from(vehicleRepository.save(vehicle));
    }

    /** Elimina un vehículo solo si no tiene rentas registradas (decisión D2). */
    @Transactional
    public void delete(Long id) {
        Vehicle vehicle = getVehicle(id);

        if (rentalRepository.existsByVehicleId(id)) {
            throw new BusinessRuleException(
                    "No se puede eliminar el vehículo porque tiene rentas registradas en el histórico");
        }

        vehicleRepository.delete(vehicle);
    }

    private Vehicle getVehicle(Long id) {
        return vehicleRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el vehículo con id " + id));
    }

    /** La placa se guarda siempre en mayúsculas (restricción ck_vehicle_plate_uc). */
    private String normalizePlate(String plate) {
        return plate.trim().toUpperCase();
    }

    private void applyChanges(Vehicle vehicle, VehicleRequest request) {
        vehicle.setModel(request.model().trim());
        vehicle.setCharacteristics(request.characteristics() == null || request.characteristics().isBlank()
                ? null
                : request.characteristics().trim());
        vehicle.setDailyRate(request.dailyRate());
    }
}
