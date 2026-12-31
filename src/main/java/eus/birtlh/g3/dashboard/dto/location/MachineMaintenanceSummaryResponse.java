package eus.birtlh.g3.dashboard.dto.location;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Identifica una máquina y muestra sus totales históricos de preventivos e incidencias.
 *
 * @param id              ID de la máquina
 * @param assetCode       código patrimonial vigente de la máquina
 * @param name            nombre vigente de la máquina
 * @param preventiveCount número de preventivos generados para la máquina
 * @param incidentCount   número de incidencias comunicadas para la máquina
 */
@Schema(description = "Máquina con sus totales históricos de preventivos e incidencias.")
public record MachineMaintenanceSummaryResponse(
        @Schema(
                description = "ID de la máquina.",
                example = "12"
        )
        long id,

        @Schema(
                description = "Código patrimonial vigente de la máquina.",
                example = "BOM-001"
        )
        String assetCode,

        @Schema(
                description = "Nombre vigente de la máquina.",
                example = "Bomba hidráulica"
        )
        String name,

        @Schema(
                description = "Número de preventivos generados. Puede ser cero.",
                example = "8"
        )
        long preventiveCount,

        @Schema(
                description = "Número de incidencias comunicadas. Puede ser cero.",
                example = "3"
        )
        long incidentCount
) {
}
