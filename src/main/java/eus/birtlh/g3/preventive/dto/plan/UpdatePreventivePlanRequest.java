package eus.birtlh.g3.preventive.dto.plan;

import eus.birtlh.g3.preventive.PreventiveValidationConstraints;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

/**
 * Datos necesarios para que un administrador actualice una plantilla de plan preventivo.
 *
 * <p>Antes de validarse, elimina los espacios extremos del nombre y de la descripción. La
 * asignación de la plantilla a activos y su planificación se administran mediante recursos
 * específicos.</p>
 *
 * @param name nombre descriptivo de la plantilla
 * @param description acciones preventivas o instrucciones; puede ser {@code null}
 * @param active disponibilidad que el administrador asigna a la plantilla
 */
@Schema(
        description = "Datos necesarios para actualizar una plantilla de plan preventivo."
)
public record UpdatePreventivePlanRequest(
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
        String description,

        @Schema(
                description = "Disponibilidad del plan para nuevas asignaciones.",
                example = "true",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "El estado es obligatorio.")
        Boolean active
) {
    public UpdatePreventivePlanRequest {
        if (name != null) {
            name = name.strip();
        }

        if (description != null) {
            description = description.strip();
        }
    }
}
