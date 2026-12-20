package eus.birtlh.g3.incident.event;

/**
 * Informa de que el inspector responsable ha rechazado la resolución de una incidencia.
 *
 * @param incidentCode        código funcional de la incidencia
 * @param rejectionActionCode código funcional REJ de la entrada del historial
 * @param technicianId        ID del técnico que sigue asignado
 * @param reason              motivo del rechazo
 */
public record IncidentResolutionRejectedEvent(
        String incidentCode,
        String rejectionActionCode,
        Long technicianId,
        String reason
) {
}
