package eus.birtlh.g3.incident.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Datos para cambiar el inspector responsable de una incidencia.
 *
 * @param inspectorId ID del inspector habilitado que asume la gestión de la incidencia
 */
public record ReassignResponsibleInspectorRequest(
        @Schema(
                description = "ID del inspector habilitado que asume la gestión de la incidencia.",
                example = "6",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(
                message = "El ID del inspector es obligatorio."
        )
        @Positive(
                message = "El ID debe ser mayor que cero."
        )
        Long inspectorId
) {
}
