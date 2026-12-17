package com.rentavehiculos.dto.response;

import com.rentavehiculos.entity.Employee;

import java.time.LocalDate;

/**
 * Datos públicos de un empleado (nunca incluye el hash de la contraseña).
 */
public record EmployeeResponse(
        Long id,
        String employeeNumber,
        String fullName,
        LocalDate birthDate,
        String phone
) {

    public static EmployeeResponse from(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getEmployeeNumber(),
                employee.getFullName(),
                employee.getBirthDate(),
                employee.getPhone()
        );
    }
}
