package com.rentavehiculos.repository;

import com.rentavehiculos.entity.Rental;
import com.rentavehiculos.entity.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos de rentas.
 * Las consultas usan JOIN FETCH para traer cliente, vehículo, categoría y
 * empleado en una sola consulta (open-in-view está desactivado).
 */
public interface RentalRepository extends JpaRepository<Rental, Long> {

    String DETAILED_SELECT = "SELECT r FROM Rental r "
            + "JOIN FETCH r.client "
            + "JOIN FETCH r.employee "
            + "JOIN FETCH r.vehicle v "
            + "JOIN FETCH v.category ";

    /** Todas las rentas (activas e históricas), más recientes primero. */
    @Query(DETAILED_SELECT + "ORDER BY r.startDate DESC, r.id DESC")
    List<Rental> findAllDetailed();

    /** Rentas filtradas por estado, más recientes primero. */
    @Query(DETAILED_SELECT + "WHERE r.status = :status ORDER BY r.startDate DESC, r.id DESC")
    List<Rental> findByStatusDetailed(@Param("status") RentalStatus status);

    /** Detalle de una renta por id. */
    @Query(DETAILED_SELECT + "WHERE r.id = :id")
    Optional<Rental> findDetailedById(@Param("id") Long id);

    /** Regla RN-01: un vehículo no puede tener más de una renta activa. */
    boolean existsByVehicleIdAndStatus(Long vehicleId, RentalStatus status);

    /** Regla D2: no se elimina un cliente con rentas registradas. */
    boolean existsByClientId(Long clientId);

    /** Regla D2: no se elimina un vehículo con rentas registradas. */
    boolean existsByVehicleId(Long vehicleId);
}
