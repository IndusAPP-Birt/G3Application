package eus.birtlh.g3.incident;

/**
 * Estados por los que pasa una incidencia desde que se comunica hasta que se cierra.
 * El nombre de cada constante se almacena en la base de datos y se devuelve como código
 * en el catálogo de estados de la API.
 */
public enum IncidentStatus {
    OPEN,
    ASSIGNED,
    IN_PROGRESS,
    RESOLVED,
    CLOSED
}
