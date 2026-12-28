package eus.birtlh.g3.preventive.dto.execution;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Resultado de una ejecución manual de generación de preventivos.
 *
 * @param generatedCount número de preventivos generados en esta ejecución, que puede ser cero
 */
public record GeneratePreventivesResponse(
        @Schema(
                description = "Número de preventivos generados en esta ejecución. Puede ser 0.",
                example = "0"
        )
        int generatedCount
) {
}
