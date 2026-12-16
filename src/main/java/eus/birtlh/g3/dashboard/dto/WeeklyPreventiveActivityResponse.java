package eus.birtlh.g3.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

/**
 * Recuentos de preventivos generados y completados en los últimos siete días naturales, incluido hoy.
 *
 * @param from           fecha inicial del periodo, incluida
 * @param to             fecha final del periodo, incluida
 * @param generatedCount número de preventivos generados durante el periodo
 * @param completedCount número de preventivos completados durante el periodo
 */
public record WeeklyPreventiveActivityResponse(
        @Schema(description = "Fecha inicial del periodo, incluida.", example = "2026-12-10")
        LocalDate from,
        @Schema(description = "Fecha final del periodo, incluida.", example = "2026-12-16")
        LocalDate to,
        @Schema(description = "Número de preventivos generados durante el periodo. Puede ser cero.", example = "3")
        long generatedCount,
        @Schema(description = "Número de preventivos completados durante el periodo. Puede ser cero.", example = "2")
        long completedCount
) {
}
