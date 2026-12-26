package eus.birtlh.g3.dashboard.dto.incident;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Recuento de incidencias comunicadas para una máquina en el periodo consultado.
 *
 * @param machineId     ID de la máquina
 * @param assetCode     código patrimonial vigente de la máquina
 * @param machineName   nombre de la máquina
 * @param location      ubicación actual de la máquina, si está informada, aunque el periodo consultado sea histórico
 * @param incidentCount número de incidencias comunicadas en el periodo, que puede ser cero
 */
public record MachineIncidentCountResponse(
        @Schema(
                description = "ID de la máquina.",
                example = "1"
        )
        long machineId,

        @Schema(
                description = "Código patrimonial vigente de la máquina.",
                example = "MAQ-4337"
        )
        String assetCode,

        @Schema(
                description = "Nombre de la máquina.",
                example = "Torno CNC 1"
        )
        String machineName,

        @Schema(
                description = "Ubicación de la máquina, si está informada.",
                types = {"string", "null"},
                example = "C01 · Mecanizados Izar · Basauri · Mecanizado"
        )
        String location,

        @Schema(
                description = "Número de incidencias comunicadas en el periodo. Puede ser cero.",
                example = "2"
        )
        long incidentCount
) {
}
