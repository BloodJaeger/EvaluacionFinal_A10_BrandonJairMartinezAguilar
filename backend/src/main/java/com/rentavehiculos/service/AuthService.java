package com.rentavehiculos.service;

import com.rentavehiculos.dto.request.LoginRequest;
import com.rentavehiculos.dto.response.EmployeeResponse;
import com.rentavehiculos.dto.response.LoginResponse;
import com.rentavehiculos.entity.Employee;
import com.rentavehiculos.exception.InvalidCredentialsException;
import com.rentavehiculos.repository.EmployeeRepository;
import com.rentavehiculos.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Inicio de sesión de empleados y consulta del empleado autenticado.
 */
@Service
public class AuthService {

    /** Mensaje genérico: no revela si el usuario o la contraseña fueron incorrectos. */
    private static final String INVALID_CREDENTIALS_MESSAGE =
            "El número de empleado o la contraseña son incorrectos";

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CurrentEmployeeService currentEmployeeService;

    public AuthService(EmployeeRepository employeeRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       CurrentEmployeeService currentEmployeeService) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.currentEmployeeService = currentEmployeeService;
    }

    /**
     * Autentica al empleado comparando la contraseña enviada contra el hash
     * BCrypt almacenado y devuelve un token JWT firmado.
     */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String employeeNumber = request.employeeNumber().trim().toUpperCase();

        Employee employee = employeeRepository.findByEmployeeNumber(employeeNumber)
                .orElseThrow(() -> new InvalidCredentialsException(INVALID_CREDENTIALS_MESSAGE));

        if (!passwordEncoder.matches(request.password(), employee.getPasswordHash())) {
            throw new InvalidCredentialsException(INVALID_CREDENTIALS_MESSAGE);
        }

        String token = jwtService.generateToken(employee.getEmployeeNumber());
        return LoginResponse.of(token, jwtService.getExpirationSeconds(), EmployeeResponse.from(employee));
    }

    /** Datos del empleado dueño del token de la petición actual. */
    @Transactional(readOnly = true)
    public EmployeeResponse getAuthenticatedEmployee() {
        return EmployeeResponse.from(currentEmployeeService.getCurrentEmployee());
    }
}
