package eus.birtlh.g3.incident.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Datos para asignar o reasignar una incidencia a un técnico de mantenimiento.
 *
 * @param maintenanceTechnicianId ID del técnico de mantenimiento habilitado que recibe la incidencia
 */
@Schema(
        description = "Datos para asignar o reasignar una incidencia a un técnico de mantenimiento habilitado."
)
public record AssignMaintenanceTechnicianToIncidentRequest(
        @Schema(
                description = "ID del técnico de mantenimiento habilitado que recibe la incidencia.",
                example = "10",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(
                message = "El ID del técnico de mantenimiento es obligatorio."
        )
        @Positive(
                message = "El ID debe ser mayor que cero."
        )
        Long maintenanceTechnicianId
) {
}
