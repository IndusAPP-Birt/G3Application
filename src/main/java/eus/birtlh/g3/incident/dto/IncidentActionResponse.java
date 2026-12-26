package eus.birtlh.g3.incident.dto;

import eus.birtlh.g3.incident.IncidentActionType;
import eus.birtlh.g3.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

/**
 * Datos de una entrada del historial de una incidencia.
 *
 * @param id                    ID de la entrada
 * @param incidentActionCode    código funcional único con prefijo ACT o REJ
 * @param incidentId            ID de la incidencia a la que pertenece
 * @param workPerformed         descripción del trabajo realizado o motivo del rechazo
 * @param performedByTechnician técnico que registró el trabajo, nulo para un rechazo
 * @param createdAt             instante de registro del trabajo o del rechazo
 * @param type                  tipo de entrada, trabajo realizado o rechazo de resolución
 * @param recordedBy            técnico o inspector que registró la entrada
 */
public record IncidentActionResponse(
        long id,
        @Schema(
                description = """
                        Código funcional único. Tiene el prefijo ACT para trabajo realizado o REJ para un rechazo,
                        seguido de siete dígitos.
                        """,
                example = "ACT0000001"
        )
        String incidentActionCode,
        long incidentId,
        @Schema(
                description = """
                        Trabajo realizado si el tipo es WORK_PERFORMED o motivo del rechazo si es RESOLUTION_REJECTED.
                        """
        )
        String workPerformed,
        @Schema(
                description = "Técnico que registró el trabajo. Es nulo si el tipo es RESOLUTION_REJECTED.",
                types = {"object", "null"}
        )
        UserResponse performedByTechnician,
        Instant createdAt,
        @Schema(
                description = "Tipo de entrada del historial."
        )
        IncidentActionType type,
        @Schema(
                description = "Técnico que registró el trabajo o inspector que rechazó la resolución."
        )
        UserResponse recordedBy
) {
}
