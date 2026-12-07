package eus.birtlh.g3.incident.dto;

import eus.birtlh.g3.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

/**
 * Datos públicos de una actuación registrada durante la reparación de una incidencia.
 *
 * @param id identificador único de la actuación
 * @param incidentActionCode código funcional único e inmutable de la actuación
 * @param incidentId identificador de la incidencia a la que pertenece
 * @param workPerformed trabajo realizado por el técnico
 * @param performedByTechnician técnico que registró la actuación
 * @param createdAt fecha de registro de la actuación
 */
public record IncidentActionResponse(
        long id,
        @Schema(
                description = "Código funcional único e inmutable generado al registrar la actuación.",
                example = "ACT0000001"
        )
        String incidentActionCode,
        long incidentId,
        String workPerformed,
        UserResponse performedByTechnician,
        Instant createdAt
) {
}
