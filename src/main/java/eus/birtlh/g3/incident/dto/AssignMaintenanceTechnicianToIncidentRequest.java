package eus.birtlh.g3.incident.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Solicitud de asignación inicial o de reasignación del técnico de una incidencia.
 *
 * @param maintenanceTechnicianId identificador del técnico habilitado que recibirá la incidencia
 */
@Schema(
        description = "Datos para asignar o reasignar una incidencia a un técnico de mantenimiento habilitado."
)
public record AssignMaintenanceTechnicianToIncidentRequest(
        @Schema(
                description = "Identificador del técnico de mantenimiento destinatario.",
                example = "10",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "El técnico de mantenimiento es obligatorio.")
        @Positive(message = "El identificador debe ser mayor que cero.")
        Long maintenanceTechnicianId
) {
}
