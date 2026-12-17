package com.rentavehiculos.security;

import com.rentavehiculos.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * Genera y valida los tokens JWT firmados con HMAC-SHA256.
 * El "subject" del token es el número de empleado (usuario de login).
 */
@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationSeconds;

    public JwtService(JwtProperties properties) {
        // La clave debe tener al menos 32 bytes (256 bits) para HS256
        this.signingKey = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
        this.expirationSeconds = properties.expirationHours() * 3600L;
    }

    /** Crea un token nuevo para el empleado indicado. */
    public String generateToken(String employeeNumber) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(employeeNumber)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(expirationSeconds)))
                .signWith(signingKey)
                .compact();
    }

    /** Extrae el número de empleado (subject) de un token. */
    public String extractEmployeeNumber(String token) {
        return parseClaims(token).getSubject();
    }

    /** Devuelve true solo si la firma es válida y el token no ha expirado. */
    public boolean isTokenValid(String token) {
        try {
            Claims claims = parseClaims(token);
            return claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    /** Vigencia configurada del token, en segundos (se informa en la respuesta del login). */
    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
