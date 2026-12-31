package eus.birtlh.g3.dashboard.dto.summary;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Recuentos por gravedad de las incidencias sin cerrar, incluidas las resueltas.
 *
 * @param low      incidencias de gravedad baja sin cerrar
 * @param medium   incidencias de gravedad media sin cerrar
 * @param high     incidencias de gravedad alta sin cerrar
 * @param critical incidencias de gravedad crítica sin cerrar
 */
public record IncidentsBySeverityResponse(
        @Schema(
                description = "Número de incidencias de gravedad baja (LOW) sin cerrar.",
                example = "0"
        )
        long low,

        @Schema(
                description = "Número de incidencias de gravedad media (MEDIUM) sin cerrar.",
                example = "0"
        )
        long medium,

        @Schema(
                description = "Número de incidencias de gravedad alta (HIGH) sin cerrar.",
                example = "0"
        )
        long high,

        @Schema(
                description = "Número de incidencias de gravedad crítica (CRITICAL) sin cerrar.",
                example = "0"
        )
        long critical
) {
}
