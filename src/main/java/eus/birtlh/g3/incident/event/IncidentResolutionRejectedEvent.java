package eus.birtlh.g3.incident.event;

/**
 * Informa de que el inspector responsable ha rechazado la resolución de una incidencia.
 *
 * @param incidentCode código funcional de la incidencia
 * @param technicianId ID del técnico que sigue asignado
 * @param reason       motivo del rechazo
 */
public record IncidentResolutionRejectedEvent(
        String incidentCode,
        Long technicianId,
        String reason
) {
}
