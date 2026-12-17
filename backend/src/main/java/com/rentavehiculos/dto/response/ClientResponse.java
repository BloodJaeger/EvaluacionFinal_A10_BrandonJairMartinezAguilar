package com.rentavehiculos.dto.response;

import com.rentavehiculos.entity.Client;

import java.time.LocalDate;

/**
 * Datos de un cliente expuestos por la API.
 */
public record ClientResponse(
        Long id,
        String fullName,
        String address,
        LocalDate birthDate,
        String phone
) {

    public static ClientResponse from(Client client) {
        return new ClientResponse(
                client.getId(),
                client.getFullName(),
                client.getAddress(),
                client.getBirthDate(),
                client.getPhone()
        );
    }
}
