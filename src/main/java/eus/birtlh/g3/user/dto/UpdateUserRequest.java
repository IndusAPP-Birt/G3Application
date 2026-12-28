package eus.birtlh.g3.user.dto;

import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.UserValidationConstraints;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Locale;

/**
 * Datos para actualizar un usuario.
 *
 * <p>Antes de validar, se recortan los espacios de los extremos del nombre, los apellidos
 * y el correo electrónico. El correo se convierte a minúsculas.</p>
 *
 * @param name     nombre del usuario
 * @param lastName apellidos del usuario, opcionales. Si se omiten, se eliminan los guardados
 * @param email    dirección de correo electrónico normalizada
 * @param role     rol asignado al usuario
 * @param enabled  indica si la cuenta queda habilitada tras la actualización
 */
@Schema(
        description = "Datos necesarios para actualizar un usuario."
)
public record UpdateUserRequest(
        @Schema(
                description = "Nombre del usuario.",
                example = "Ane",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(
                min = UserValidationConstraints.MIN_NAME_LENGTH,
                max = UserValidationConstraints.MAX_NAME_LENGTH,
                message = "El nombre debe tener entre {min} y {max} caracteres."
        )
        String name,

        @Schema(
                description = "Apellidos del usuario.",
                example = "García"
        )
        @Size(
                min = UserValidationConstraints.MIN_LAST_NAME_LENGTH,
                max = UserValidationConstraints.MAX_LAST_NAME_LENGTH,
                message = "Los apellidos, si se indican, deben tener entre {min} y {max} caracteres."
        )
        String lastName,

        @Schema(
                description = "Dirección de correo electrónico única.",
                example = "ane.garcia@example.com",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "La dirección de correo electrónico es obligatoria.")
        @Size(
                max = UserValidationConstraints.MAX_EMAIL_LENGTH,
                message = "La dirección de correo electrónico no puede superar los {max} caracteres."
        )
        @Email(message = "La dirección de correo electrónico debe tener un formato válido.")
        String email,

        @Schema(
                description = "Rol asignado al usuario.",
                example = "ROLE_INSPECTOR",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "El rol es obligatorio.")
        Role role,

        @Schema(
                description = "Indica si la cuenta queda habilitada (true) o deshabilitada (false).",
                example = "true",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "El estado de habilitación es obligatorio.")
        Boolean enabled
) {

    public UpdateUserRequest {
        if (name != null) {
            name = name.strip();
        }

        if (lastName != null) {
            lastName = lastName.strip();
        }

        if (email != null) {
            email = email.strip().toLowerCase(Locale.ROOT);
        }
    }
}
