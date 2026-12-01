package eus.birtlh.g3.preventive.dto.assignment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

/**
 * Datos necesarios para que un administrador asigne una plantilla preventiva a una máquina.
 *
 * <p>La asignación se crea activa. El plan, la máquina y su calendario inicial quedan definidos
 * en esta solicitud; las relaciones con el plan y el activo no pueden modificarse posteriormente.</p>
 *
 * @param preventivePlanId identificador de la plantilla preventiva que se asigna
 * @param machineId identificador de la máquina a la que se aplica la plantilla
 * @param intervalDays número de días entre mantenimientos preventivos consecutivos
 * @param noticeDays días de antelación para generar el mantenimiento preventivo
 * @param nextDueDate próxima fecha prevista de generación
 */
@Schema(
        description = "Datos necesarios para asignar un plan preventivo a una máquina."
)
public record CreatePreventivePlanAssignmentRequest(
        @Schema(
                description = "Identificador técnico del plan preventivo que se asigna.",
                example = "1",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "El plan preventivo es obligatorio.")
        @Positive(message = "El identificador debe ser mayor que cero.")
        Long preventivePlanId,

        @Schema(
                description = "Identificador técnico de la máquina a la que se asigna el plan.",
                example = "1",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "La máquina es obligatoria.")
        @Positive(message = "El identificador debe ser mayor que cero.")
        Long machineId,

        @Schema(
                description = "Número de días entre mantenimientos preventivos consecutivos.",
                example = "90",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @Positive(message = "El intervalo debe ser mayor que cero.")
        int intervalDays,

        @Schema(
                description = "Días de antelación para generar el mantenimiento preventivo.",
                example = "15",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @PositiveOrZero(message = "El margen de aviso debe ser cero o mayor.")
        int noticeDays,

        @Schema(
                description = "Próxima fecha prevista de generación, en formato ISO-8601.",
                example = "2027-01-15",
                format = "date",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "La próxima fecha prevista es obligatoria.")
        LocalDate nextDueDate
        ) {
}
