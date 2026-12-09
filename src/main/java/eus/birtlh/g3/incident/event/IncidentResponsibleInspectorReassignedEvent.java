package eus.birtlh.g3.incident.event;

/**
 * Evento publicado al cambiar el inspector responsable de una incidencia.
 *
 * @param incidentId                  ID de la incidencia
 * @param inspectorId                 ID del nuevo inspector responsable
 * @param reassignedByAdministratorId ID del administrador que realizó el traspaso
 */
public record IncidentResponsibleInspectorReassignedEvent(
        long incidentId,
        long inspectorId,
        long reassignedByAdministratorId
) {
}
