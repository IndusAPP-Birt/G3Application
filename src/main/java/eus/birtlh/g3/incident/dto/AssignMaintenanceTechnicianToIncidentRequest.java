package eus.birtlh.g3.incident.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(
        description = "Datos necesarios para asignar un técnico de mantenimiento a una incidencia."
)
public record AssignMaintenanceTechnicianToIncidentRequest(
        @Schema(
                description = "Identificador técnico del técnico de mantenimiento que recibirá la asignación.",
                example = "3",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "El técnico de mantenimiento es obligatorio.")
        @Positive(message = "El identificador debe ser mayor que cero.")
        Long maintenanceTechnicianId
) {
}
