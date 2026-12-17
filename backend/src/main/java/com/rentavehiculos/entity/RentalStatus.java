package com.rentavehiculos.entity;

/**
 * Estado del ciclo de vida de una renta.
 */
public enum RentalStatus {

    /** Renta en curso: el vehículo está RENTADO y aún no hay fecha real ni total. */
    ACTIVA,

    /** Renta cerrada tras registrar la devolución: tiene fecha real y total calculado. */
    FINALIZADA
}
