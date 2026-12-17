package com.rentavehiculos;

import com.rentavehiculos.config.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Punto de entrada del backend del Sistema de Renta de Vehículos.
 */
@SpringBootApplication
@EnableConfigurationProperties(JwtProperties.class)
public class RentalVehiclesApplication {

    public static void main(String[] args) {
        SpringApplication.run(RentalVehiclesApplication.class, args);
    }
}
