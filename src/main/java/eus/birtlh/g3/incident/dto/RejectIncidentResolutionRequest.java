package eus.birtlh.g3.incident.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos para rechazar la resolución de una incidencia.
 *
 * @param reason motivo del rechazo, obligatorio y de hasta 500 caracteres
 */
@Schema(
        description = "Motivo por el que el inspector responsable rechaza la resolución."
)
public record RejectIncidentResolutionRequest(
        // TODO: Compartir el límite de 500 caracteres con Incident para alinear OpenAPI,
        //  la validación y la longitud de la columna del rechazo vigente.
        @Schema(
                description = "Motivo del rechazo.",
                example = "La válvula sigue perdiendo presión tras la reparación.",
                requiredMode = Schema.RequiredMode.REQUIRED,
                maxLength = 500
        )
        @NotBlank(
                message = "El motivo del rechazo es obligatorio."
        )
        @Size(
                max = 500,
                message = "El motivo del rechazo no puede superar los {max} caracteres."
        )
        String reason
) {

    /**
     * Recorta los espacios iniciales y finales del motivo antes de validarlo.
     */
    public RejectIncidentResolutionRequest {
        if (reason != null) {
            reason = reason.strip();
        }
    }
}
