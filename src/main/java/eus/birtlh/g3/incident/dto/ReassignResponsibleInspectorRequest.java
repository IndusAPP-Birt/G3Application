package eus.birtlh.g3.incident.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Solicitud de cambio del inspector responsable de una incidencia.
 *
 * @param inspectorId identificador del inspector habilitado que asumirá la gestión
 */
public record ReassignResponsibleInspectorRequest(
        @Schema(description = "Identificador del nuevo inspector responsable.", example = "6")
        @NotNull(message = "El inspector es obligatorio.")
        @Positive(message = "El identificador debe ser mayor que cero.")
        Long inspectorId
) {
}
