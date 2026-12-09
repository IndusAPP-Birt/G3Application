package eus.birtlh.g3.preventive.dto.assignment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

/**
 * Datos para actualizar el calendario y la activación de una asignación de plan preventivo.
 *
 * @param intervalDays número de días entre vencimientos consecutivos
 * @param noticeDays   días de antelación con respecto al vencimiento a partir de los que puede generarse el preventivo
 * @param nextDueDate  próximo vencimiento previsto
 * @param active       estado de activación que el administrador asigna a la planificación; activarla
 *                     exige un plan activo y una máquina en estado {@code ACTIVE}
 */
@Schema(
        description = "Datos necesarios para actualizar el calendario y la activación de una asignación preventiva."
)
public record UpdatePreventivePlanAssignmentRequest(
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
        LocalDate nextDueDate,

        @Schema(
                description = "Indica si la asignación debe quedar activa. Con true, el plan debe estar activo y la máquina en estado ACTIVE. Con false, puede desactivarse en cualquier estado.",
                example = "true",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "El estado de activación de la asignación es obligatorio.")
        Boolean active
) {
}
