package eus.birtlh.g3.preventive.dto.execution;

import eus.birtlh.g3.preventive.PreventiveValidationConstraints;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos con los que un inspector registra o corrige el trabajo realizado en un preventivo en
 * curso.
 *
 * @param workPerformed descripción del trabajo realizado, obligatoria y de hasta 2.000 caracteres
 */
@Schema(
        description = "Datos con los que un inspector registra o corrige el trabajo realizado en un preventivo en curso."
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
     * Elimina los espacios iniciales y finales antes de aplicar las validaciones del contrato.
     */
    public RecordPreventiveWorkRequest {
        if (workPerformed != null) {
            workPerformed = workPerformed.strip();
        }
    }
}
