package eus.birtlh.g3.machine.dto;

import eus.birtlh.g3.machine.MachineStatus;
import eus.birtlh.g3.machine.MachineValidationConstraints;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos para actualizar una máquina y su estado operativo.
 *
 * <p>Los campos opcionales omitidos quedan sin valor. Se conservan el código patrimonial
 * y la fecha de puesta en servicio.</p>
 *
 * @param name         nombre descriptivo de la máquina
 * @param manufacturer fabricante de la máquina, opcional
 * @param model        modelo de la máquina, opcional
 * @param serialNumber número de serie de la máquina, opcional y único si se indica
 * @param location     ubicación de la máquina, opcional
 * @param status       estado operativo que tendrá la máquina tras la actualización
 */
@Schema(
        description = "Datos para actualizar una máquina y su estado operativo. "
                + "Los campos opcionales omitidos quedan sin valor."
)
public record UpdateMachineRequest(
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
                description = "Código del estado operativo que tendrá la máquina tras la actualización.",
                example = "ACTIVE",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "El estado operativo es obligatorio.")
        MachineStatus status
) {

    public UpdateMachineRequest {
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
