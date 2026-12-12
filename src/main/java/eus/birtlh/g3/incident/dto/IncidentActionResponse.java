package eus.birtlh.g3.incident.dto;

import eus.birtlh.g3.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

/**
 * Datos de una actuación registrada en una incidencia.
 *
 * @param id                    ID de la actuación
 * @param incidentActionCode    código funcional único e inmutable de la actuación
 * @param incidentId            ID de la incidencia a la que pertenece
 * @param workPerformed         descripción del trabajo realizado
 * @param performedByTechnician técnico que registró la actuación
 * @param createdAt             instante de registro de la actuación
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
