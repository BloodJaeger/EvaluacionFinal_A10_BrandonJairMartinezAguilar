package com.rentavehiculos.entity;

/**
 * Estado de un vehículo dentro de la flotilla.
 * Solo un vehículo DISPONIBLE puede asignarse a una nueva renta.
 */
public enum VehicleStatus {

    /** Listo para rentarse. */
    DISPONIBLE,

    /** Tiene una renta activa; no puede rentarse de nuevo. */
    RENTADO,

    /** En taller o con fallas mecánicas; no puede rentarse. */
    MANTENIMIENTO
}
