package eus.birtlh.g3.dashboard.dto.preventive;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

/**
 * Previsión de generación para el próximo vencimiento de una asignación preventiva.
 *
 * @param assignmentId ID de la asignación del plan a la máquina
 * @param machineName  nombre de la máquina
 * @param planName     nombre del plan preventivo
 * @param dueDate      próximo vencimiento de la asignación
 * @param eligibleFrom primer día en que puede generarse el preventivo para ese vencimiento.
 *                     Se calcula restando los días de aviso a {@code dueDate}.
 */
public record PreventiveGenerationForecastItemResponse(
        @Schema(
                description = "ID de la asignación del plan a la máquina.",
                example = "1"
        )
        long assignmentId,

        @Schema(
                description = "Nombre de la máquina.",
                example = "Torno CNC 1"
        )
        String machineName,

        @Schema(
                description = "Nombre del plan preventivo.",
                example = "Revisión de seguridad operativa"
        )
        String planName,

        @Schema(
                description = "Próximo vencimiento de la asignación.",
                example = "2026-12-23"
        )
        LocalDate dueDate,

        @Schema(
                description = """ 
                        Primer día en que puede generarse el preventivo, calculado restando
                        los días de aviso al vencimiento.", example = "2026-12-20")
                        """
        )
        LocalDate eligibleFrom
) {
}
