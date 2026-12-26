package eus.birtlh.g3.incident.dto;

import eus.birtlh.g3.incident.IncidentSeverity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos para comunicar una incidencia detectada durante un preventivo.
 *
 * @param description descripción del problema detectado
 * @param severity    gravedad que asigna el inspector al comunicar la incidencia
 */
@Schema(
        description = "Datos necesarios para comunicar una incidencia detectada durante un preventivo."
)
public record CreateIncidentRequest(
        // TODO: Compartir el límite de 2_000 caracteres con Incident para alinear OpenAPI,
        //  la validación y la longitud de la columna.
        @Schema(
                description = "Descripción del problema detectado.",
                example = "El compresor presenta una fuga de aceite en la conexión de salida.",
                requiredMode = Schema.RequiredMode.REQUIRED,
                maxLength = 2_000
        )
        @NotBlank(
                message = "La descripción de la incidencia es obligatoria."
        )
        @Size(
                max = 2_000,
                message = "La descripción de la incidencia no puede superar los {max} caracteres."
        )
        String description,

        @Schema(
                description = "Código del nivel de gravedad de la incidencia.",
                example = "HIGH",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(
                message = "La gravedad de la incidencia es obligatoria."
        )
        IncidentSeverity severity
) {

    /**
     * Recorta los espacios iniciales y finales de la descripción antes de validarla.
     */
    public CreateIncidentRequest {
        if (description != null) {
            description = description.strip();
        }
    }
}
