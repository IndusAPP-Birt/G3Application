package eus.birtlh.g3.preventive.dto.execution;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Datos para asignar o reasignar un preventivo a un inspector habilitado.
 *
 * @param inspectorId ID del usuario inspector que recibirá la asignación
 */
@Schema(
        description = "Datos necesarios para asignar o reasignar un preventivo a un inspector habilitado."
)
public record AssignInspectorToPreventiveRequest(
        @Schema(
                description = "ID del inspector que recibirá la asignación.",
                example = "4",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "El ID del inspector es obligatorio.")
        @Positive(message = "El ID debe ser mayor que cero.")
        Long inspectorId
) {
}
