package eus.birtlh.g3.preventive;

/**
 * Define los estados de un preventivo, desde su generación hasta su finalización.
 */
public enum PreventiveStatus {
    /** Pendiente de asignar un inspector. */
    PENDING,

    /** Asignado a un inspector, pendiente de inicio. */
    ASSIGNED,

    /** En ejecución por el inspector asignado. */
    IN_PROGRESS,

    /** Finalizado con el trabajo realizado registrado. */
    COMPLETED
}
