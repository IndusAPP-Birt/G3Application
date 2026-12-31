package eus.birtlh.g3.dashboard.dto.preventive;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

/**
 * Recuentos de preventivos generados y completados en la semana laboral actual o en el rango solicitado.
 *
 * <p>Un mismo preventivo cuenta en ambos recuentos si se genera y se completa dentro del periodo.</p>
 *
 * @param from           fecha inicial del periodo, incluida
 * @param to             fecha final del periodo, incluida
 * @param generatedCount número de preventivos generados durante el periodo
 * @param completedCount número de preventivos completados durante el periodo
 */
public record WeeklyPreventiveActivityResponse(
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
                description = "Número de preventivos generados durante el periodo. Puede ser cero.",
                example = "3"
        )
        long generatedCount,

        @Schema(
                description = "Número de preventivos completados durante el periodo. Puede ser cero.",
                example = "2"
        )
        long completedCount
) {
}
