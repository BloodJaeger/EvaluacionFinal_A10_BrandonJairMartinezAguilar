package com.rentavehiculos.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

/**
 * Responder 401 en formato JSON (el mismo ApiErrorResponse del resto de la API)
 * cuando se accede a un recurso protegido sin un token JWT válido.
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        // Se construye el JSON manualmente para no depender del ObjectMapper aquí
        String safePath = request.getRequestURI().replace("\"", "");
        String body = """
                {
                  "timestamp": "%s",
                  "status": 401,
                  "error": "No autorizado",
                  "message": "Debes iniciar sesión y enviar un token JWT válido para acceder a este recurso",
                  "path": "%s"
                }
                """.formatted(Instant.now(), safePath);

        response.getWriter().write(body);
    }
}
