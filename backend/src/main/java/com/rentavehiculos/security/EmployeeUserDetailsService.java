package com.rentavehiculos.security;

import com.rentavehiculos.entity.Employee;
import com.rentavehiculos.repository.EmployeeRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Carga un empleado por su número de empleado para Spring Security.
 * Todos los empleados tienen el rol único EMPLOYEE.
 */
@Service
public class EmployeeUserDetailsService implements UserDetailsService {

    private final EmployeeRepository employeeRepository;

    public EmployeeUserDetailsService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String employeeNumber) throws UsernameNotFoundException {
        Employee employee = employeeRepository.findByEmployeeNumber(employeeNumber)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No existe un empleado con el número " + employeeNumber));

        return User.withUsername(employee.getEmployeeNumber())
                .password(employee.getPasswordHash()) // hash BCrypt almacenado en la base de datos
                .roles("EMPLOYEE")                    // rol único del sistema
                .build();
    }
}
