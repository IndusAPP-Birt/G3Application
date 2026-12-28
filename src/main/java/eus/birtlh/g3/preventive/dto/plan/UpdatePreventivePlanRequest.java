package eus.birtlh.g3.preventive.dto.plan;

import eus.birtlh.g3.preventive.PreventiveValidationConstraints;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos para actualizar el nombre, la descripción y el estado de activación del plan.
 *
 * @param name        nombre descriptivo de la plantilla
 * @param description instrucciones del plan. Un valor {@code null} elimina las instrucciones existentes
 * @param active      estado de activación del plan
 */
@Schema(
        description = "Datos para actualizar el nombre, la descripción y el estado de activación del plan."
)
public record UpdatePreventivePlanRequest(
        @Schema(
                description = "Nombre del plan preventivo.",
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
                description = "Instrucciones del plan. Este campo es opcional.",
                example = "Revisar presión, limpiar filtros y comprobar posibles fugas.",
                maxLength = PreventiveValidationConstraints.MAX_DESCRIPTION_LENGTH
        )
        @Size(
                max = PreventiveValidationConstraints.MAX_DESCRIPTION_LENGTH,
                message = "La descripción no puede superar los {max} caracteres."
        )
        String description,

        @Schema(
                description = "Estado de activación del plan. "
                        + "Los planes inactivos quedan excluidos de nuevas asignaciones y de la generación de preventivos.",
                example = "true",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "El estado de activación del plan es obligatorio.")
        Boolean active
) {

    /**
     * Recorta los espacios iniciales y finales del nombre y de la descripción antes de validarlos.
     */
    public UpdatePreventivePlanRequest {
        if (name != null) {
            name = name.strip();
        }

        if (description != null) {
            description = description.strip();
        }
    }
}
