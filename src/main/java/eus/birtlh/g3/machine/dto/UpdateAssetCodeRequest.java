package eus.birtlh.g3.machine.dto;

import eus.birtlh.g3.machine.MachineValidationConstraints;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Locale;

/**
 * Datos necesarios para que un administrador corrija el código patrimonial de una máquina.
 *
 * <p>El código se elimina de espacios externos y se normaliza a mayúsculas con
 * {@link Locale#ROOT}, manteniendo el criterio aplicado al registro de máquinas.</p>
 *
 * @param assetCode nuevo código patrimonial, obligatorio y de entre 2 y 50 caracteres
 */
@Schema(
        description = "Datos necesarios para corregir el código patrimonial de una máquina."
)
public record UpdateAssetCodeRequest(
        @Schema(
                description = "Nuevo código patrimonial único de la máquina.",
                example = "MAQ-0001-A",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "El código patrimonial es obligatorio.")
        @Size(
                min = MachineValidationConstraints.MIN_ASSET_CODE_LENGTH,
                max = MachineValidationConstraints.MAX_ASSET_CODE_LENGTH,
                message = "El código patrimonial debe tener entre {min} y {max} caracteres."
        )
        String assetCode
) {
    public UpdateAssetCodeRequest {
        if (assetCode != null) {
            assetCode = assetCode.strip().toUpperCase(Locale.ROOT);
        }
    }
}
