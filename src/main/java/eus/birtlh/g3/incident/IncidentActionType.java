package eus.birtlh.g3.incident;

/**
 * Tipo de registro en el historial de una incidencia.
 */
public enum IncidentActionType {
    /** Trabajo registrado por el técnico asignado, con prefijo {@code ACT}. */
    WORK_PERFORMED,

    /** Rechazo de una resolución por el inspector responsable, con prefijo {@code REJ}. */
    RESOLUTION_REJECTED
}
