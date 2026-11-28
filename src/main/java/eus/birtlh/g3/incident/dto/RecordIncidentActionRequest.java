package eus.birtlh.g3.incident.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos con los que un técnico registra una actuación realizada durante la reparación de una
 * incidencia.
 *
 * @param workPerformed descripción del trabajo realizado, obligatoria y de hasta 2.000 caracteres
 */
public record RecordIncidentActionRequest(
        @NotBlank(message = "El trabajo realizado es obligatorio.")
        @Size(
                max = 2_000,
                message = "El trabajo realizado no puede superar los {max} caracteres."
        )
        String workPerformed
) {

    /**
     * Elimina los espacios iniciales y finales antes de aplicar las validaciones del contrato.
     */
    public RecordIncidentActionRequest {
        if (workPerformed != null) {
            workPerformed = workPerformed.strip();
        }
    }
}
