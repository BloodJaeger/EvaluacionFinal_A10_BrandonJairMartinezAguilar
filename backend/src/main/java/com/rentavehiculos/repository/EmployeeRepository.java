package com.rentavehiculos.repository;

import com.rentavehiculos.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Acceso a datos de empleados (repositorio Spring Data JPA).
 */
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /** Busca un empleado por su número de empleado (usuario de login). */
    Optional<Employee> findByEmployeeNumber(String employeeNumber);
}
