package eus.birtlh.g3.dashboard.dto.location;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * Máquinas con la misma ubicación actual.
 *
 * @param location ubicación del grupo o {@code null} si las máquinas tienen la ubicación en blanco o sin informar
 * @param machines máquinas del grupo ordenadas por código patrimonial
 */
@Schema(description = "Máquinas agrupadas por su ubicación actual.")
public record LocationMachinesResponse(
        @Schema(
                description = "Ubicación actual. Es nula para el grupo de máquinas sin ubicación.",
                types = {"string", "null"},
                example = "Nave 1"
        )
        String location,

        @Schema(description = "Máquinas de la ubicación, ordenadas por código patrimonial.")
        List<MachineMaintenanceSummaryResponse> machines
) {
}
