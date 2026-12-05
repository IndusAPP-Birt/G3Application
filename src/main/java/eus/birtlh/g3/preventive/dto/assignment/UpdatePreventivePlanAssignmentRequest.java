package eus.birtlh.g3.preventive.dto.assignment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

/**
 * Datos necesarios para que un administrador actualice una asignación preventiva.
 *
 * <p>La plantilla preventiva y la máquina son inmutables; la actualización solo modifica el
 * calendario de generación y el estado de activación de la asignación.</p>
 *
 * @param intervalDays número de días entre mantenimientos preventivos consecutivos
 * @param noticeDays días de antelación para generar el mantenimiento preventivo
 * @param nextDueDate próxima fecha prevista de generación
 * @param active estado de activación que el administrador asigna a la planificación; activarla
 *               exige un plan activo y una máquina en estado {@code ACTIVE}
 */
@Schema(
        description = "Datos necesarios para actualizar el calendario y la activación de una asignación preventiva."
)
public record UpdatePreventivePlanAssignmentRequest(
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
        LocalDate nextDueDate,

        @Schema(
                description = "Disponibilidad de la asignación preventiva para generar preventivos. Activarla exige un plan activo y una máquina en estado ACTIVE.",
                example = "true",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "El estado es obligatorio.")
        Boolean active
) {
}
