package eus.birtlh.g3.incident;

/**
 * Niveles de gravedad que se pueden asignar al comunicar una incidencia.
 * El nombre de cada constante se almacena en la base de datos y se devuelve como código
 * en el catálogo de niveles de gravedad de la API.
 */
public enum IncidentSeverity {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}
