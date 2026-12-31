package eus.birtlh.g3.dashboard.dto.work;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Recuentos de incidencias asignadas al técnico que todavía requieren trabajo.
 *
 * @param assignedIncidents                     incidencias asignadas que todavía no se han iniciado
 * @param inProgressIncidents                   incidencias en curso
 * @param incidentsAwaitingActionAfterRejection incidencias en curso sin una actuación de tipo {@code WORK_PERFORMED}
 *                                              posterior al último rechazo de la resolución
 */
public record TechnicianWorkResponse(
        @Schema(
                description = "Incidencias asignadas que todavía no se han iniciado (ASSIGNED).",
                example = "1"
        )
        long assignedIncidents,

        @Schema(
                description = "Incidencias en curso (IN_PROGRESS).",
                example = "2"
        )
        long inProgressIncidents,

        @Schema(
                description = "Incidencias en curso que siguen sin una actuación posterior al rechazo de la resolución.",
                example = "1"
        )
        long incidentsAwaitingActionAfterRejection
) {
}
