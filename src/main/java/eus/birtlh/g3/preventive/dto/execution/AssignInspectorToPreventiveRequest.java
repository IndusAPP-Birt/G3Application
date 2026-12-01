package eus.birtlh.g3.preventive.dto.execution;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Datos necesarios para asignar un inspector a un preventivo.
 *
 * @param inspectorId identificador del usuario inspector que recibirá la asignación
 */
@Schema(
        description = "Datos necesarios para asignar un inspector a un preventivo."
)
public record AssignInspectorToPreventiveRequest(
        @Schema(
                description = "Identificador técnico del inspector que recibirá la asignación.",
                example = "2",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "El inspector es obligatorio.")
        @Positive(message = "El identificador debe ser mayor que cero.")
        Long inspectorId
) {
}
