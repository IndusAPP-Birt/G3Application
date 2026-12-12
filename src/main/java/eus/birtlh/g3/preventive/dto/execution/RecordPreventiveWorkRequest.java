package eus.birtlh.g3.preventive.dto.execution;

import eus.birtlh.g3.preventive.PreventiveValidationConstraints;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos para registrar o corregir el trabajo de un preventivo en progreso.
 *
 * @param workPerformed descripción del trabajo realizado, obligatoria y de hasta 2.000 caracteres
 */
@Schema(
        description = "Datos para registrar o corregir el trabajo de un preventivo en progreso."
)
public record RecordPreventiveWorkRequest(
        @Schema(
                description = "Descripción del trabajo realizado.",
                example = "Se ha sustituido el filtro de aire y comprobado el funcionamiento del motor.",
                requiredMode = Schema.RequiredMode.REQUIRED,
                maxLength = PreventiveValidationConstraints.MAX_WORK_PERFORMED_LENGTH
        )
        @NotBlank(message = "El trabajo realizado es obligatorio.")
        @Size(
                max = PreventiveValidationConstraints.MAX_WORK_PERFORMED_LENGTH,
                message = "El trabajo realizado no puede superar los {max} caracteres."
        )
        String workPerformed
) {

    /**
     * Recorta los espacios iniciales y finales del trabajo realizado antes de validarlo.
     */
    public RecordPreventiveWorkRequest {
        if (workPerformed != null) {
            workPerformed = workPerformed.strip();
        }
    }
}
