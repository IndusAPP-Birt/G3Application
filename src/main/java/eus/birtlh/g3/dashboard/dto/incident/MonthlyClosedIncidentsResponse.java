package eus.birtlh.g3.dashboard.dto.incident;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Recuento de incidencias cerradas en un mes.
 *
 * @param month       año y mes del cierre en formato AAAA-MM
 * @param closedCount número de incidencias cerradas en el mes, que puede ser cero
 */
public record MonthlyClosedIncidentsResponse(
        @Schema(
                description = "Año y mes del cierre en formato AAAA-MM.",
                example = "2026-12"
        )
        String month,

        @Schema(
                description = "Número de incidencias cerradas en el mes. Puede ser cero.",
                example = "0"
        )
        long closedCount
) {
}
