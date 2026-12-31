package eus.birtlh.g3.machine.dto;

import eus.birtlh.g3.machine.MachineValidationConstraints;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Datos para registrar una máquina industrial.
 *
 * <p>El código patrimonial se normaliza a mayúsculas.</p>
 *
 * @param assetCode      código patrimonial único de la máquina
 * @param name           nombre descriptivo de la máquina
 * @param manufacturer   fabricante de la máquina, opcional
 * @param model          modelo de la máquina, opcional
 * @param serialNumber   número de serie de la máquina, opcional y único si se indica
 * @param location       ubicación de la máquina, opcional
 * @param commissionedAt fecha de puesta en servicio, igual o anterior a la fecha actual
 */
@Schema(
        description = "Datos necesarios para registrar una máquina industrial."
)
public record CreateMachineRequest(
        @Schema(
                description = "Código patrimonial único de la máquina.",
                example = "MAQ-0101",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "El código patrimonial es obligatorio.")
        @Size(
                min = MachineValidationConstraints.MIN_ASSET_CODE_LENGTH,
                max = MachineValidationConstraints.MAX_ASSET_CODE_LENGTH,
                message = "El código patrimonial debe tener entre {min} y {max} caracteres."
        )
        String assetCode,

        @Schema(
                description = "Nombre descriptivo de la máquina.",
                example = "Torno CNC 1",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(
                min = MachineValidationConstraints.MIN_NAME_LENGTH,
                max = MachineValidationConstraints.MAX_NAME_LENGTH,
                message = "El nombre debe tener entre {min} y {max} caracteres."
        )
        String name,

        @Schema(
                description = "Fabricante de la máquina.",
                example = "Fagor Automation"
        )
        @Size(
                min = MachineValidationConstraints.MIN_MANUFACTURER_LENGTH,
                max = MachineValidationConstraints.MAX_MANUFACTURER_LENGTH,
                message = "El fabricante, si se indica, debe tener entre {min} y {max} caracteres."
        )
        String manufacturer,

        @Schema(
                description = "Modelo de la máquina.",
                example = "Modelo-001"
        )
        @Size(
                min = MachineValidationConstraints.MIN_MODEL_LENGTH,
                max = MachineValidationConstraints.MAX_MODEL_LENGTH,
                message = "El modelo, si se indica, debe tener entre {min} y {max} caracteres."
        )
        String model,

        @Schema(
                description = "Número de serie de la máquina. "
                        + "Si se indica, debe ser único.",
                example = "SN-MAQ-0101"
        )
        @Size(
                min = MachineValidationConstraints.MIN_SERIAL_NUMBER_LENGTH,
                max = MachineValidationConstraints.MAX_SERIAL_NUMBER_LENGTH,
                message = "El número de serie, si se indica, debe tener entre {min} y {max} caracteres."
        )
        String serialNumber,

        @Schema(
                description = "Ubicación física de la máquina.",
                example = "Planta 1 - Nave 1"
        )
        @Size(
                min = MachineValidationConstraints.MIN_LOCATION_LENGTH,
                max = MachineValidationConstraints.MAX_LOCATION_LENGTH,
                message = "La ubicación, si se indica, debe tener entre {min} y {max} caracteres."
        )
        String location,

        @Schema(
                description = "Fecha de puesta en servicio, igual o anterior a la fecha actual.",
                example = "2025-01-15",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "La fecha de puesta en servicio es obligatoria.")
        @PastOrPresent(message = "La fecha de puesta en servicio no puede ser futura.")
        LocalDate commissionedAt
) {

    public CreateMachineRequest {
        if (assetCode != null) {
            assetCode = assetCode.strip().toUpperCase(Locale.ROOT);
        }

        if (name != null) {
            name = name.strip();
        }

        if (manufacturer != null) {
            manufacturer = manufacturer.strip();
        }

        if (model != null) {
            model = model.strip();
        }

        if (serialNumber != null) {
            serialNumber = serialNumber.strip();
        }

        if (location != null) {
            location = location.strip();
        }
    }
}
