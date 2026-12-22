package eus.birtlh.g3.auth.dto;

import eus.birtlh.g3.user.UserValidationConstraints;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Locale;

/**
 * Credenciales para iniciar sesión.
 *
 * <p>Antes de validar el correo electrónico, se recortan sus espacios iniciales y finales
 * y se convierte a minúsculas. Para comprobar las credenciales, se usa la contraseña tal
 * como se recibe.</p>
 *
 * @param email    dirección de correo electrónico normalizada del usuario
 * @param password contraseña introducida por el usuario
 */
@Schema(
        description = "Credenciales necesarias para iniciar sesión."
)
public record LoginRequest(
        @Schema(
                description = "Dirección de correo electrónico del usuario.",
                format = "email",
                requiredMode = Schema.RequiredMode.REQUIRED,
                maxLength = UserValidationConstraints.MAX_EMAIL_LENGTH
        )
        @NotBlank(
                message = "La dirección de correo electrónico es obligatoria."
        )
        @Size(
                max = UserValidationConstraints.MAX_EMAIL_LENGTH,
                message = "La dirección de correo electrónico no puede superar los {max} caracteres."
        )
        @Email(
                message = "La dirección de correo electrónico debe tener un formato válido."
        )
        String email,

        @Schema(
                description = "Contraseña actual del usuario.",
                format = "password",
                accessMode = Schema.AccessMode.WRITE_ONLY,
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(
                message = "La contraseña es obligatoria."
        )
        String password
) {
    public LoginRequest {
        if (email != null) {
            email = email.strip().toLowerCase(Locale.ROOT);
        }
    }
}
