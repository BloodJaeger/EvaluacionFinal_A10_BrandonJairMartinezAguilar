package com.rentavehiculos.service;

import com.rentavehiculos.dto.request.RentalRequest;
import com.rentavehiculos.dto.request.ReturnRequest;
import com.rentavehiculos.dto.response.RentalResponse;
import com.rentavehiculos.entity.CategoryCode;
import com.rentavehiculos.entity.Client;
import com.rentavehiculos.entity.Employee;
import com.rentavehiculos.entity.Rental;
import com.rentavehiculos.entity.RentalStatus;
import com.rentavehiculos.entity.Vehicle;
import com.rentavehiculos.entity.VehicleCategory;
import com.rentavehiculos.entity.VehicleStatus;
import com.rentavehiculos.exception.BusinessRuleException;
import com.rentavehiculos.exception.ResourceNotFoundException;
import com.rentavehiculos.repository.ClientRepository;
import com.rentavehiculos.repository.RentalRepository;
import com.rentavehiculos.repository.VehicleRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del servicio de rentas (sin base de datos: repositorios simulados).
 * Cubren las reglas de negocio críticas: disponibilidad del vehículo, cambio de
 * estados al rentar/devolver y cálculo del total.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RentalService: reglas de negocio de rentas y devoluciones")
class RentalServiceTest {

    private static final LocalDate START = LocalDate.of(2026, 3, 1);

    @Mock
    private RentalRepository rentalRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private CurrentEmployeeService currentEmployeeService;

    @InjectMocks
    private RentalService rentalService;

    // ------------------------------------------------------------------
    // create() : registro de una renta
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Registra la renta: congela la tarifa, queda ACTIVA y el vehículo pasa a RENTADO")
    void create_shouldRegisterRentalAndMarkVehicleAsRented() {
        Vehicle vehicle = givenVehicle(5L, new BigDecimal("28.00"), VehicleStatus.DISPONIBLE);
        givenClient(10L);
        givenCurrentEmployee();
        givenSavesReturnArgument();

        RentalResponse response = rentalService.create(
                new RentalRequest(10L, 5L, START, START.plusDays(3)));

        assertThat(response.status()).isEqualTo(RentalStatus.ACTIVA);
        assertThat(response.dailyRate()).isEqualByComparingTo("28.00"); // tarifa congelada (RN-09)
        assertThat(response.totalAmount()).isNull();                     // aún no hay devolución
        assertThat(response.actualEndDate()).isNull();
        assertThat(response.employee().employeeNumber()).isEqualTo("EMP001");
        assertThat(vehicle.getStatus()).isEqualTo(VehicleStatus.RENTADO); // RN-02
        verify(vehicleRepository).save(vehicle);
        verify(rentalRepository).save(any(Rental.class));
    }

    @Test
    @DisplayName("Rechaza la renta si el vehículo está RENTADO (RN-01)")
    void create_shouldRejectWhenVehicleIsRented() {
        givenVehicle(5L, new BigDecimal("45.00"), VehicleStatus.RENTADO);
        givenClient(10L);

        assertThatThrownBy(() -> rentalService.create(new RentalRequest(10L, 5L, START, START.plusDays(3))))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("no está disponible")
                .hasMessageContaining("RENTADO");

        verify(vehicleRepository, never()).save(any());
        verify(rentalRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rechaza la renta si el vehículo está en MANTENIMIENTO (falla mecánica)")
    void create_shouldRejectWhenVehicleIsUnderMaintenance() {
        givenVehicle(5L, new BigDecimal("27.00"), VehicleStatus.MANTENIMIENTO);
        givenClient(10L);

        assertThatThrownBy(() -> rentalService.create(new RentalRequest(10L, 5L, START, START.plusDays(3))))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("no está disponible")
                .hasMessageContaining("MANTENIMIENTO");

        verify(vehicleRepository, never()).save(any());
        verify(rentalRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rechaza la renta si la fecha estimada de fin no es posterior a la de inicio (RN-03)")
    void create_shouldRejectWhenEstimatedEndDateIsNotAfterStartDate() {
        givenVehicle(5L, new BigDecimal("28.00"), VehicleStatus.DISPONIBLE);
        givenClient(10L);

        assertThatThrownBy(() -> rentalService.create(new RentalRequest(10L, 5L, START, START)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("posterior a la fecha de inicio");

        verify(rentalRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rechaza la renta si el vehículo ya tiene otra renta activa (RN-01)")
    void create_shouldRejectWhenVehicleAlreadyHasAnActiveRental() {
        givenVehicle(5L, new BigDecimal("28.00"), VehicleStatus.DISPONIBLE);
        givenClient(10L);
        when(rentalRepository.existsByVehicleIdAndStatus(5L, RentalStatus.ACTIVA)).thenReturn(true);

        assertThatThrownBy(() -> rentalService.create(new RentalRequest(10L, 5L, START, START.plusDays(3))))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("ya tiene una renta activa");

        verify(vehicleRepository, never()).save(any());
        verify(rentalRepository, never()).save(any());
    }

    @Test
    @DisplayName("Lanza 404 si el vehículo no existe")
    void create_shouldFailWhenVehicleDoesNotExist() {
        givenClient(10L);
        when(vehicleRepository.findDetailedById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalService.create(new RentalRequest(10L, 5L, START, START.plusDays(3))))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("vehículo");

        verify(rentalRepository, never()).save(any());
    }

    @Test
    @DisplayName("Lanza 404 si el cliente no existe")
    void create_shouldFailWhenClientDoesNotExist() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalService.create(new RentalRequest(99L, 5L, START, START.plusDays(3))))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("cliente");

        verify(rentalRepository, never()).save(any());
    }

    // ------------------------------------------------------------------
    // returnVehicle() : devolución y cierre de la renta
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Devuelve sin falla: total = días × tarifa, renta FINALIZADA y vehículo DISPONIBLE")
    void returnVehicle_shouldCloseRentalAndReleaseVehicle() {
        Vehicle vehicle = buildVehicle(7L, "ABC-1234", new BigDecimal("28.00"), VehicleStatus.RENTADO);
        Rental rental = buildRental(1L, vehicle, new BigDecimal("28.00"), START, RentalStatus.ACTIVA);
        when(rentalRepository.findDetailedById(1L)).thenReturn(Optional.of(rental));
        givenSavesReturnArgument();

        RentalResponse response = rentalService.returnVehicle(1L,
                new ReturnRequest(LocalDate.of(2026, 3, 6), false, "Sin novedades"));

        assertThat(response.status()).isEqualTo(RentalStatus.FINALIZADA);      // RN-04
        assertThat(response.actualEndDate()).isEqualTo(LocalDate.of(2026, 3, 6));
        assertThat(response.totalAmount()).isEqualByComparingTo("140.00");     // 5 días × 28.00 (RN-09)
        assertThat(response.reportedFault()).isFalse();
        assertThat(response.returnNotes()).isEqualTo("Sin novedades");
        assertThat(vehicle.getStatus()).isEqualTo(VehicleStatus.DISPONIBLE);   // RN-05
        verify(vehicleRepository).save(vehicle);
    }

    @Test
    @DisplayName("Devuelve con falla: el vehículo pasa a MANTENIMIENTO (RN-05)")
    void returnVehicle_shouldSendVehicleToMaintenanceWhenFaultReported() {
        Vehicle vehicle = buildVehicle(7L, "ABC-1234", new BigDecimal("65.00"), VehicleStatus.RENTADO);
        Rental rental = buildRental(2L, vehicle, new BigDecimal("65.00"), START, RentalStatus.ACTIVA);
        when(rentalRepository.findDetailedById(2L)).thenReturn(Optional.of(rental));
        givenSavesReturnArgument();

        RentalResponse response = rentalService.returnVehicle(2L,
                new ReturnRequest(LocalDate.of(2026, 3, 4), true, "Ruido en el motor"));

        assertThat(response.status()).isEqualTo(RentalStatus.FINALIZADA);
        assertThat(response.reportedFault()).isTrue();
        assertThat(response.totalAmount()).isEqualByComparingTo("195.00"); // 3 días × 65.00
        assertThat(vehicle.getStatus()).isEqualTo(VehicleStatus.MANTENIMIENTO);
    }

    @Test
    @DisplayName("Cobra al menos un día aunque la devolución sea el mismo día del inicio (decisión D1)")
    void returnVehicle_shouldChargeAtLeastOneDay() {
        Vehicle vehicle = buildVehicle(7L, "ABC-1234", new BigDecimal("28.00"), VehicleStatus.RENTADO);
        Rental rental = buildRental(3L, vehicle, new BigDecimal("28.00"), START, RentalStatus.ACTIVA);
        when(rentalRepository.findDetailedById(3L)).thenReturn(Optional.of(rental));
        givenSavesReturnArgument();

        // 0 días transcurridos -> se factura 1 día
        RentalResponse response = rentalService.returnVehicle(3L,
                new ReturnRequest(START, false, null));

        assertThat(response.totalAmount()).isEqualByComparingTo("28.00");
        assertThat(response.returnNotes()).isNull(); // notas vacías se guardan como null
    }

    @Test
    @DisplayName("Rechaza una segunda devolución sobre una renta ya FINALIZADA (RN-04)")
    void returnVehicle_shouldRejectWhenRentalIsAlreadyFinished() {
        Vehicle vehicle = buildVehicle(7L, "ABC-1234", new BigDecimal("28.00"), VehicleStatus.DISPONIBLE);
        Rental rental = buildRental(4L, vehicle, new BigDecimal("28.00"), START, RentalStatus.FINALIZADA);
        when(rentalRepository.findDetailedById(4L)).thenReturn(Optional.of(rental));

        assertThatThrownBy(() -> rentalService.returnVehicle(4L,
                new ReturnRequest(LocalDate.of(2026, 3, 2), false, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("ya fue finalizada");

        verify(rentalRepository, never()).save(any());
        verify(vehicleRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rechaza la devolución si la fecha real es anterior al inicio de la renta (RN-03)")
    void returnVehicle_shouldRejectWhenActualEndDateIsBeforeStartDate() {
        Vehicle vehicle = buildVehicle(7L, "ABC-1234", new BigDecimal("28.00"), VehicleStatus.RENTADO);
        Rental rental = buildRental(5L, vehicle, new BigDecimal("28.00"), START, RentalStatus.ACTIVA);
        when(rentalRepository.findDetailedById(5L)).thenReturn(Optional.of(rental));

        assertThatThrownBy(() -> rentalService.returnVehicle(5L,
                new ReturnRequest(START.minusDays(1), false, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("anterior a la fecha de inicio");

        verify(rentalRepository, never()).save(any());
    }

    @Test
    @DisplayName("Lanza 404 si la renta no existe")
    void returnVehicle_shouldFailWhenRentalDoesNotExist() {
        when(rentalRepository.findDetailedById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalService.returnVehicle(99L,
                new ReturnRequest(START, false, null)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("renta");
    }

    // ------------------------------------------------------------------
    // Datos y stubs de apoyo
    // ------------------------------------------------------------------

    private Vehicle givenVehicle(Long id, BigDecimal dailyRate, VehicleStatus status) {
        Vehicle vehicle = buildVehicle(id, "ABC-1234", dailyRate, status);
        when(vehicleRepository.findDetailedById(id)).thenReturn(Optional.of(vehicle));
        return vehicle;
    }

    private void givenClient(Long id) {
        when(clientRepository.findById(id)).thenReturn(Optional.of(buildClient(id)));
    }

    private void givenCurrentEmployee() {
        when(currentEmployeeService.getCurrentEmployee()).thenReturn(buildEmployee());
    }

    /** Simula el "save" de JPA devolviendo la misma entidad recibida. */
    private void givenSavesReturnArgument() {
        when(rentalRepository.save(any(Rental.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private Vehicle buildVehicle(Long id, String plate, BigDecimal dailyRate, VehicleStatus status) {
        VehicleCategory category = new VehicleCategory();
        category.setId(1L);
        category.setCode(CategoryCode.SEDAN);
        category.setName("Sedán");
        category.setBaseDailyRate(new BigDecimal("40.00"));

        Vehicle vehicle = new Vehicle();
        vehicle.setId(id);
        vehicle.setPlate(plate);
        vehicle.setModel("Toyota Corolla 2024");
        vehicle.setCharacteristics("Automático, 5 pasajeros, aire acondicionado");
        vehicle.setDailyRate(dailyRate);
        vehicle.setStatus(status);
        vehicle.setCategory(category);
        return vehicle;
    }

    private Client buildClient(Long id) {
        Client client = new Client();
        client.setId(id);
        client.setFullName("Juan Carlos Pérez Morales");
        client.setAddress("Av. Las Américas 123, Guayaquil");
        client.setBirthDate(LocalDate.of(1985, 4, 12));
        client.setPhone("0991234567");
        return client;
    }

    private Employee buildEmployee() {
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setEmployeeNumber("EMP001");
        employee.setFullName("María Fernanda Torres Vega");
        employee.setBirthDate(LocalDate.of(1990, 5, 14));
        employee.setPhone("0991112233");
        return employee;
    }

    private Rental buildRental(Long id, Vehicle vehicle, BigDecimal dailyRate,
                               LocalDate startDate, RentalStatus status) {
        Rental rental = new Rental();
        rental.setId(id);
        rental.setClient(buildClient(10L));
        rental.setVehicle(vehicle);
        rental.setEmployee(buildEmployee());
        rental.setStartDate(startDate);
        rental.setEstimatedEndDate(startDate.plusDays(3));
        rental.setDailyRate(dailyRate);
        rental.setStatus(status);
        return rental;
    }
}
