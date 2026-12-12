package eus.birtlh.g3.incident;

/**
 * Niveles de gravedad que se pueden asignar al comunicar una incidencia.
 * El nombre de cada constante es el código que devuelve la API en el catálogo de niveles de gravedad.
 */
public enum IncidentSeverity {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}
