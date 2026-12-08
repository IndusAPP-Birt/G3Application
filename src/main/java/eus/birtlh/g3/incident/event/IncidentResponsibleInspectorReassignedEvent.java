package eus.birtlh.g3.incident.event;

/**
 * Evento publicado al cambiar el inspector responsable de una incidencia.
 *
 * @param incidentId identificador de la incidencia
 * @param inspectorId identificador del nuevo inspector responsable
 */
public record IncidentResponsibleInspectorReassignedEvent(
        long incidentId,
        long inspectorId
) {
}
