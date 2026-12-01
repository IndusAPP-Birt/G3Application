package eus.birtlh.g3.preventive.dto.plan;

import eus.birtlh.g3.preventive.PreventiveValidationConstraints;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

/**
 * Datos necesarios para que un administrador cree una plantilla de plan preventivo.
 *
 * <p>La plantilla no se asocia a ningún activo durante su creación. Antes de validarse, elimina
 * los espacios extremos del nombre y de la descripción.</p>
 *
 * @param name nombre descriptivo de la plantilla
 * @param description acciones preventivas o instrucciones; puede ser {@code null}
 */
@Schema(
        description = "Datos necesarios para crear una plantilla de plan preventivo."
)
public record CreatePreventivePlanRequest(
        @Schema(
                description = "Nombre descriptivo de la plantilla.",
                example = "Revisión trimestral de compresores",
                requiredMode = Schema.RequiredMode.REQUIRED,
                minLength = PreventiveValidationConstraints.MIN_NAME_LENGTH,
                maxLength = PreventiveValidationConstraints.MAX_NAME_LENGTH
        )
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(
                min = PreventiveValidationConstraints.MIN_NAME_LENGTH,
                max = PreventiveValidationConstraints.MAX_NAME_LENGTH,
                message = "El nombre debe tener entre {min} y {max} caracteres."
        )
        String name,

        @Schema(
                description = "Acciones preventivas o instrucciones para ejecutar el plan.",
                example = "Revisar presión, limpiar filtros y comprobar posibles fugas.",
                maxLength = PreventiveValidationConstraints.MAX_DESCRIPTION_LENGTH
        )
        @Size(
                max = PreventiveValidationConstraints.MAX_DESCRIPTION_LENGTH,
                message = "La descripción no puede superar los {max} caracteres."
        )
        String description
) {
    public CreatePreventivePlanRequest {
        if (name != null) {
            name = name.strip();
        }

        if (description != null) {
            description = description.strip();
        }
    }
}
