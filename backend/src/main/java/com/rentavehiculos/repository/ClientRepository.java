package com.rentavehiculos.repository;

import com.rentavehiculos.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acceso a datos de clientes (repositorio Spring Data JPA).
 */
public interface ClientRepository extends JpaRepository<Client, Long> {

    /** Lista todos los clientes ordenados por nombre. */
    List<Client> findAllByOrderByFullNameAsc();

    /** Búsqueda simple de clientes por coincidencia parcial del nombre. */
    List<Client> findByFullNameContainingIgnoreCaseOrderByFullNameAsc(String fullName);
}
