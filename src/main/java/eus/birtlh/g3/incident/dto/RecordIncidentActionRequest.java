package eus.birtlh.g3.incident.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos para registrar una actuación en una incidencia.
 *
 * @param workPerformed descripción obligatoria del trabajo realizado, de hasta 2.000 caracteres
 */
@Schema(
        description = "Datos para registrar el trabajo del técnico asignado en una incidencia en progreso."
)
public record RecordIncidentActionRequest(
        // TODO: Compartir el límite de 2_000 caracteres con IncidentAction para alinear OpenAPI,
        //  la validación y la longitud de la columna.
        @Schema(
                description = "Descripción del trabajo realizado.",
                example = "Se ha sustituido el sensor de temperatura y comprobado su lectura.",
                requiredMode = Schema.RequiredMode.REQUIRED,
                maxLength = 2_000
        )
        @NotBlank(
                message = "El trabajo realizado es obligatorio."
        )
        @Size(
                max = 2_000,
                message = "El trabajo realizado no puede superar los {max} caracteres."
        )
        String workPerformed
) {

    /**
     * Recorta los espacios iniciales y finales del trabajo realizado antes de validarlo.
     */
    public RecordIncidentActionRequest {
        if (workPerformed != null) {
            workPerformed = workPerformed.strip();
        }
    }
}
