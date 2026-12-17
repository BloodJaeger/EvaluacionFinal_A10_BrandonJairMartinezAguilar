package com.rentavehiculos.service;

import com.rentavehiculos.dto.request.LoginRequest;
import com.rentavehiculos.dto.response.LoginResponse;
import com.rentavehiculos.entity.Employee;
import com.rentavehiculos.exception.InvalidCredentialsException;
import com.rentavehiculos.repository.EmployeeRepository;
import com.rentavehiculos.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del inicio de sesión.
 * Se usa un BCryptPasswordEncoder real para verificar la comparación de hashes.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService: inicio de sesión de empleados")
class AuthServiceTest {

    private static final String RAW_PASSWORD = "Empleado123*";

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private CurrentEmployeeService currentEmployeeService;

    private AuthService authService;
    private Employee employee;

    @BeforeEach
    void setUp() {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        authService = new AuthService(employeeRepository, passwordEncoder, jwtService, currentEmployeeService);

        employee = new Employee();
        employee.setId(1L);
        employee.setEmployeeNumber("EMP001");
        employee.setFullName("María Fernanda Torres Vega");
        employee.setPasswordHash(passwordEncoder.encode(RAW_PASSWORD));
        employee.setBirthDate(LocalDate.of(1990, 5, 14));
        employee.setPhone("0991112233");
    }

    @Test
    @DisplayName("Devuelve token y datos del empleado cuando las credenciales son correctas")
    void login_shouldReturnTokenWhenCredentialsAreValid() {
        when(employeeRepository.findByEmployeeNumber("EMP001")).thenReturn(Optional.of(employee));
        when(jwtService.generateToken("EMP001")).thenReturn("token.jwt.simulado");
        when(jwtService.getExpirationSeconds()).thenReturn(28800L);

        LoginResponse response = authService.login(new LoginRequest("emp001", RAW_PASSWORD));

        assertThat(response.token()).isEqualTo("token.jwt.simulado");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.expiresInSeconds()).isEqualTo(28800L);
        assertThat(response.employee().employeeNumber()).isEqualTo("EMP001");
    }

    @Test
    @DisplayName("Rechaza el login si la contraseña no coincide con el hash BCrypt")
    void login_shouldFailWhenPasswordIsWrong() {
        when(employeeRepository.findByEmployeeNumber("EMP001")).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> authService.login(new LoginRequest("EMP001", "otra-clave")))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessageContaining("incorrectos");
    }

    @Test
    @DisplayName("Rechaza el login si el número de empleado no existe")
    void login_shouldFailWhenEmployeeDoesNotExist() {
        when(employeeRepository.findByEmployeeNumber("EMP999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("EMP999", RAW_PASSWORD)))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessageContaining("incorrectos");
    }
}
