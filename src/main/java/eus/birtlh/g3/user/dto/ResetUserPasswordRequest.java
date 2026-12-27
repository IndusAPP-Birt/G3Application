package eus.birtlh.g3.user.dto;

import eus.birtlh.g3.user.UserValidationConstraints;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos para restablecer la contraseña de un usuario.
 *
 * <p>La validación usa la contraseña recibida, incluidos posibles espacios iniciales y finales.</p>
 *
 * @param password nueva contraseña del usuario
 */
@Schema(
        description = "Solicitud de restablecimiento de contraseña."
)
public record ResetUserPasswordRequest(
        // TODO: Validar el máximo de 72 bytes en UTF-8 en el alta y el restablecimiento
        //  de contraseñas para devolver HTTP 400 antes de que BCrypt rechace la entrada.
        @Schema(
                description = "Nueva contraseña del usuario.",
                example = "NuevaClave123!",
                accessMode = Schema.AccessMode.WRITE_ONLY,
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "La contraseña es obligatoria.")
        @Size(
                min = UserValidationConstraints.MIN_PASSWORD_LENGTH,
                max = UserValidationConstraints.MAX_PASSWORD_LENGTH,
                message = "La contraseña debe tener entre {min} y {max} caracteres."
        )
        String password
) {
}
