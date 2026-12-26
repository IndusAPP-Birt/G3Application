package eus.birtlh.g3.dashboard.dto.preventive;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Recuento de preventivos completados en un mes.
 *
 * @param month          año y mes de finalización en formato AAAA-MM
 * @param completedCount número de preventivos completados en el mes, que puede ser cero
 */
public record MonthlyCompletedPreventivesResponse(
        @Schema(
                description = "Año y mes de finalización en formato AAAA-MM.",
                example = "2026-12"
        )
        String month,

        @Schema(
                description = "Número de preventivos completados en el mes. Puede ser cero.",
                example = "0"
        )
        long completedCount
) {
}
