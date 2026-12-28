package eus.birtlh.g3.preventive.dto.plan;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

/**
 * Datos de un plan preventivo.
 *
 * @param id                 ID del plan preventivo
 * @param preventivePlanCode código funcional único e inmutable del plan preventivo
 * @param name               nombre descriptivo de la plantilla
 * @param description        instrucciones del plan, que pueden ser nulas
 * @param active             estado de activación del plan. Si está inactivo, queda excluido de nuevas
 *                           asignaciones y de la generación de preventivos
 * @param createdAt          instante de creación del plan
 * @param updatedAt          instante de la última actualización del plan
 */
public record PreventivePlanResponse(
        long id,

        @Schema(
                description = "Código funcional único e inmutable del plan preventivo, generado durante el alta.",
                example = "PLN0000001"
        )
        String preventivePlanCode,

        String name,
        String description,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
