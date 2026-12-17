package com.rentavehiculos.controller;

import com.rentavehiculos.dto.request.LoginRequest;
import com.rentavehiculos.dto.response.EmployeeResponse;
import com.rentavehiculos.dto.response.LoginResponse;
import com.rentavehiculos.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints de autenticación.
 * POST /api/auth/login es el único endpoint público de la API.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** Inicia sesión con número de empleado + contraseña y devuelve un token JWT. */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /** Devuelve los datos del empleado autenticado (dueño del token). */
    @GetMapping("/me")
    public ResponseEntity<EmployeeResponse> me() {
        return ResponseEntity.ok(authService.getAuthenticatedEmployee());
    }
}
