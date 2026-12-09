package eus.birtlh.g3.incident;

/**
 * Estados por los que pasa una incidencia desde que se comunica hasta que se cierra.
 * El nombre de cada constante es el código que devuelve la API en el catálogo de estados.
 */
public enum IncidentStatus {
    OPEN,
    ASSIGNED,
    IN_PROGRESS,
    RESOLVED,
    CLOSED
}
