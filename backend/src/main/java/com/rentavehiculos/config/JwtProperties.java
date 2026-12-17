package com.rentavehiculos.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propiedades de configuración del JWT (prefijo "jwt" en application.yml).
 *
 * @param secret          clave HMAC para firmar/verificar los tokens (mínimo 32 caracteres)
 * @param expirationHours horas de vigencia del token
 */
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(String secret, long expirationHours) {
}
