package eus.birtlh.g3.dashboard.dto.work;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Recuentos de preventivos asignados al inspector e incidencias a su cargo que requieren atención.
 *
 * @param assignedPreventives         preventivos asignados que todavía no se han iniciado
 * @param inProgressPreventives       preventivos en curso
 * @param overduePreventives          preventivos sin completar que vencieron antes de hoy en la zona horaria
 *                                    configurada. También pueden contar como asignados o en curso.
 * @param incidentsAwaitingTechnician incidencias abiertas pendientes de asignar un técnico
 * @param incidentsAwaitingReview     incidencias resueltas pendientes de revisión
 */
public record InspectorWorkResponse(
        @Schema(
                description = "Preventivos asignados que todavía no se han iniciado (ASSIGNED).",
                example = "2"
        )
        long assignedPreventives,

        @Schema(
                description = "Preventivos en curso (IN_PROGRESS).",
                example = "7"
        )
        long inProgressPreventives,

        @Schema(
                description = """
                        Preventivos sin completar cuyo vencimiento es anterior a hoy
                        en la zona horaria configurada. Pueden contar también como asignados o en curso.
                        """,
                example = "3"
        )
        long overduePreventives,

        @Schema(
                description = "Incidencias a cargo del inspector pendientes de asignar un técnico (OPEN).",
                example = "1"
        )
        long incidentsAwaitingTechnician,

        @Schema(
                description = "Incidencias a cargo del inspector resueltas y pendientes de revisión (RESOLVED).",
                example = "1"
        )
        long incidentsAwaitingReview
) {
}
