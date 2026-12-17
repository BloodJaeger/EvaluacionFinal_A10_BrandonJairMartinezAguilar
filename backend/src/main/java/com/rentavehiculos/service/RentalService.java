package com.rentavehiculos.service;

import com.rentavehiculos.dto.request.RentalRequest;
import com.rentavehiculos.dto.request.ReturnRequest;
import com.rentavehiculos.dto.response.RentalResponse;
import com.rentavehiculos.entity.Client;
import com.rentavehiculos.entity.Employee;
import com.rentavehiculos.entity.Rental;
import com.rentavehiculos.entity.RentalStatus;
import com.rentavehiculos.entity.Vehicle;
import com.rentavehiculos.entity.VehicleStatus;
import com.rentavehiculos.exception.BusinessRuleException;
import com.rentavehiculos.exception.ResourceNotFoundException;
import com.rentavehiculos.repository.ClientRepository;
import com.rentavehiculos.repository.RentalRepository;
import com.rentavehiculos.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Servicio núcleo del sistema: registro de rentas y devoluciones.
 * Aquí se aplican las reglas de negocio RN-01 a RN-09 del documento
 * docs/01-requerimientos.md.
 */
@Service
public class RentalService {

    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;
    private final ClientRepository clientRepository;
    private final CurrentEmployeeService currentEmployeeService;

    public RentalService(RentalRepository rentalRepository,
                         VehicleRepository vehicleRepository,
                         ClientRepository clientRepository,
                         CurrentEmployeeService currentEmployeeService) {
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
        this.clientRepository = clientRepository;
        this.currentEmployeeService = currentEmployeeService;
    }

    /** Lista rentas; si se indica estado, filtra por ACTIVA o FINALIZADA. */
    @Transactional(readOnly = true)
    public List<RentalResponse> findAll(RentalStatus status) {
        List<Rental> rentals = (status == null)
                ? rentalRepository.findAllDetailed()
                : rentalRepository.findByStatusDetailed(status);

        return rentals.stream().map(RentalResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public RentalResponse findById(Long id) {
        return RentalResponse.from(getRental(id));
    }

    /**
     * Registra una nueva renta.
     * RN-01 / RN-06: el vehículo debe estar DISPONIBLE y sin otra renta activa.
     * RN-02: al registrar la renta el vehículo pasa a RENTADO.
     * RN-03: la fecha estimada de devolución debe ser posterior a la de inicio.
     * RN-09: la tarifa diaria se congela desde el vehículo al momento de rentar.
     */
    @Transactional
    public RentalResponse create(RentalRequest request) {
        Client client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el cliente con id " + request.clientId()));

        Vehicle vehicle = vehicleRepository.findDetailedById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el vehículo con id " + request.vehicleId()));

        // RN-03: coherencia de fechas
        if (!request.estimatedEndDate().isAfter(request.startDate())) {
            throw new BusinessRuleException(
                    "La fecha de fin estimada debe ser posterior a la fecha de inicio de la renta");
        }

        // RN-01: solo se renta un vehículo DISPONIBLE (nunca RENTADO ni en MANTENIMIENTO)
        if (vehicle.getStatus() != VehicleStatus.DISPONIBLE) {
            throw new BusinessRuleException("El vehículo con placa " + vehicle.getPlate()
                    + " no está disponible para renta (estado actual: " + vehicle.getStatus() + ")");
        }

        // RN-01 (refuerzo): no debe existir ya una renta activa para el mismo vehículo
        if (rentalRepository.existsByVehicleIdAndStatus(vehicle.getId(), RentalStatus.ACTIVA)) {
            throw new BusinessRuleException(
                    "El vehículo con placa " + vehicle.getPlate() + " ya tiene una renta activa");
        }

        // El empleado que registra la renta es el dueño del token JWT
        Employee employee = currentEmployeeService.getCurrentEmployee();

        Rental rental = new Rental();
        rental.setClient(client);
        rental.setVehicle(vehicle);
        rental.setEmployee(employee);
        rental.setStartDate(request.startDate());
        rental.setEstimatedEndDate(request.estimatedEndDate());
        rental.setDailyRate(vehicle.getDailyRate()); // RN-09: tarifa congelada
        rental.setStatus(RentalStatus.ACTIVA);

        // RN-02: el vehículo pasa automáticamente a RENTADO
        vehicle.setStatus(VehicleStatus.RENTADO);
        vehicleRepository.save(vehicle);

        return RentalResponse.from(rentalRepository.save(rental));
    }

    /**
     * Registra la devolución del vehículo y cierra la renta (RN-04, RN-05 y RN-09).
     * RN-04: la renta debe estar ACTIVA (no se devuelve dos veces).
     * RN-03: la fecha real no puede ser anterior a la fecha de inicio.
     * RN-09: total = max(días reales, 1) * tarifa diaria congelada.
     * RN-05: el vehículo vuelve a DISPONIBLE, o a MANTENIMIENTO si se reporta falla.
     */
    @Transactional
    public RentalResponse returnVehicle(Long rentalId, ReturnRequest request) {
        Rental rental = getRental(rentalId);

        // RN-04: no se puede devolver dos veces la misma renta
        if (!rental.isActive()) {
            throw new BusinessRuleException(
                    "La renta con id " + rentalId + " ya fue finalizada; no se puede registrar otra devolución");
        }

        // RN-03: coherencia de fechas
        if (request.actualEndDate().isBefore(rental.getStartDate())) {
            throw new BusinessRuleException(
                    "La fecha real de devolución no puede ser anterior a la fecha de inicio de la renta");
        }

        // RN-09: cálculo del total con mínimo de un día facturable (decisión D1)
        long elapsedDays = ChronoUnit.DAYS.between(rental.getStartDate(), request.actualEndDate());
        long billableDays = Math.max(elapsedDays, 1);
        BigDecimal total = rental.getDailyRate()
                .multiply(BigDecimal.valueOf(billableDays))
                .setScale(2, RoundingMode.HALF_UP);

        rental.setActualEndDate(request.actualEndDate());
        rental.setTotalAmount(total);
        rental.setStatus(RentalStatus.FINALIZADA);
        rental.setReportedFault(request.reportedFault());
        rental.setReturnNotes(request.returnNotes() == null || request.returnNotes().isBlank()
                ? null
                : request.returnNotes().trim());

        // RN-05: el estado del vehículo depende de si se reportó una falla mecánica
        Vehicle vehicle = rental.getVehicle();
        vehicle.setStatus(request.reportedFault()
                ? VehicleStatus.MANTENIMIENTO
                : VehicleStatus.DISPONIBLE);
        vehicleRepository.save(vehicle);

        return RentalResponse.from(rentalRepository.save(rental));
    }

    private Rental getRental(Long id) {
        return rentalRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la renta con id " + id));
    }
}
