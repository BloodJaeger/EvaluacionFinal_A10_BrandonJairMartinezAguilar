package com.rentavehiculos.security;

import com.rentavehiculos.config.JwtProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas unitarias del servicio de JWT (sin contexto de Spring).
 */
@DisplayName("JwtService: generación y validación de tokens")
class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        // Secreto de prueba de más de 32 caracteres (requisito de HS256)
        JwtProperties properties = new JwtProperties(
                "clave-de-prueba-para-el-examen-final-renta-vehiculos-2026", 8);
        jwtService = new JwtService(properties);
    }

    @Test
    @DisplayName("Genera un token válido con el número de empleado como subject")
    void generateToken_shouldProduceValidTokenWithEmployeeNumber() {
        String token = jwtService.generateToken("EMP001");

        assertThat(token).isNotBlank();
        assertThat(jwtService.isTokenValid(token)).isTrue();
        assertThat(jwtService.extractEmployeeNumber(token)).isEqualTo("EMP001");
    }

    @Test
    @DisplayName("Rechaza tokens con formato inválido o firma alterada")
    void isTokenValid_shouldReturnFalseForInvalidTokens() {
        String token = jwtService.generateToken("EMP001");
        String tamperedToken = token.substring(0, token.length() - 2) + "xx";

        assertThat(jwtService.isTokenValid("esto.no.es.un.jwt")).isFalse();
        assertThat(jwtService.isTokenValid(tamperedToken)).isFalse();
        assertThat(jwtService.isTokenValid("")).isFalse();
    }

    @Test
    @DisplayName("Expone la vigencia configurada en segundos")
    void getExpirationSeconds_shouldReturnConfiguredHoursInSeconds() {
        assertThat(jwtService.getExpirationSeconds()).isEqualTo(8 * 3600L);
    }
}
