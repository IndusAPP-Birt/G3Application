package eus.birtlh.g3.incident.event;

/**
 * Evento publicado al asignar o reasignar una incidencia a un técnico de mantenimiento.
 *
 * @param incidentId              ID de la incidencia
 * @param maintenanceTechnicianId ID del técnico que recibe la incidencia
 * @param assignedByInspectorId   ID del inspector que asignó o reasignó al técnico
 * @param reassignment            indica si se sustituyó al técnico anterior
 */
public record IncidentAssignedEvent(
        long incidentId,
        long maintenanceTechnicianId,
        long assignedByInspectorId,
        boolean reassignment
) {
}
