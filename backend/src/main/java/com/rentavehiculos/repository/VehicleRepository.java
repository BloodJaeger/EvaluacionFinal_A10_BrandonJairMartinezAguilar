package com.rentavehiculos.repository;

import com.rentavehiculos.entity.Vehicle;
import com.rentavehiculos.entity.VehicleStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos de la flotilla de vehículos.
 * Se carga la categoría con JOIN FETCH porque open-in-view está desactivado.
 */
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    @EntityGraph(attributePaths = "category")
    List<Vehicle> findAllByOrderByPlateAsc();

    @EntityGraph(attributePaths = "category")
    List<Vehicle> findByStatusOrderByPlateAsc(VehicleStatus status);

    @EntityGraph(attributePaths = "category")
    List<Vehicle> findByCategoryIdOrderByPlateAsc(Long categoryId);

    @Query("SELECT v FROM Vehicle v JOIN FETCH v.category WHERE v.id = :id")
    Optional<Vehicle> findDetailedById(@Param("id") Long id);

    /** Valida que la placa no exista (alta y edición). */
    boolean existsByPlate(String plate);

    /** Valida que la placa no exista en OTRO vehículo (edición). */
    boolean existsByPlateAndIdNot(String plate, Long id);

    /** Indica si la categoría tiene vehículos asociados (bloquea borrar categorías en uso). */
    boolean existsByCategoryId(Long categoryId);
}
