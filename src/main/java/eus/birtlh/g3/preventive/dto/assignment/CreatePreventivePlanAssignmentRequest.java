package eus.birtlh.g3.preventive.dto.assignment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

/**
 * Datos para asignar un plan preventivo a una máquina y programar su primer vencimiento.
 *
 * @param preventivePlanId ID de la plantilla preventiva que se asigna
 * @param machineId        ID de la máquina a la que se aplica la plantilla
 * @param intervalDays     número de días entre vencimientos consecutivos
 * @param noticeDays       días de antelación con respecto al vencimiento
 *                         a partir de los que puede generarse el preventivo. Con {@code 0},
 *                         puede generarse desde el día del vencimiento
 * @param nextDueDate      fecha del primer vencimiento previsto
 */
@Schema(
        description = "Datos para crear una asignación activa de un plan a una máquina. "
                + "El plan debe estar activo y la máquina en estado ACTIVE."
)
public record CreatePreventivePlanAssignmentRequest(
        @Schema(
                description = "ID del plan preventivo que se asigna.",
                example = "1",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "El ID del plan preventivo es obligatorio.")
        @Positive(message = "El ID debe ser mayor que cero.")
        Long preventivePlanId,

        @Schema(
                description = "ID de la máquina a la que se asigna el plan.",
                example = "1",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "El ID de la máquina es obligatorio.")
        @Positive(message = "El ID debe ser mayor que cero.")
        Long machineId,

        @Schema(
                description = "Número de días entre vencimientos consecutivos.",
                example = "90",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @Positive(message = "El intervalo entre vencimientos debe ser mayor que cero.")
        int intervalDays,

        @Schema(
                description = "Días antes del vencimiento a partir de los que puede generarse el preventivo.",
                example = "15",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @PositiveOrZero(message = "Los días de aviso deben ser cero o más.")
        int noticeDays,

        @Schema(
                description = "Fecha del próximo vencimiento previsto, en formato ISO-8601.",
                example = "2027-01-15",
                format = "date",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "La fecha del próximo vencimiento es obligatoria.")
        LocalDate nextDueDate
) {
}
