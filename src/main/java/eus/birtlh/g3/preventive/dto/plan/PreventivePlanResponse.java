package eus.birtlh.g3.preventive.dto.plan;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

/**
 * Datos públicos de una plantilla de plan preventivo, expuestos por la API.
 *
 * <p>La plantilla es independiente de los activos. Sus asignaciones a máquinas y la
 * planificación asociada se exponen mediante recursos específicos.</p>
 *
 * @param id identificador único del plan preventivo
 * @param preventivePlanCode código funcional único e inmutable del plan preventivo
 * @param name nombre descriptivo de la plantilla
 * @param description acciones preventivas o instrucciones; puede ser {@code null}
 * @param active indica si la plantilla está disponible para nuevas asignaciones
 * @param createdAt fecha de creación del plan
 * @param updatedAt fecha de última actualización del plan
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
