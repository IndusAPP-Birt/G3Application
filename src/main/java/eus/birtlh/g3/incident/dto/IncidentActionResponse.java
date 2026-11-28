package eus.birtlh.g3.incident.dto;

import eus.birtlh.g3.user.dto.UserResponse;

import java.time.Instant;

/**
 * Datos públicos de una actuación registrada durante la reparación de una incidencia.
 *
 * @param id identificador único de la actuación
 * @param incidentId identificador de la incidencia a la que pertenece
 * @param workPerformed trabajo realizado por el técnico
 * @param performedByTechnician técnico que registró la actuación
 * @param createdAt fecha de registro de la actuación
 */
public record IncidentActionResponse(
        long id,
        long incidentId,
        String workPerformed,
        UserResponse performedByTechnician,
        Instant createdAt
) {
}
