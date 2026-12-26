package eus.birtlh.g3.dashboard.dto.summary;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Carga de incidencias asignadas sin iniciar y en curso de un técnico de mantenimiento.
 *
 * @param technicianId    ID del técnico asignado
 * @param name            nombre del técnico
 * @param lastName        apellidos del técnico, opcionales
 * @param assignedCount   número de incidencias asignadas sin iniciar
 * @param inProgressCount número de incidencias en curso
 */
public record TechnicianIncidentWorkloadResponse(
        @Schema(
                description = "ID del técnico asignado.",
                example = "5"
        )
        long technicianId,

        @Schema(description = "Nombre del técnico.")
        String name,

        @Schema(description = "Apellidos del técnico, si están informados.")
        String lastName,

        @Schema(
                description = "Número de incidencias asignadas sin iniciar (ASSIGNED).",
                example = "2"
        )
        long assignedCount,

        @Schema(
                description = "Número de incidencias en curso (IN_PROGRESS).",
                example = "0"
        )
        long inProgressCount
) {
}
