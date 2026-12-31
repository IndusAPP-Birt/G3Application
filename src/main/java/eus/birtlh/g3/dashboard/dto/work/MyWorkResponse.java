package eus.birtlh.g3.dashboard.dto.work;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Recuentos de Mi trabajo para el rol autenticado.
 *
 * @param inspector  recuentos del inspector, nulos para un técnico de mantenimiento
 * @param technician recuentos del técnico de mantenimiento, nulos para un inspector
 */
public record MyWorkResponse(
        @Schema(
                description = "Recuentos del inspector. Es nulo para un técnico de mantenimiento.",
                types = {"object", "null"}
        )
        InspectorWorkResponse inspector,

        @Schema(description = "Recuentos del técnico de mantenimiento. Es nulo para un inspector.",
                types = {"object", "null"}
        )
        TechnicianWorkResponse technician
) {
}
