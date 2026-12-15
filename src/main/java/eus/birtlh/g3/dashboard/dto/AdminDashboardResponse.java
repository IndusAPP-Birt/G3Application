package eus.birtlh.g3.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Indicadores de atención y desgloses por estado y gravedad del resumen de administración.
 *
 * @param unassignedPreventives         preventivos pendientes de asignar un inspector
 * @param overduePreventives            preventivos sin completar que vencieron antes de hoy en la zona horaria configurada
 * @param unassignedIncidents           incidencias sin técnico asignado que siguen sin cerrar
 * @param severeIncidentsPendingClosure incidencias de gravedad alta o crítica sin cerrar, incluidas las resueltas pendientes de revisión
 * @param preventivesByStatus           recuentos de preventivos por estado, con cero para los estados sin registros
 * @param incidentsByStatus             recuentos de incidencias por estado, incluidas las cerradas
 * @param incidentsBySeverity           recuentos por gravedad de las incidencias sin cerrar, incluidas las resueltas
 */
public record AdminDashboardResponse(
        @Schema(description = "Número de preventivos pendientes de asignar un inspector (PENDING).", example = "0")
        long unassignedPreventives,
        @Schema(
                description = "Número de preventivos sin completar cuyo vencimiento es anterior a hoy "
                        + "en la zona horaria configurada.",
                example = "0"
        )
        long overduePreventives,
        @Schema(description = "Número de incidencias sin técnico asignado que siguen sin cerrar.", example = "0")
        long unassignedIncidents,
        @Schema(
                description = "Número de incidencias de gravedad alta (HIGH) o crítica (CRITICAL) que siguen sin cerrar. "
                        + "Incluye las resueltas pendientes de revisión.",
                example = "0"
        )
        long severeIncidentsPendingClosure,
        @Schema(description = "Recuentos de preventivos por estado. Cada recuento puede ser cero.")
        PreventivesByStatusResponse preventivesByStatus,
        @Schema(description = "Recuentos de incidencias por estado, incluidas las cerradas. Cada recuento puede ser cero.")
        IncidentsByStatusResponse incidentsByStatus,
        @Schema(description = "Recuentos por gravedad de las incidencias sin cerrar. Incluye las resueltas pendientes de revisión.")
        IncidentsBySeverityResponse incidentsBySeverity
) {
}
