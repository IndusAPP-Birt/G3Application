package eus.birtlh.g3.dashboard.dto.incident;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

/**
 * Recuentos de incidencias comunicadas y cerradas en la semana laboral actual o en el rango solicitado.
 *
 * <p>Una misma incidencia cuenta en ambos recuentos si se comunica y se cierra dentro del periodo.</p>
 *
 * @param from          fecha inicial del periodo, incluida
 * @param to            fecha final del periodo, incluida
 * @param reportedCount número de incidencias comunicadas durante el periodo
 * @param closedCount   número de incidencias cerradas durante el periodo
 */
public record WeeklyIncidentActivityResponse(
        @Schema(
                description = "Fecha inicial del periodo, incluida.",
                example = "2026-12-14"
        )
        LocalDate from,

        @Schema(
                description = "Fecha final del periodo, incluida.",
                example = "2026-12-18"
        )
        LocalDate to,

        @Schema(
                description = "Número de incidencias comunicadas durante el periodo. Puede ser cero.",
                example = "3"
        )
        long reportedCount,

        @Schema(
                description = "Número de incidencias cerradas durante el periodo. Puede ser cero.",
                example = "2"
        )
        long closedCount
) {
}
