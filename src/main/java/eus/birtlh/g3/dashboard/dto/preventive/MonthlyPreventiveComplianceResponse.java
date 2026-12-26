package eus.birtlh.g3.dashboard.dto.preventive;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * Cumplimiento de los preventivos que vencían en un mes ya terminado y coinciden con los filtros de la consulta.
 *
 * @param month                  mes de vencimiento en formato AAAA-MM
 * @param dueCount               número de preventivos que vencían en el mes y coinciden con los filtros
 * @param completedOnTimeCount   número de preventivos completados el día del vencimiento o antes
 * @param completedLateCount     número de preventivos completados después del día del vencimiento
 * @param overdueIncompleteCount número de preventivos vencidos que aún no se han completado
 * @param onTimePercentage       porcentaje de preventivos completados a tiempo sobre todos los que vencían en el mes
 *                               y coinciden con los filtros, redondeado a dos decimales. Es {@code null} si no hubo
 *                               vencimientos que coincidieran con los filtros.
 */
public record MonthlyPreventiveComplianceResponse(
        @Schema(
                description = "Mes de vencimiento en formato AAAA-MM.",
                example = "2026-11"
        )
        String month,

        @Schema(
                description = "Número de preventivos que vencían en el mes y coinciden con los filtros.",
                example = "4"
        )
        long dueCount,

        @Schema(
                description = "Número de preventivos completados el día del vencimiento o antes.",
                example = "3"
        )
        long completedOnTimeCount,

        @Schema(
                description = "Número de preventivos completados después del día del vencimiento.",
                example = "1"
        )
        long completedLateCount,

        @Schema(
                description = "Número de preventivos vencidos que aún no se han completado.",
                example = "0"
        )
        long overdueIncompleteCount,

        @Schema(
                description = """
                        Porcentaje del total completado a tiempo, redondeado a dos decimales.
                        Es nulo si no hubo vencimientos.
                        """,
                types = {"number", "null"},
                example = "75.00"
        )
        BigDecimal onTimePercentage
) {
}
