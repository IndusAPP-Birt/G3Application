package eus.birtlh.g3.dashboard.dto.summary;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Recuentos de incidencias en cada estado.
 *
 * @param open       incidencias pendientes de asignar un técnico
 * @param assigned   incidencias asignadas cuyo trabajo todavía no se ha iniciado
 * @param inProgress incidencias en curso
 * @param resolved   incidencias resueltas pendientes de revisión
 * @param closed     incidencias cerradas
 */
public record IncidentsByStatusResponse(
        @Schema(
                description = "Número de incidencias pendientes de asignar un técnico (OPEN).",
                example = "0"
        )
        long open,

        @Schema(
                description = "Número de incidencias asignadas cuyo trabajo todavía no se ha iniciado (ASSIGNED).",
                example = "0"
        )
        long assigned,

        @Schema(
                description = "Número de incidencias en curso (IN_PROGRESS).", example = "0"
        )
        long inProgress,

        @Schema(
                description = "Número de incidencias resueltas pendientes de revisión (RESOLVED).",
                example = "0"
        )
        long resolved,

        @Schema(
                description = "Número de incidencias cerradas (CLOSED).",
                example = "0"
        )
        long closed
) {
}
