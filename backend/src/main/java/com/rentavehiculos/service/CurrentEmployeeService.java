package com.rentavehiculos.service;

import com.rentavehiculos.entity.Employee;
import com.rentavehiculos.exception.InvalidCredentialsException;
import com.rentavehiculos.repository.EmployeeRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Obtiene el empleado autenticado de la petición actual a partir del token JWT
 * (el filtro JWT guarda su número de empleado en el SecurityContext).
 * Se usa para registrar quién realiza cada renta y para el endpoint /api/auth/me.
 */
@Service
public class CurrentEmployeeService {

    private final EmployeeRepository employeeRepository;

    public CurrentEmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public Employee getCurrentEmployee() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new InvalidCredentialsException("No hay un empleado autenticado en la petición");
        }

        String employeeNumber = authentication.getName();
        return employeeRepository.findByEmployeeNumber(employeeNumber)
                .orElseThrow(() -> new InvalidCredentialsException(
                        "El empleado autenticado ya no existe en el sistema"));
    }
}
