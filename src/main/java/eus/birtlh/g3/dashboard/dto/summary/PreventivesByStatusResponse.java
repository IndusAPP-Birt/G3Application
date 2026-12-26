package eus.birtlh.g3.dashboard.dto.summary;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Recuentos de preventivos en cada estado de ejecución.
 *
 * @param pending    preventivos pendientes de asignar un inspector
 * @param assigned   preventivos asignados que todavía no se han iniciado
 * @param inProgress preventivos en curso
 * @param completed  preventivos completados
 */
public record PreventivesByStatusResponse(
        @Schema(
                description = "Número de preventivos pendientes de asignar un inspector (PENDING).",
                example = "0"
        )
        long pending,

        @Schema(
                description = "Número de preventivos asignados que todavía no se han iniciado (ASSIGNED).",
                example = "0"
        )
        long assigned,

        @Schema(
                description = "Número de preventivos en curso (IN_PROGRESS).",
                example = "0"
        )
        long inProgress,

        @Schema(
                description = "Número de preventivos completados (COMPLETED).",
                example = "0"
        )
        long completed
) {
}
