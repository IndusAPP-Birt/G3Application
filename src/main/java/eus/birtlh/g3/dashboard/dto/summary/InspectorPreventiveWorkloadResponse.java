package eus.birtlh.g3.dashboard.dto.summary;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Carga de preventivos asignados sin iniciar y en curso de un inspector.
 *
 * @param inspectorId     ID del inspector asignado
 * @param name            nombre del inspector
 * @param lastName        apellidos del inspector, opcionales
 * @param assignedCount   número de preventivos asignados sin iniciar
 * @param inProgressCount número de preventivos en curso
 */
public record InspectorPreventiveWorkloadResponse(
        @Schema(
                description = "ID del inspector asignado.",
                example = "2"
        )
        long inspectorId,

        @Schema(description = "Nombre del inspector.")
        String name,

        @Schema(description = "Apellidos del inspector, si están informados.")
        String lastName,

        @Schema(
                description = "Número de preventivos asignados sin iniciar (ASSIGNED).",
                example = "2"
        )
        long assignedCount,

        @Schema(
                description = "Número de preventivos en curso (IN_PROGRESS).",
                example = "0"
        )
        long inProgressCount
) {
}
