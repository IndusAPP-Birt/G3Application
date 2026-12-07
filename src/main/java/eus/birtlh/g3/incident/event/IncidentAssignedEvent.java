package eus.birtlh.g3.incident.event;

/**
 * Evento publicado al asignar una incidencia por primera vez o al cambiar el técnico responsable.
 *
 * @param incidentId identificador de la incidencia
 * @param maintenanceTechnicianId identificador del técnico que recibe la incidencia
 * @param reassignment indica si se sustituyó al técnico anterior
 */
public record IncidentAssignedEvent(
        long incidentId,
        long maintenanceTechnicianId,
        boolean reassignment
) {
}
